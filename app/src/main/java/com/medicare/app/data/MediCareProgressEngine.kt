package com.medicare.app.data

import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.BoxProgressCount
import com.medicare.app.model.CurrentMedicineResolution
import com.medicare.app.model.CurrentMedicineStatus
import com.medicare.app.model.DailyDoseInstance
import com.medicare.app.model.DailyProgressSummary
import com.medicare.app.model.DoseConfirmationRecord
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.ScheduleType
import com.medicare.app.model.WeekdayCode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class ScheduleValidationError {
    MISSING_NAME,
    MISSING_STRENGTH,
    MISSING_DOSAGE,
    INVALID_START_DATE,
    INVALID_END_DATE,
    MISSING_WEEKDAYS,
    INVALID_INTERVAL,
    INVALID_TIMES,
    DUPLICATE_TIME_IN_FORM,
    MISSING_CUSTOM_FOOD_INSTRUCTION,
    DUPLICATE_PATIENT_SCHEDULE
}

object MediCareProgressEngine {

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun getTodayDateKey(): String = LocalDate.now().format(isoFormatter)

    fun getCurrentTimeMinutes(): Int {
        val now = LocalTime.now()
        return now.hour * 60 + now.minute
    }

    fun getCurrentFormattedTime(): String =
        LocalTime.now().format(displayTimeFormatter).uppercase(Locale.US)

    /**
     * Automatically calculates current age in years from an ISO YYYY-MM-DD Date of Birth.
     * Returns 0 if DOB is blank or invalid.
     */
    fun calculateAgeFromDob(
        dobIso: String,
        referenceDate: LocalDate = LocalDate.now()
    ): Int {
        val parsed = runCatching { LocalDate.parse(dobIso.trim(), isoFormatter) }.getOrNull() ?: return 0
        if (parsed.isAfter(referenceDate)) return 0
        return Period.between(parsed, referenceDate).years.coerceAtLeast(0)
    }

    fun isValidDob(dobIso: String, referenceDate: LocalDate = LocalDate.now()): Boolean {
        val parsed = runCatching { LocalDate.parse(dobIso.trim(), isoFormatter) }.getOrNull() ?: return false
        return !parsed.isAfter(referenceDate) && parsed.year >= 1900
    }

    fun buildInstanceKey(scheduleId: String, dateKey: String, timeLabel: String): String =
        "${scheduleId}_${dateKey}_${normalizeTimeLabel(timeLabel)}"

    fun normalizeTimeLabel(timeLabel: String): String {
        val minutes = parseTimeToMinutes(timeLabel)
        if (minutes < 0) return timeLabel.trim().uppercase(Locale.US)
        val hour24 = (minutes / 60) % 24
        val min = minutes % 60
        return LocalTime.of(hour24, min).format(displayTimeFormatter).uppercase(Locale.US)
    }

    fun parseTimeToMinutes(timeLabel: String): Int {
        val trimmed = timeLabel.trim().uppercase(Locale.US)
        val amPmMatch = Regex("^(\\d{1,2}):(\\d{2})\\s*(AM|PM)$").find(trimmed)
        if (amPmMatch != null) {
            var hour = amPmMatch.groupValues[1].toIntOrNull() ?: return -1
            val minute = amPmMatch.groupValues[2].toIntOrNull() ?: return -1
            val meridiem = amPmMatch.groupValues[3]
            if (hour !in 1..12 || minute !in 0..59) return -1
            if (meridiem == "AM" && hour == 12) hour = 0
            if (meridiem == "PM" && hour != 12) hour += 12
            return hour * 60 + minute
        }
        val h24Match = Regex("^(\\d{1,2}):(\\d{2})$").find(trimmed)
        if (h24Match != null) {
            val hour = h24Match.groupValues[1].toIntOrNull() ?: return -1
            val minute = h24Match.groupValues[2].toIntOrNull() ?: return -1
            if (hour !in 0..23 || minute !in 0..59) return -1
            return hour * 60 + minute
        }
        return -1
    }

    fun inferCompartmentFromTime(timeLabel: String): BoxCompartment {
        val mins = parseTimeToMinutes(timeLabel)
        if (mins < 0) return BoxCompartment.A
        return when {
            mins < 12 * 60 -> BoxCompartment.A
            mins < 17 * 60 -> BoxCompartment.B
            mins < 21 * 60 -> BoxCompartment.C
            else -> BoxCompartment.D
        }
    }

    fun isScheduledOnDate(schedule: MedicationSchedule, dateKey: String): Boolean {
        if (!schedule.isActive) return false
        val targetDate = runCatching { LocalDate.parse(dateKey, isoFormatter) }.getOrNull() ?: return false
        val startDate = runCatching { LocalDate.parse(schedule.startDate, isoFormatter) }.getOrNull() ?: targetDate
        if (targetDate.isBefore(startDate)) return false
        if (!schedule.isOngoing && !schedule.endDate.isNullOrBlank()) {
            val endDate = runCatching { LocalDate.parse(schedule.endDate, isoFormatter) }.getOrNull()
            if (endDate != null && targetDate.isAfter(endDate)) return false
        }
        return when (schedule.scheduleType) {
            ScheduleType.EVERY_DAY -> true
            ScheduleType.SELECTED_WEEKDAYS -> {
                val targetIso = when (targetDate.dayOfWeek) {
                    DayOfWeek.MONDAY -> 1
                    DayOfWeek.TUESDAY -> 2
                    DayOfWeek.WEDNESDAY -> 3
                    DayOfWeek.THURSDAY -> 4
                    DayOfWeek.FRIDAY -> 5
                    DayOfWeek.SATURDAY -> 6
                    DayOfWeek.SUNDAY -> 7
                }
                schedule.weekdays.any { it.isoIndex == targetIso }
            }
            ScheduleType.CUSTOM_INTERVAL -> {
                val daysBetween = ChronoUnit.DAYS.between(startDate, targetDate)
                val step = schedule.customIntervalDays.coerceAtLeast(1).toLong()
                daysBetween >= 0 && (daysBetween % step == 0L)
            }
        }
    }

    fun buildDailyInstances(
        schedules: List<MedicationSchedule>,
        doseLogs: Map<String, DoseConfirmationRecord>,
        patientId: String,
        dateKey: String = getTodayDateKey()
    ): List<DailyDoseInstance> {
        val result = mutableListOf<DailyDoseInstance>()
        schedules.asSequence()
            .filter { it.patientId == patientId && isScheduledOnDate(it, dateKey) }
            .forEach { schedule ->
                val rawTimes = schedule.times.ifEmpty { listOf(schedule.timeLabel) }
                rawTimes.forEach { rawTime ->
                    val normalizedTime = normalizeTimeLabel(rawTime)
                    val timeMinutes = parseTimeToMinutes(normalizedTime).let { if (it < 0) 0 else it }
                    val key = buildInstanceKey(schedule.id, dateKey, normalizedTime)
                    val record = doseLogs[key]
                    val resolvedStatus = record?.status ?: DoseStatus.UPCOMING
                    result += DailyDoseInstance(
                        instanceKey = key,
                        scheduleId = schedule.id,
                        patientId = patientId,
                        dateKey = dateKey,
                        medicineName = schedule.medicineName,
                        strength = schedule.strength,
                        dosage = schedule.dosage,
                        form = schedule.form,
                        compartment = schedule.compartment,
                        timeLabel = normalizedTime,
                        timeMinutes = timeMinutes,
                        foodInstruction = schedule.foodInstruction,
                        customFoodInstruction = schedule.customFoodInstruction,
                        additionalInstructions = schedule.additionalInstructions,
                        medicineImageUri = schedule.medicineImageUri,
                        visualStyle = schedule.visualStyle,
                        status = resolvedStatus,
                        schedule = schedule
                    )
                }
            }
        return result.sortedWith(
            compareBy<DailyDoseInstance> { it.timeMinutes }
                .thenBy { it.compartment.ordinal }
                .thenBy { it.medicineName.lowercase(Locale.US) }
        )
    }

    /**
     * Dynamically resolves the patient's CURRENT MEDICINE card state based strictly on
     * local device time (`nowMinutes`) and today's confirmation records.
     *
     * Rules:
     * 1. Zero scheduled doses today -> NO_SCHEDULE.
     * 2. All scheduled doses confirmed TAKEN -> ALL_COMPLETED.
     * 3. Due Now window: [scheduledMins - 30, scheduledMins + 30] (or SNOOZED inside due/past)
     *    -> returns all simultaneous unconfirmed medicines at the earliest matching slot (DUE_NOW).
     * 4. Past-due unconfirmed doses (> 30 mins late) -> earliest overdue time slot (OVERDUE),
     *    never returning a completed morning dose later in the day.
     * 5. Before next scheduled dose -> earliest upcoming time slot (UPCOMING).
     */
    fun resolveCurrentMedicines(
        instances: List<DailyDoseInstance>,
        nowMinutes: Int = getCurrentTimeMinutes()
    ): CurrentMedicineResolution {
        if (instances.isEmpty()) {
            return CurrentMedicineResolution(status = CurrentMedicineStatus.NO_SCHEDULE)
        }

        val pending = instances.filter { it.status != DoseStatus.TAKEN }
        if (pending.isEmpty()) {
            return CurrentMedicineResolution(status = CurrentMedicineStatus.ALL_COMPLETED)
        }

        val dueWindowMinutes = 30
        val dueNowMatches = pending.filter { inst ->
            val inWindow = nowMinutes in (inst.timeMinutes - dueWindowMinutes)..(inst.timeMinutes + dueWindowMinutes)
            val snoozedReady = inst.status == DoseStatus.SNOOZED && nowMinutes >= inst.timeMinutes - dueWindowMinutes
            inWindow || snoozedReady
        }
        if (dueNowMatches.isNotEmpty()) {
            val targetTimeMins = dueNowMatches.minOf { it.timeMinutes }
            val slotDoses = dueNowMatches.filter { it.timeMinutes == targetTimeMins }
            return CurrentMedicineResolution(
                status = CurrentMedicineStatus.DUE_NOW,
                activeDoses = slotDoses,
                scheduledTimeLabel = slotDoses.first().timeLabel
            )
        }

        val overdueMatches = pending.filter { nowMinutes > it.timeMinutes + dueWindowMinutes }
        if (overdueMatches.isNotEmpty()) {
            val earliestOverdueMins = overdueMatches.minOf { it.timeMinutes }
            val slotDoses = overdueMatches.filter { it.timeMinutes == earliestOverdueMins }
            val nextUpcoming = pending.firstOrNull { it.timeMinutes > nowMinutes }?.timeLabel.orEmpty()
            return CurrentMedicineResolution(
                status = CurrentMedicineStatus.OVERDUE,
                activeDoses = slotDoses,
                scheduledTimeLabel = slotDoses.first().timeLabel,
                nextUpcomingTimeLabel = nextUpcoming
            )
        }

        val nextUpcomingMins = pending.minOf { it.timeMinutes }
        val slotDoses = pending.filter { it.timeMinutes == nextUpcomingMins }
        return CurrentMedicineResolution(
            status = CurrentMedicineStatus.UPCOMING,
            activeDoses = slotDoses,
            scheduledTimeLabel = slotDoses.first().timeLabel,
            nextUpcomingTimeLabel = slotDoses.first().timeLabel
        )
    }

    fun computeBoxProgress(instances: List<DailyDoseInstance>): Map<BoxCompartment, BoxProgressCount> =
        BoxCompartment.entries.associateWith { box ->
            val boxInstances = instances.filter { it.compartment == box }
            val takenCount = boxInstances.count { it.status == DoseStatus.TAKEN }
            BoxProgressCount(compartment = box, completed = takenCount, total = boxInstances.size)
        }

    fun computeDailySummary(instances: List<DailyDoseInstance>): DailyProgressSummary =
        DailyProgressSummary(
            completed = instances.count { it.status == DoseStatus.TAKEN },
            total = instances.size
        )

    fun validateMedicineScheduleInput(
        patientId: String,
        medicineName: String,
        strength: String,
        dosage: String,
        startDate: String,
        endDate: String?,
        isOngoing: Boolean,
        scheduleType: ScheduleType,
        weekdays: List<WeekdayCode>,
        customIntervalDays: Int,
        compartment: BoxCompartment,
        times: List<String>,
        foodInstruction: FoodInstruction,
        customFoodInstruction: String,
        existingSchedules: List<MedicationSchedule>,
        editingScheduleId: String? = null
    ): List<ScheduleValidationError> {
        val errors = mutableListOf<ScheduleValidationError>()
        val cleanName = medicineName.trim()
        if (cleanName.isBlank()) errors += ScheduleValidationError.MISSING_NAME
        if (strength.trim().isBlank()) errors += ScheduleValidationError.MISSING_STRENGTH
        if (dosage.trim().isBlank()) errors += ScheduleValidationError.MISSING_DOSAGE

        val parsedStart = runCatching { LocalDate.parse(startDate.trim(), isoFormatter) }.getOrNull()
        if (parsedStart == null) errors += ScheduleValidationError.INVALID_START_DATE

        if (!isOngoing) {
            val parsedEnd = endDate?.trim()?.takeIf { it.isNotEmpty() }
                ?.let { runCatching { LocalDate.parse(it, isoFormatter) }.getOrNull() }
            if (parsedEnd == null || (parsedStart != null && parsedEnd.isBefore(parsedStart))) {
                errors += ScheduleValidationError.INVALID_END_DATE
            }
        }

        if (scheduleType == ScheduleType.SELECTED_WEEKDAYS && weekdays.isEmpty()) {
            errors += ScheduleValidationError.MISSING_WEEKDAYS
        }
        if (scheduleType == ScheduleType.CUSTOM_INTERVAL && customIntervalDays < 1) {
            errors += ScheduleValidationError.INVALID_INTERVAL
        }

        val normalizedTimes = times.map { normalizeTimeLabel(it) }.filter { parseTimeToMinutes(it) >= 0 }
        if (normalizedTimes.isEmpty() || normalizedTimes.size != times.size) {
            errors += ScheduleValidationError.INVALID_TIMES
        } else if (normalizedTimes.toSet().size != normalizedTimes.size) {
            errors += ScheduleValidationError.DUPLICATE_TIME_IN_FORM
        }

        if (foodInstruction == FoodInstruction.CUSTOM && customFoodInstruction.trim().isBlank()) {
            errors += ScheduleValidationError.MISSING_CUSTOM_FOOD_INSTRUCTION
        }

        val normalizedLowerName = cleanName.lowercase(Locale.US)
        val duplicateExists = existingSchedules.any { sched ->
            sched.isActive &&
                sched.patientId == patientId &&
                sched.id != editingScheduleId &&
                sched.compartment == compartment &&
                sched.medicineName.trim().lowercase(Locale.US) == normalizedLowerName &&
                sched.times.any { existingTime ->
                    normalizeTimeLabel(existingTime) in normalizedTimes
                }
        }
        if (duplicateExists) errors += ScheduleValidationError.DUPLICATE_PATIENT_SCHEDULE
        return errors.distinct()
    }
}
