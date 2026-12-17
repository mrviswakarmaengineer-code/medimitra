package com.medicare.app.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.medicare.app.MainActivity
import com.medicare.app.R
import com.medicare.app.data.MediCareLocalStore
import com.medicare.app.model.DoseStatus
import com.medicare.app.voice.VoiceReminderScripts
import java.util.Locale

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID) ?: return
        val isTest = intent.getBooleanExtra(MediCareAlarmScheduler.EXTRA_IS_TEST, false)

        val data = MediCareLocalStore.load(context)
        if (!data.backgroundRemindersEnabled && !isTest) return

        val schedule = data.schedules.find { it.id == scheduleId } ?: return
        val patient = data.familyPatients.find { it.id == schedule.patientId }
        val patientName = patient?.fullName ?: "Patient"

        MediCareAlarmScheduler.ensureNotificationChannel(context)

        // Reschedule next day's alarm automatically so daily reminders continue reliably offline
        if (!isTest && schedule.isActive) {
            MediCareAlarmScheduler.scheduleDailyReminder(context, schedule)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            schedule.id.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val takenIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = MediCareAlarmScheduler.ACTION_MARK_TAKEN
            putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context,
            ("taken_${schedule.id}").hashCode(),
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = MediCareAlarmScheduler.ACTION_SNOOZE_15
            putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            ("snooze_act_${schedule.id}").hashCode(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "$patientName · ${schedule.medicineName} (${schedule.compartment.title})"
        val body = "${schedule.dosage} · ${schedule.foodInstruction.label}. Open ${schedule.compartment.colorLabel} Box ${schedule.compartment.code}."

        val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

        if (canNotify) {
            val notification = NotificationCompat.Builder(context, MediCareAlarmScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .setFullScreenIntent(contentPendingIntent, true)
                .addAction(0, "TAKEN", takenPendingIntent)
                .addAction(0, "LATER 15m", snoozePendingIntent)
                .build()

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(schedule.id.hashCode(), notification)
        }

        if (data.voiceRemindersEnabled) {
            val pendingResult = goAsync()
            val spokenMessage = VoiceReminderScripts.buildSpokenMessage(schedule, data.preferredLanguage)
            var tts: TextToSpeech? = null
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.forLanguageTag(data.preferredLanguage.localeTag)
                    tts?.setSpeechRate(0.90f)
                    tts?.speak(spokenMessage, TextToSpeech.QUEUE_FLUSH, null, "medicare_bg_tts")
                }
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    tts?.stop()
                    tts?.shutdown()
                    pendingResult.finish()
                }, 6_500L)
            }
        }
    }
}

class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID) ?: return
        val patientId = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID) ?: "pat-1"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(scheduleId.hashCode())

        when (intent.action) {
            MediCareAlarmScheduler.ACTION_MARK_TAKEN -> {
                MediCareLocalStore.updateDoseFromBackground(
                    context = context,
                    scheduleId = scheduleId,
                    newStatus = DoseStatus.TAKEN,
                    actionLabel = "Patient confirmation (notification)"
                )
            }
            MediCareAlarmScheduler.ACTION_SNOOZE_15 -> {
                MediCareLocalStore.updateDoseFromBackground(
                    context = context,
                    scheduleId = scheduleId,
                    newStatus = DoseStatus.SNOOZED,
                    actionLabel = "Remind later · 15 minutes"
                )
                MediCareAlarmScheduler.scheduleSnoozeReminder(
                    context = context,
                    scheduleId = scheduleId,
                    patientId = patientId,
                    delayMinutes = 15
                )
            }
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            MediCareAlarmScheduler.syncFromStore(context)
        }
    }
}
