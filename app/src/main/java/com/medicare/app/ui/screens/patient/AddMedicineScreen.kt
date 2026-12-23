package com.medicare.app.ui.screens.patient

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.i18n.stringsFor
import com.medicare.app.i18n.visualStyleLabel
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineForm
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.ScheduleType
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.model.WeekdayCode
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.TimeOfDayIllustration
import com.medicare.app.ui.components.boxPaletteFor
import com.medicare.app.ui.components.saveBitmapToInternalStorage
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareCrimsonContainer
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.MedicineFormDraft

@Composable
fun AddMedicineScreen(
    activePatientName: String,
    selectedFoodInstruction: FoodInstruction,
    customFoodInstruction: String,
    defaultCompartment: BoxCompartment = BoxCompartment.A,
    language: VoiceLanguage = VoiceLanguage.ENGLISH,
    editingSchedule: MedicationSchedule? = null,
    validationError: String? = null,
    onClearValidationError: () -> Unit = {},
    onBack: () -> Unit,
    onOpenFoodTimingPicker: () -> Unit,
    onCustomFoodChange: (String) -> Unit,
    onSaveMedicine: (MedicineFormDraft) -> Unit
) {
    val strings = stringsFor(language)
    val context = LocalContext.current
    val isEditing = editingSchedule != null
    val todayKey = remember { MediCareProgressEngine.getTodayDateKey() }

    var medicineName by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.medicineName ?: "") }
    var strength by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.strength ?: "") }
    var dosage by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.dosage ?: "1 Tablet") }
    var form by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.form ?: MedicineForm.TABLET) }
    var compartment by remember(editingSchedule?.id, defaultCompartment) {
        mutableStateOf(editingSchedule?.compartment ?: defaultCompartment)
    }
    var startDate by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.startDate ?: todayKey) }
    var isOngoing by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.isOngoing ?: true) }
    var endDate by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.endDate ?: "") }
    var scheduleType by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.scheduleType ?: ScheduleType.EVERY_DAY) }
    var weekdays by remember(editingSchedule?.id) {
        mutableStateOf(editingSchedule?.weekdays ?: WeekdayCode.entries.toList())
    }
    var customIntervalDays by remember(editingSchedule?.id) {
        mutableStateOf((editingSchedule?.customIntervalDays ?: 2).toString())
    }
    var times by remember(editingSchedule?.id) {
        mutableStateOf(
            if (editingSchedule != null && editingSchedule.times.isNotEmpty()) {
                editingSchedule.times
            } else {
                listOf("08:00 AM")
            }
        )
    }
    var newTimeInput by remember { mutableStateOf("") }
    var reminderRepeatMinutes by remember(editingSchedule?.id) {
        mutableIntStateOf(editingSchedule?.reminderRepeatMinutes ?: 15)
    }
    var additionalInstructions by remember(editingSchedule?.id) {
        mutableStateOf(editingSchedule?.additionalInstructions ?: "")
    }
    var prescriptionCode by remember(editingSchedule?.id) {
        mutableStateOf(editingSchedule?.prescriptionRef?.prescriptionCode ?: "")
    }
    var prescribingDoctor by remember(editingSchedule?.id) {
        mutableStateOf(editingSchedule?.prescriptionRef?.prescribingDoctor ?: "")
    }
    var medicineImageUri by remember(editingSchedule?.id) { mutableStateOf(editingSchedule?.medicineImageUri) }
    var visualStyle by remember(editingSchedule?.id) {
        mutableStateOf(editingSchedule?.visualStyle ?: MedicineVisualStyle.WHITE_STRIP)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            saveBitmapToInternalStorage(context, bitmap, "med_photo")?.let { saved ->
                medicineImageUri = saved
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            medicineImageUri = uri.toString()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = if (isEditing) strings.editMedicineTitle else strings.addMedicineTitle,
            subtitle = activePatientName,
            showBack = true,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!validationError.isNullOrBlank()) {
                item {
                    Surface(
                        color = MediCareCrimsonContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MediCareCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Photo Upload
            item {
                Text(
                    text = strings.medicinePhotoLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                MedicinePhotoCard(
                    medicineName = medicineName.ifBlank { strings.medicinePreviewFallback },
                    dosage = dosage,
                    compartment = compartment,
                    imageUri = medicineImageUri,
                    visualStyle = visualStyle,
                    boxWord = strings.boxWord,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.btnTakePhoto, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.btnUploadPhoto, maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.defaultStripLookLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MediCareTextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MedicineVisualStyle.entries) { style ->
                        FilterChip(
                            selected = visualStyle == style && medicineImageUri == null,
                            onClick = {
                                medicineImageUri = null
                                visualStyle = style
                            },
                            label = { Text(visualStyleLabel(style, language)) }
                        )
                    }
                }
            }

            // Name, Strength, Dosage
            item {
                OutlinedTextField(
                    value = medicineName,
                    onValueChange = { medicineName = it; onClearValidationError() },
                    label = { Text(strings.medicineNameLabel) },
                    placeholder = { Text(strings.medicineNamePlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = strength,
                        onValueChange = { strength = it; onClearValidationError() },
                        label = { Text(strings.strengthLabel) },
                        placeholder = { Text(strings.strengthPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it; onClearValidationError() },
                        label = { Text(strings.dosageLabel) },
                        placeholder = { Text(strings.dosagePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // Form
            item {
                Text(
                    text = strings.medicineFormLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MedicineForm.entries) { mf ->
                        FilterChip(
                            selected = form == mf,
                            onClick = { form = mf },
                            label = { Text(strings.medicineFormLabel(mf)) }
                        )
                    }
                }
            }

            // Box Compartment
            item {
                Text(
                    text = strings.timeAndBoxSectionLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        BoxCompartment.A to BoxCompartment.B,
                        BoxCompartment.C to BoxCompartment.D
                    ).forEach { (left, right) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(left, right).forEach { box ->
                                val palette = boxPaletteFor(box)
                                val selected = compartment == box
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { compartment = box },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.background),
                                    border = BorderStroke(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = palette.border
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TimeOfDayIllustration(compartment = box, modifier = Modifier.size(44.dp))
                                        Column {
                                            Text(
                                                text = strings.timeOfDayName(box),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Text(
                                                text = "${strings.colorName(box)} · ${strings.boxWord} ${box.code}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.text
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dates & Schedule Type
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it; onClearValidationError() },
                            label = { Text(strings.startDateLabel) },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.ongoingTreatmentLabel, fontWeight = FontWeight.SemiBold)
                            Switch(checked = isOngoing, onCheckedChange = { isOngoing = it })
                        }
                        if (!isOngoing) {
                            OutlinedTextField(
                                value = endDate,
                                onValueChange = { endDate = it; onClearValidationError() },
                                label = { Text(strings.endDateLabel) },
                                placeholder = { Text("YYYY-MM-DD") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(strings.scheduleTypeLabel, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = scheduleType == ScheduleType.EVERY_DAY,
                                    onClick = { scheduleType = ScheduleType.EVERY_DAY },
                                    label = { Text(strings.scheduleTypeEveryDay) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = scheduleType == ScheduleType.SELECTED_WEEKDAYS,
                                    onClick = { scheduleType = ScheduleType.SELECTED_WEEKDAYS },
                                    label = { Text(strings.scheduleTypeWeekdays) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = scheduleType == ScheduleType.CUSTOM_INTERVAL,
                                    onClick = { scheduleType = ScheduleType.CUSTOM_INTERVAL },
                                    label = { Text(strings.scheduleTypeCustom) }
                                )
                            }
                        }
                        if (scheduleType == ScheduleType.SELECTED_WEEKDAYS) {
                            Text(strings.weekdaysLabel, style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(WeekdayCode.entries) { day ->
                                    val chosen = day in weekdays
                                    FilterChip(
                                        selected = chosen,
                                        onClick = {
                                            weekdays = if (chosen) weekdays - day else weekdays + day
                                            onClearValidationError()
                                        },
                                        label = { Text(strings.weekdayShortName(day)) }
                                    )
                                }
                            }
                        }
                        if (scheduleType == ScheduleType.CUSTOM_INTERVAL) {
                            OutlinedTextField(
                                value = customIntervalDays,
                                onValueChange = { customIntervalDays = it.filter { ch -> ch.isDigit() } },
                                label = { Text(strings.customIntervalDaysLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Multiple Scheduled Times
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.scheduledTimesLabel, fontWeight = FontWeight.Bold)
                        times.forEachIndexed { idx, slot ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(slot, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                if (times.size > 1) {
                                    IconButton(onClick = {
                                        times = times.filterIndexed { i, _ -> i != idx }
                                        onClearValidationError()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = strings.removeTimeSlotBtn,
                                            tint = MediCareCrimson
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newTimeInput,
                                onValueChange = { newTimeInput = it },
                                label = { Text(strings.reminderTimeLabel) },
                                placeholder = { Text("09:00 PM") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (newTimeInput.isNotBlank()) {
                                        val normalized = MediCareProgressEngine.normalizeTimeLabel(newTimeInput)
                                        if (normalized !in times) {
                                            times = times + normalized
                                        }
                                        newTimeInput = ""
                                        onClearValidationError()
                                    }
                                },
                                modifier = Modifier.height(52.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Text(strings.addTimeSlotBtn)
                            }
                        }
                        Text(strings.reminderRepeatLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                0 to strings.repeatNoneLabel,
                                10 to strings.repeatEvery10Label,
                                15 to strings.repeatEvery15Label
                            ).forEach { (mins, label) ->
                                FilterChip(
                                    selected = reminderRepeatMinutes == mins,
                                    onClick = { reminderRepeatMinutes = mins },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            // Food Timing Picker
            item {
                Text(
                    text = strings.foodTimingInstructionLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFoodTimingPicker),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MediCareBluePrimary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.foodLabel(selectedFoodInstruction),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MediCareBluePrimary
                            )
                            Text(
                                text = if (selectedFoodInstruction == FoodInstruction.CUSTOM && customFoodInstruction.isNotBlank()) {
                                    customFoodInstruction
                                } else {
                                    strings.foodNote(selectedFoodInstruction)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = strings.chooseFoodTimingDesc,
                            tint = MediCareBluePrimary
                        )
                    }
                }
                if (selectedFoodInstruction == FoodInstruction.CUSTOM) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customFoodInstruction,
                        onValueChange = { onCustomFoodChange(it); onClearValidationError() },
                        label = { Text(strings.customFoodInstructionLabel) },
                        placeholder = { Text(strings.customFoodInstructionPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = additionalInstructions,
                    onValueChange = { additionalInstructions = it },
                    label = { Text(strings.additionalInstructionsLabel) },
                    placeholder = { Text(strings.additionalInstructionsPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = prescriptionCode,
                        onValueChange = { prescriptionCode = it },
                        label = { Text(strings.prescriptionRefLabel) },
                        placeholder = { Text("RX-LOCAL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = prescribingDoctor,
                        onValueChange = { prescribingDoctor = it },
                        label = { Text(strings.doctorNameLabel) },
                        placeholder = { Text("Dr. Nair") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        onSaveMedicine(
                            MedicineFormDraft(
                                medicineName = medicineName,
                                strength = strength,
                                dosage = dosage,
                                form = form,
                                compartment = compartment,
                                startDate = startDate,
                                endDate = if (isOngoing) null else endDate.ifBlank { null },
                                isOngoing = isOngoing,
                                scheduleType = scheduleType,
                                weekdays = weekdays,
                                customIntervalDays = customIntervalDays.toIntOrNull() ?: 1,
                                times = times,
                                foodInstruction = selectedFoodInstruction,
                                customFoodInstruction = customFoodInstruction,
                                reminderRepeatMinutes = reminderRepeatMinutes,
                                additionalInstructions = additionalInstructions,
                                prescriptionCode = prescriptionCode,
                                prescribingDoctor = prescribingDoctor,
                                medicineImageUri = medicineImageUri,
                                visualStyle = visualStyle
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (isEditing) {
                            strings.btnUpdateMedicine
                        } else {
                            String.format(
                                strings.saveToBoxBtnTemplate,
                                strings.boxWord,
                                compartment.code,
                                strings.colorName(compartment)
                            )
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
