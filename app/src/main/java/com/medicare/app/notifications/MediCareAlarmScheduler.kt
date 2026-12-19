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
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.model.MedicationSchedule
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object MediCareAlarmScheduler {

    const val CHANNEL_ID = "medicare_medicine_reminders_v1"
    const val CHANNEL_NAME = "Medicine Reminders"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_PATIENT_ID = "extra_patient_id"
    const val EXTRA_SLOT_TIME = "extra_slot_time"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_IS_REPEAT = "extra_is_repeat"
    const val ACTION_TRIGGER_REMINDER = "com.medicare.app.ACTION_TRIGGER_REMINDER"
    const val ACTION_MARK_TAKEN = "com.medicare.app.ACTION_MARK_TAKEN"
    const val ACTION_SNOOZE_15 = "com.medicare.app.ACTION_SNOOZE_15"

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun notificationIdFor(scheduleId: String, slotTime: String? = null): Int {
        val norm = slotTime?.let { MediCareProgressEngine.normalizeTimeLabel(it) } ?: ""
        return if (norm.isBlank()) scheduleId.hashCode() else ("$scheduleId::$norm").hashCode()
    }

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
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            syncFromStoreSuspend(appContext)
        }
    }

    suspend fun syncFromStoreSuspend(context: Context) {
        val state = MediCareLocalStore(context.applicationContext).loadState()
        if (!state.backgroundRemindersEnabled) {
            cancelAllAlarms(context, state.schedules)
            return
        }
        ensureNotificationChannel(context)
        state.schedules.filter { !it.isActive }.forEach { inactive ->
            cancelAlarmsForSchedule(context, inactive.id, inactive.patientId, inactive)
        }
        state.schedules.filter { it.isActive }.forEach { schedule ->
            scheduleDailyReminder(context, schedule)
        }
    }

    fun scheduleDailyReminder(context: Context, schedule: MedicationSchedule) {
        if (!schedule.isActive) {
            cancelAlarmsForSchedule(context, schedule.id, schedule.patientId, schedule)
            return
        }
        ensureNotificationChannel(context)
        val times = schedule.times.ifEmpty { listOf(schedule.timeLabel) }
        times.forEach { rawTime ->
            val normTime = MediCareProgressEngine.normalizeTimeLabel(rawTime)
            val triggerAtMillis = computeNextActiveTriggerMillis(schedule, normTime) ?: return@forEach
            scheduleExactAt(
                context = context,
                requestCode = ("${schedule.id}::$normTime").hashCode(),
                scheduleId = schedule.id,
                patientId = schedule.patientId,
                slotTime = normTime,
                triggerAtMillis = triggerAtMillis,
                isTest = false,
                isRepeat = false
            )
        }
    }

    fun scheduleSnoozeReminder(
        context: Context,
        scheduleId: String,
        patientId: String,
        delayMinutes: Int = 15,
        slotTime: String? = null
    ) {
        ensureNotificationChannel(context)
        val norm = slotTime?.let { MediCareProgressEngine.normalizeTimeLabel(it) } ?: ""
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        scheduleExactAt(
            context = context,
            requestCode = ("snooze_${scheduleId}_$norm").hashCode(),
            scheduleId = scheduleId,
            patientId = patientId,
            slotTime = norm.ifBlank { null },
            triggerAtMillis = triggerAtMillis,
            isTest = false,
            isRepeat = false
        )
    }

    fun scheduleRepeatReminder(
        context: Context,
        scheduleId: String,
        patientId: String,
        slotTime: String,
        delayMinutes: Int
    ) {
        if (delayMinutes <= 0) return
        ensureNotificationChannel(context)
        val norm = MediCareProgressEngine.normalizeTimeLabel(slotTime)
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        scheduleExactAt(
            context = context,
            requestCode = ("repeat_${scheduleId}::$norm").hashCode(),
            scheduleId = scheduleId,
            patientId = patientId,
            slotTime = norm,
            triggerAtMillis = triggerAtMillis,
            isTest = false,
            isRepeat = true
        )
    }

    fun cancelRepeatReminder(
        context: Context,
        scheduleId: String,
        patientId: String,
        slotTime: String?
    ) {
        val norm = slotTime?.let { MediCareProgressEngine.normalizeTimeLabel(it) } ?: ""
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = buildAlarmPendingIntent(
            context = context,
            requestCode = ("repeat_${scheduleId}::$norm").hashCode(),
            scheduleId = scheduleId,
            patientId = patientId,
            slotTime = norm.ifBlank { null },
            isTest = false,
            isRepeat = true
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }

    fun scheduleTestReminder(
        context: Context,
        schedule: MedicationSchedule,
        delaySeconds: Int = 5
    ) {
        if (!schedule.isActive) return
        ensureNotificationChannel(context)
        val firstTime = MediCareProgressEngine.normalizeTimeLabel(
            schedule.times.firstOrNull() ?: schedule.timeLabel
        )
        val triggerAtMillis = System.currentTimeMillis() + delaySeconds * 1_000L
        scheduleExactAt(
            context = context,
            requestCode = ("test_${schedule.id}").hashCode(),
            scheduleId = schedule.id,
            patientId = schedule.patientId,
            slotTime = firstTime,
            triggerAtMillis = triggerAtMillis,
            isTest = true,
            isRepeat = false
        )
    }

    fun cancelAlarmsForSchedule(
        context: Context,
        scheduleId: String,
        patientId: String = "",
        schedule: MedicationSchedule? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val slotTimes = if (schedule != null) {
            schedule.times.ifEmpty { listOf(schedule.timeLabel) }.map {
                MediCareProgressEngine.normalizeTimeLabel(it)
            }
        } else {
            emptyList()
        }

        val requestSpecs = mutableListOf<Triple<Int, String?, Boolean>>()
        requestSpecs.add(Triple(scheduleId.hashCode(), null, false))
        requestSpecs.add(Triple(("snooze_$scheduleId").hashCode(), null, false))
        requestSpecs.add(Triple(("snooze_${scheduleId}_").hashCode(), null, false))
        requestSpecs.add(Triple(("test_$scheduleId").hashCode(), null, true))

        slotTimes.forEach { norm ->
            requestSpecs.add(Triple(("${scheduleId}::$norm").hashCode(), norm, false))
            requestSpecs.add(Triple(("snooze_${scheduleId}_$norm").hashCode(), norm, false))
            requestSpecs.add(Triple(("repeat_${scheduleId}::$norm").hashCode(), norm, false))
            notificationManager.cancel(notificationIdFor(scheduleId, norm))
        }

        requestSpecs.forEach { (reqCode, slot, isTestFlag) ->
            val pending = buildAlarmPendingIntent(
                context = context,
                requestCode = reqCode,
                scheduleId = scheduleId,
                patientId = patientId,
                slotTime = slot,
                isTest = isTestFlag,
                isRepeat = false
            )
            alarmManager.cancel(pending)
            pending.cancel()
        }
        notificationManager.cancel(scheduleId.hashCode())
    }

    fun cancelAllAlarms(context: Context, schedules: List<MedicationSchedule>) {
        schedules.forEach { schedule ->
            cancelAlarmsForSchedule(context, schedule.id, schedule.patientId, schedule)
        }
    }

    private fun scheduleExactAt(
        context: Context,
        requestCode: Int,
        scheduleId: String,
        patientId: String,
        slotTime: String?,
        triggerAtMillis: Long,
        isTest: Boolean,
        isRepeat: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(
            context = context,
            requestCode = requestCode,
            scheduleId = scheduleId,
            patientId = patientId,
            slotTime = slotTime,
            isTest = isTest,
            isRepeat = isRepeat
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
        slotTime: String?,
        isTest: Boolean,
        isRepeat: Boolean
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(EXTRA_PATIENT_ID, patientId)
            if (!slotTime.isNullOrBlank()) {
                putExtra(EXTRA_SLOT_TIME, slotTime)
            }
            putExtra(EXTRA_IS_TEST, isTest)
            putExtra(EXTRA_IS_REPEAT, isRepeat)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun computeNextActiveTriggerMillis(schedule: MedicationSchedule, timeLabel: String): Long? {
        val mins = MediCareProgressEngine.parseTimeToMinutes(timeLabel)
        val hour24 = if (mins >= 0) (mins / 60) % 24 else 9
        val minute = if (mins >= 0) mins % 60 else 0

        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis <= now.timeInMillis + 1_000L) {
            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
        for (offset in 0..31) {
            val localDate = LocalDate.of(
                candidate.get(Calendar.YEAR),
                candidate.get(Calendar.MONTH) + 1,
                candidate.get(Calendar.DAY_OF_MONTH)
            )
            val dateKey = localDate.format(isoFormatter)
            if (MediCareProgressEngine.isScheduledOnDate(schedule, dateKey)) {
                return candidate.timeInMillis
            }
            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }
}
