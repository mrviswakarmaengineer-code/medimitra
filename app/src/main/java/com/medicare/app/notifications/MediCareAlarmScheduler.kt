package com.medicare.app.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.medicare.app.data.MediCareLocalStore
import com.medicare.app.model.MedicationSchedule
import java.util.Calendar
import java.util.Locale

object MediCareAlarmScheduler {

    const val CHANNEL_ID = "medicare_medicine_reminders_v1"
    const val CHANNEL_NAME = "Medicine Reminders"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_PATIENT_ID = "extra_patient_id"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val ACTION_TRIGGER_REMINDER = "com.medicare.app.ACTION_TRIGGER_REMINDER"
    const val ACTION_MARK_TAKEN = "com.medicare.app.ACTION_MARK_TAKEN"
    const val ACTION_SNOOZE_15 = "com.medicare.app.ACTION_SNOOZE_15"

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "High-priority voice and lock-screen medication reminders even when MediMitra is closed."
            enableLights(true)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 250, 500)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            setSound(alarmSound, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    fun syncFromStore(context: Context) {
        val data = MediCareLocalStore.load(context)
        if (!data.backgroundRemindersEnabled) {
            cancelAllAlarms(context, data.schedules)
            return
        }
        ensureNotificationChannel(context)
        data.schedules.filter { it.isActive }.forEach { schedule ->
            scheduleDailyReminder(context, schedule)
        }
    }

    fun scheduleDailyReminder(context: Context, schedule: MedicationSchedule) {
        ensureNotificationChannel(context)
        val triggerAtMillis = computeNextTriggerMillis(schedule.timeLabel)
        scheduleExactAt(
            context = context,
            requestCode = schedule.id.hashCode(),
            scheduleId = schedule.id,
            patientId = schedule.patientId,
            triggerAtMillis = triggerAtMillis,
            isTest = false
        )
    }

    fun scheduleSnoozeReminder(
        context: Context,
        scheduleId: String,
        patientId: String,
        delayMinutes: Int = 15
    ) {
        ensureNotificationChannel(context)
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        scheduleExactAt(
            context = context,
            requestCode = ("snooze_$scheduleId").hashCode(),
            scheduleId = scheduleId,
            patientId = patientId,
            triggerAtMillis = triggerAtMillis,
            isTest = false
        )
    }

    fun scheduleTestReminder(
        context: Context,
        schedule: MedicationSchedule,
        delaySeconds: Int = 5
    ) {
        ensureNotificationChannel(context)
        val triggerAtMillis = System.currentTimeMillis() + delaySeconds * 1_000L
        scheduleExactAt(
            context = context,
            requestCode = ("test_${schedule.id}").hashCode(),
            scheduleId = schedule.id,
            patientId = schedule.patientId,
            triggerAtMillis = triggerAtMillis,
            isTest = true
        )
    }

    fun cancelAllAlarms(context: Context, schedules: List<MedicationSchedule>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        schedules.forEach { schedule ->
            val pending = buildAlarmPendingIntent(
                context = context,
                requestCode = schedule.id.hashCode(),
                scheduleId = schedule.id,
                patientId = schedule.patientId,
                isTest = false
            )
            alarmManager.cancel(pending)
        }
    }

    private fun scheduleExactAt(
        context: Context,
        requestCode: Int,
        scheduleId: String,
        patientId: String,
        triggerAtMillis: Long,
        isTest: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = requestCode,
            scheduleId = scheduleId,
            patientId = patientId,
            isTest = isTest
        )

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canUseExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        requestCode: Int,
        scheduleId: String,
        patientId: String,
        isTest: Boolean
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(EXTRA_PATIENT_ID, patientId)
            putExtra(EXTRA_IS_TEST, isTest)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun computeNextTriggerMillis(timeLabel: String): Long {
        val (hour24, minute) = parseHourMinute(timeLabel)
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (next.timeInMillis <= now.timeInMillis + 1_000L) {
            next.add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis
    }

    private fun parseHourMinute(label: String): Pair<Int, Int> {
        val cleaned = label.trim().uppercase(Locale.US)
        val isPm = cleaned.contains("PM")
        val isAm = cleaned.contains("AM")
        val numeric = cleaned.replace("AM", "").replace("PM", "").trim()
        val parts = numeric.split(":")
        val rawHour = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val minute = (parts.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull() ?: 0).coerceIn(0, 59)

        val hour24 = when {
            isPm && rawHour in 1..11 -> rawHour + 12
            isAm && rawHour == 12 -> 0
            else -> rawHour.coerceIn(0, 23)
        }
        return hour24 to minute
    }
}
