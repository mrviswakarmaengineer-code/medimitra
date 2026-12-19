package com.medicare.app.ui.screens.shared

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.medicare.app.i18n.AppStrings
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BloodGroup
import com.medicare.app.model.FamilyPatient
import com.medicare.app.model.Gender
import com.medicare.app.model.MediCareUiState
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.PatientProfileAvatar
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.components.saveBitmapToInternalStorage
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.PatientProfileDraft

@Composable
fun ManagePatientsScreen(
    uiState: MediCareUiState,
    onSelectPatient: (String) -> Unit,
    onSavePatient: (PatientProfileDraft) -> Boolean,
    onDeletePatient: (String) -> Boolean,
    onRequirePinUnlock: (() -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val strings = stringsFor(uiState.preferredLanguage)
    var editingPatient by remember { mutableStateOf<FamilyPatient?>(null) }
    var showPatientForm by remember { mutableStateOf(false) }
    var pendingDeletePatient by remember { mutableStateOf<FamilyPatient?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.managePatientsBtn,
            subtitle = strings.selectPatientTitle,
            showBack = true,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = {
                        onRequirePinUnlock {
                            editingPatient = null
                            showPatientForm = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addPatientBtn, fontWeight = FontWeight.Bold)
                }
            }

            if (uiState.familyPatients.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.noPatientsYetTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.noPatientsYetSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                    }
                }
            }

            items(uiState.familyPatients, key = { it.id }) { patient ->
                val isSelected = patient.id == uiState.activePatient?.id
                val progress = uiState.progressForPatient(patient.id)
                val computedAge = if (patient.dateOfBirth.isNotBlank()) {
                    MediCareProgressEngine.calculateAgeFromDob(patient.dateOfBirth)
                } else {
                    patient.age
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectPatient(patient.id)
                            onBack()
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MediCareBlueLight else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MediCareBluePrimary else MediCareOutline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PatientProfileAvatar(
                                photoUri = patient.photoUri,
                                patientName = patient.fullName,
                                modifier = Modifier.size(62.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = patient.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MediCareBluePrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${String.format(strings.calculatedAgeTemplate, computedAge)} · ${strings.genderLabel(patient.gender)} · ${strings.bloodGroupLabel(patient.bloodGroup)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                                if (patient.emergencyContactName.isNotBlank() || patient.emergencyContactPhone.isNotBlank()) {
                                    Text(
                                        text = listOf(patient.emergencyContactName, patient.emergencyContactPhone)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MediCareTextSecondary
                                    )
                                }
                            }
                            StatusTag(
                                text = String.format(
                                    strings.todayProgressTemplate,
                                    progress.completed,
                                    progress.total
                                ),
                                containerColor = if (progress.total > 0 && progress.completed == progress.total) {
                                    MediCareGreenContainer
                                } else {
                                    Color.White
                                },
                                contentColor = if (progress.total > 0 && progress.completed == progress.total) {
                                    MediCareGreenSuccess
                                } else {
                                    MediCareBluePrimary
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onRequirePinUnlock {
                                        editingPatient = patient
                                        showPatientForm = true
                                    }
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnEdit, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    onRequirePinUnlock {
                                        pendingDeletePatient = patient
                                    }
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MediCareCrimson),
                                border = BorderStroke(1.dp, MediCareCrimson)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.deletePatientBtn, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPatientForm) {
        PatientProfileFormDialog(
            strings = strings,
            initialPatient = editingPatient,
            defaultLanguage = uiState.preferredLanguage,
            onDismiss = { showPatientForm = false },
            onSave = { draft ->
                if (onSavePatient(draft)) {
                    showPatientForm = false
                }
            }
        )
    }

    val targetDelete = pendingDeletePatient
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeletePatient = null },
            title = { Text(strings.deletePatientDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.deletePatientQuestion, fontWeight = FontWeight.SemiBold)
                    Text(targetDelete.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(strings.deletePatientWarning, color = MediCareCrimson)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePatient(targetDelete.id)
                        pendingDeletePatient = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MediCareCrimson)
                ) {
                    Text(strings.btnConfirmDelete)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingDeletePatient = null }) {
                    Text(strings.btnCancelUpper)
                }
            }
        )
    }
}

@Composable
fun PatientProfileFormDialog(
    strings: AppStrings,
    initialPatient: FamilyPatient?,
    defaultLanguage: VoiceLanguage,
    onDismiss: () -> Unit,
    onSave: (PatientProfileDraft) -> Unit
) {
    val context = LocalContext.current
    var fullName by remember(initialPatient?.id) { mutableStateOf(initialPatient?.fullName ?: "") }
    var dob by remember(initialPatient?.id) { mutableStateOf(initialPatient?.dateOfBirth ?: "") }
    var gender by remember(initialPatient?.id) { mutableStateOf(initialPatient?.gender ?: Gender.OTHER) }
    var bloodGroup by remember(initialPatient?.id) { mutableStateOf(initialPatient?.bloodGroup ?: BloodGroup.UNSPECIFIED) }
    var emergencyName by remember(initialPatient?.id) { mutableStateOf(initialPatient?.emergencyContactName ?: "") }
    var emergencyPhone by remember(initialPatient?.id) { mutableStateOf(initialPatient?.emergencyContactPhone ?: "") }
    var patientLang by remember(initialPatient?.id) { mutableStateOf(initialPatient?.preferredLanguage ?: defaultLanguage) }
    var photoUri by remember(initialPatient?.id) { mutableStateOf(initialPatient?.photoUri) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            saveBitmapToInternalStorage(context, bitmap, "patient_photo")?.let { photoUri = it }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    val calculatedAge = MediCareProgressEngine.calculateAgeFromDob(dob)
    val dobValid = MediCareProgressEngine.isValidDob(dob)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPatient == null) strings.patientFormAddTitle else strings.patientFormEditTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PatientProfileAvatar(
                        photoUri = photoUri,
                        patientName = fullName.ifBlank { strings.appName },
                        modifier = Modifier.size(56.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(strings.btnTakePhoto, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(strings.btnUploadPhoto, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (photoUri != null) {
                            OutlinedButton(
                                onClick = { photoUri = null },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(strings.btnRemovePhoto, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = { Text(strings.patientFullNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it; errorMsg = null },
                    label = { Text(strings.patientDobLabel) },
                    placeholder = { Text(strings.patientDobPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (dobValid) {
                    Surface(color = MediCareBlueLight, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = String.format(strings.calculatedAgeTemplate, calculatedAge),
                            style = MaterialTheme.typography.labelLarge,
                            color = MediCareBluePrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(strings.genderLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Gender.entries) { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(strings.genderLabel(g)) }
                        )
                    }
                }
                Text(strings.bloodGroupOptionalLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BloodGroup.entries) { bg ->
                        FilterChip(
                            selected = bloodGroup == bg,
                            onClick = { bloodGroup = bg },
                            label = { Text(strings.bloodGroupLabel(bg)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = emergencyName,
                    onValueChange = { emergencyName = it },
                    label = { Text(strings.emergencyContactNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyPhone,
                    onValueChange = { emergencyPhone = it },
                    label = { Text(strings.emergencyContactPhoneLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.preferredLanguageLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VoiceLanguage.entries) { lang ->
                        FilterChip(
                            selected = patientLang == lang,
                            onClick = { patientLang = lang },
                            label = { Text(lang.nativeLabel) }
                        )
                    }
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MediCareCrimson,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        fullName.isBlank() -> errorMsg = strings.errMissingPatientName
                        !MediCareProgressEngine.isValidDob(dob) -> errorMsg = strings.errInvalidDob
                        else -> {
                            onSave(
                                PatientProfileDraft(
                                    id = initialPatient?.id,
                                    fullName = fullName.trim(),
                                    dateOfBirth = dob.trim(),
                                    gender = gender,
                                    bloodGroup = bloodGroup,
                                    emergencyContactName = emergencyName.trim(),
                                    emergencyContactPhone = emergencyPhone.trim(),
                                    preferredLanguage = patientLang,
                                    photoUri = photoUri
                                )
                            )
                        }
                    }
                }
            ) {
                Text(strings.btnSavePatient)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(strings.btnCancel)
            }
        }
    )
}
