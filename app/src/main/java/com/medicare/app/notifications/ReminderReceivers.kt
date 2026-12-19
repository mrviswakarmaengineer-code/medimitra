package com.medicare.app.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.medicare.app.MainActivity
import com.medicare.app.R
import com.medicare.app.data.MediCareLocalStore
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.DoseConfirmationRecord
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicineHistoryEntry
import com.medicare.app.voice.VoiceReminderScripts
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID) ?: return
        val slotTimeExtra = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SLOT_TIME)
        val isTest = intent.getBooleanExtra(MediCareAlarmScheduler.EXTRA_IS_TEST, false)
        val isRepeat = intent.getBooleanExtra(MediCareAlarmScheduler.EXTRA_IS_REPEAT, false)

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = MediCareLocalStore(appContext)
                val state = store.loadState()
                if (!state.backgroundRemindersEnabled && !isTest) return@launch

                val schedule = state.schedules.find { it.id == scheduleId }
                if (schedule == null || !schedule.isActive) {
                    MediCareAlarmScheduler.cancelAlarmsForSchedule(appContext, scheduleId, schedule?.patientId ?: "", schedule)
                    return@launch
                }

                val normSlotTime = MediCareProgressEngine.normalizeTimeLabel(slotTimeExtra ?: schedule.timeLabel)
                val todayKey = MediCareProgressEngine.getTodayDateKey()
                val instanceKey = MediCareProgressEngine.buildInstanceKey(schedule.id, todayKey, normSlotTime)

                if (!isTest && !isRepeat) {
                    MediCareAlarmScheduler.scheduleDailyReminder(appContext, schedule)
                }

                if (!isTest) {
                    if (!MediCareProgressEngine.isScheduledOnDate(schedule, todayKey)) {
                        return@launch
                    }
                    val currentStatus = state.doseLogs[instanceKey]?.status
                    if (currentStatus == DoseStatus.TAKEN) {
                        return@launch
                    }
                    if (schedule.reminderRepeatMinutes > 0 && !isRepeat) {
                        MediCareAlarmScheduler.scheduleRepeatReminder(
                            context = appContext,
                            scheduleId = schedule.id,
                            patientId = schedule.patientId,
                            slotTime = normSlotTime,
                            delayMinutes = schedule.reminderRepeatMinutes
                        )
                    }
                }

                val patient = state.familyPatients.find { it.id == schedule.patientId }
                val patientName = patient?.fullName ?: "Patient"
                val lang = patient?.preferredLanguage ?: state.preferredLanguage
                val strings = stringsFor(lang)

                MediCareAlarmScheduler.ensureNotificationChannel(appContext)
                val notifId = MediCareAlarmScheduler.notificationIdFor(schedule.id, normSlotTime)

                val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
                    putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
                    putExtra(MediCareAlarmScheduler.EXTRA_SLOT_TIME, normSlotTime)
                }
                val contentPendingIntent = PendingIntent.getActivity(
                    appContext,
                    notifId,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val takenIntent = Intent(appContext, ReminderActionReceiver::class.java).apply {
                    action = MediCareAlarmScheduler.ACTION_MARK_TAKEN
                    putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
                    putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
                    putExtra(MediCareAlarmScheduler.EXTRA_SLOT_TIME, normSlotTime)
                }
                val takenPendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    ("taken_${schedule.id}::$normSlotTime").hashCode(),
                    takenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snoozeIntent = Intent(appContext, ReminderActionReceiver::class.java).apply {
                    action = MediCareAlarmScheduler.ACTION_SNOOZE_15
                    putExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID, schedule.id)
                    putExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID, schedule.patientId)
                    putExtra(MediCareAlarmScheduler.EXTRA_SLOT_TIME, normSlotTime)
                }
                val snoozePendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    ("snooze_act_${schedule.id}::$normSlotTime").hashCode(),
                    snoozeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val timeName = strings.timeOfDayName(schedule.compartment)
                val colorName = strings.colorName(schedule.compartment)
                val foodName = if (schedule.foodInstruction == FoodInstruction.CUSTOM && schedule.customFoodInstruction.isNotBlank()) {
                    schedule.customFoodInstruction
                } else {
                    strings.foodLabel(schedule.foodInstruction)
                }
                val medDisplay = if (state.hideMedicineNames) {
                    listOf(schedule.dosage, schedule.strength).filter { it.isNotBlank() }.joinToString(" · ")
                } else {
                    listOf(schedule.medicineName, schedule.strength).filter { it.isNotBlank() }.joinToString(" ")
                }
                val formLabel = strings.medicineFormLabel(schedule.form)
                val doseFull = "${schedule.dosage} ($formLabel)"

                val title = "$patientName · $medDisplay ($normSlotTime)"
                val summaryLine = "$colorName $timeName · ${strings.boxWord} ${schedule.compartment.code} · $foodName"
                val bigBody = buildString {
                    append("${String.format(strings.notifPatientPrefixTemplate, patientName)}\n")
                    if (!state.hideMedicineNames) {
                        append("$medDisplay · ")
                    }
                    append("$doseFull\n")
                    append("$normSlotTime · $foodName\n")
                    append("$colorName ($timeName) · ${strings.sectionLabel} ${schedule.compartment.code}")
                }

                val medicineBitmap = loadMedicineBitmap(appContext, schedule.medicineImageUri)

                val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED

                if (canNotify) {
                    val builder = NotificationCompat.Builder(appContext, MediCareAlarmScheduler.CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher_round)
                        .setContentTitle(title)
                        .setContentText(summaryLine)
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setAutoCancel(true)
                        .setContentIntent(contentPendingIntent)
                        .setFullScreenIntent(contentPendingIntent, true)
                        .addAction(0, strings.notifBtnTaken, takenPendingIntent)
                        .addAction(0, strings.notifBtnLater, snoozePendingIntent)

                    if (medicineBitmap != null) {
                        builder
                            .setLargeIcon(medicineBitmap)
                            .setStyle(
                                NotificationCompat.BigPictureStyle()
                                    .bigPicture(medicineBitmap)
                                    .bigLargeIcon(null as Bitmap?)
                                    .setBigContentTitle(title)
                                    .setSummaryText(bigBody)
                            )
                    } else {
                        builder.setStyle(
                            NotificationCompat.BigTextStyle()
                                .setBigContentTitle(title)
                                .bigText(bigBody)
                        )
                    }

                    val notificationManager =
                        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    notificationManager.notify(notifId, builder.build())
                }

                if (state.voiceRemindersEnabled) {
                    val spokenMessage = VoiceReminderScripts.buildSpokenMessage(schedule, lang)
                    var tts: TextToSpeech? = null
                    tts = TextToSpeech(appContext) { status ->
                        if (status == TextToSpeech.SUCCESS) {
                            val locale = Locale.forLanguageTag(lang.localeTag)
                            val avail = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                            tts?.language = if (avail >= TextToSpeech.LANG_AVAILABLE) locale else Locale.US
                            tts?.setSpeechRate(0.90f)
                            tts?.speak(spokenMessage, TextToSpeech.QUEUE_FLUSH, null, "medimitra_bg_tts")
                        }
                        Handler(Looper.getMainLooper()).postDelayed({
                            tts?.stop()
                            tts?.shutdown()
                            pendingResult.finish()
                        }, 6_000L)
                    }
                    return@launch
                }
            } finally {
                // Only finish early if TTS isn't holding the pendingResult
            }
            pendingResult.finish()
        }
    }

    private fun loadMedicineBitmap(context: Context, imageUri: String?): Bitmap? {
        if (imageUri.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(imageUri)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > 720 || bounds.outHeight / sampleSize > 720) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }
}

class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID) ?: return
        val patientIdExtra = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID) ?: ""
        val slotTimeExtra = intent.getStringExtra(MediCareAlarmScheduler.EXTRA_SLOT_TIME)

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = MediCareLocalStore(appContext)
                val state = store.loadState()
                val target = state.schedules.find { it.id == scheduleId }
                val patientId = target?.patientId ?: patientIdExtra
                val patientName = state.familyPatients.find { it.id == patientId }?.fullName ?: "Patient"
                val resolvedSlot = MediCareProgressEngine.normalizeTimeLabel(
                    slotTimeExtra ?: target?.timeLabel ?: "09:00 AM"
                )

                val notificationManager =
                    appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(MediCareAlarmScheduler.notificationIdFor(scheduleId, resolvedSlot))
                notificationManager.cancel(scheduleId.hashCode())

                if (target == null || !target.isActive) {
                    MediCareAlarmScheduler.cancelAlarmsForSchedule(appContext, scheduleId, patientId, target)
                    return@launch
                }

                MediCareAlarmScheduler.cancelRepeatReminder(appContext, scheduleId, patientId, resolvedSlot)

                val todayKey = MediCareProgressEngine.getTodayDateKey()
                val instanceKey = MediCareProgressEngine.buildInstanceKey(scheduleId, todayKey, resolvedSlot)
                val nowStr = MediCareProgressEngine.getCurrentFormattedTime()

                when (intent.action) {
                    MediCareAlarmScheduler.ACTION_MARK_TAKEN -> {
                        if (state.doseLogs[instanceKey]?.status != DoseStatus.TAKEN) {
                            store.upsertDoseLog(
                                DoseConfirmationRecord(
                                    instanceKey = instanceKey,
                                    scheduleId = scheduleId,
                                    patientId = patientId,
                                    dateKey = todayKey,
                                    timeLabel = resolvedSlot,
                                    status = DoseStatus.TAKEN,
                                    updatedAt = nowStr,
                                    confirmedByPatientId = patientId
                                )
                            )
                            store.upsertSchedule(
                                target.copy(
                                    status = DoseStatus.TAKEN,
                                    remainingUnits = (target.remainingUnits - 1).coerceAtLeast(0),
                                    lastConfirmedAt = nowStr
                                )
                            )
                            store.insertHistoryEntry(
                                MedicineHistoryEntry(
                                    id = "hist-${System.currentTimeMillis()}",
                                    patientId = patientId,
                                    scheduleId = scheduleId,
                                    medicineName = listOf(target.medicineName, target.strength)
                                        .filter { it.isNotBlank() }.joinToString(" "),
                                    dosage = target.dosage,
                                    compartment = target.compartment,
                                    foodInstruction = target.foodInstruction,
                                    scheduledTime = resolvedSlot,
                                    actionTime = nowStr,
                                    status = DoseStatus.TAKEN,
                                    confirmedBy = patientName
                                )
                            )
                        }
                    }
                    MediCareAlarmScheduler.ACTION_SNOOZE_15 -> {
                        if (state.doseLogs[instanceKey]?.status != DoseStatus.TAKEN) {
                            store.upsertDoseLog(
                                DoseConfirmationRecord(
                                    instanceKey = instanceKey,
                                    scheduleId = scheduleId,
                                    patientId = patientId,
                                    dateKey = todayKey,
                                    timeLabel = resolvedSlot,
                                    status = DoseStatus.SNOOZED,
                                    updatedAt = nowStr,
                                    confirmedByPatientId = patientId
                                )
                            )
                            MediCareAlarmScheduler.scheduleSnoozeReminder(
                                context = appContext,
                                scheduleId = scheduleId,
                                patientId = patientId,
                                delayMinutes = 15,
                                slotTime = resolvedSlot
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED
        ) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    MediCareAlarmScheduler.syncFromStoreSuspend(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
