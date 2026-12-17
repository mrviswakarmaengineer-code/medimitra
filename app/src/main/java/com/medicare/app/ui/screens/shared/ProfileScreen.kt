package com.medicare.app.ui.screens.shared

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.medicare.app.R
import com.medicare.app.model.Gender
import com.medicare.app.model.UserRole
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.components.saveBitmapToInternalStorage
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.MediCareUiState
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts
import androidx.compose.runtime.DisposableEffect

@Composable
fun ProfileScreen(
    uiState: MediCareUiState,
    onSelectPatient: (String) -> Unit,
    onAddFamilyPatient: (fullName: String, age: Int, gender: Gender, relation: String, bloodGroup: String) -> Unit,
    onRemoveFamilyPatient: (String) -> Unit,
    onUpdatePatientDetails: (fullName: String, age: Int, gender: Gender) -> Unit,
    onAddPrescriptionCapture: (title: String, doctorName: String, imageUri: String?) -> Unit,
    onRemovePrescriptionCapture: (String) -> Unit,
    onSelectLanguage: (VoiceLanguage) -> Unit,
    onToggleLargeText: () -> Unit,
    onToggleVoiceReminders: () -> Unit,
    onToggleCaregiverAlerts: () -> Unit,
    onToggleBackgroundReminders: () -> Unit,
    onTestBackgroundReminder: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onPreviewSplash: () -> Unit = {}
) {
    val user = uiState.currentUser
    val activePatient = uiState.activePatient

    var nameInput by remember(activePatient.id, activePatient.fullName) { mutableStateOf(activePatient.fullName) }
    var ageInput by remember(activePatient.id, activePatient.age) { mutableStateOf(activePatient.age.toString()) }
    var genderInput by remember(activePatient.id, activePatient.gender) { mutableStateOf(activePatient.gender) }

    var showAddPatientForm by remember { mutableStateOf(false) }
    var newPatientName by remember { mutableStateOf("") }
    var newPatientAge by remember { mutableStateOf("") }
    var newPatientGender by remember { mutableStateOf(Gender.FEMALE) }
    var newPatientRelation by remember { mutableStateOf("Mother") }
    var newPatientBloodGroup by remember { mutableStateOf("O+") }

    var rxTitleInput by remember { mutableStateOf("") }
    var rxDoctorInput by remember { mutableStateOf("") }
    var lastCapturedBitmap by remember(activePatient.id) { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            lastCapturedBitmap = bitmap
            val savedUri = saveBitmapToInternalStorage(context, bitmap, "rx_photo")
            onAddPrescriptionCapture(
                rxTitleInput.ifBlank { "Camera Prescription Photo" },
                rxDoctorInput.ifBlank { "Verified Physician" },
                savedUri
            )
            rxTitleInput = ""
            rxDoctorInput = ""
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onAddPrescriptionCapture(
                rxTitleInput.ifBlank { "Uploaded Prescription Image" },
                rxDoctorInput.ifBlank { "Verified Physician" },
                uri.toString()
            )
            rxTitleInput = ""
            rxDoctorInput = ""
        }
    }

    val speakSettings = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.HOME,
            patientFirstName = activePatient.fullName.substringBefore(' '),
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = "Profile & Settings",
            subtitle = "${activePatient.fullName} · ${user.role.displayName}",
            onSpeakPage = speakSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MediCareBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MediCareBluePrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activePatient.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Age ${activePatient.age} · ${activePatient.gender.label} · ${activePatient.relation} · Blood ${activePatient.bloodGroup}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MediCareTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusTag(
                                text = "${uiState.familyPatients.size} Family Patients",
                                containerColor = MediCareBlueLight,
                                contentColor = MediCareBluePrimary
                            )
                        }
                    }
                }
            }

            // Family Patients Management Card (Multi-Patient Support)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Family Patients (${uiState.familyPatients.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = { showAddPatientForm = !showAddPatientForm },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showAddPatientForm) "Close" else "Add Patient")
                            }
                        }

                        uiState.familyPatients.forEach { member ->
                            val isActive = member.id == uiState.activePatientId
                            val medCount = uiState.schedules.count { it.patientId == member.id && it.isActive }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPatient(member.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) MediCareBlueLight else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) MediCareBluePrimary else MediCareOutline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${member.relation} · Age ${member.age} · ${member.gender.label} · $medCount meds",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MediCareTextSecondary
                                        )
                                    }
                                    if (isActive) {
                                        StatusTag(
                                            text = "Active",
                                            containerColor = MediCareGreenContainer,
                                            contentColor = MediCareGreenSuccess
                                        )
                                    } else {
                                        TextButton(onClick = { onSelectPatient(member.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Select")
                                        }
                                    }
                                    if (uiState.familyPatients.size > 1) {
                                        IconButton(onClick = { onRemoveFamilyPatient(member.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove family patient"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showAddPatientForm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MediCareBlueLight)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Add Family Patient",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MediCareBluePrimary
                                )
                                OutlinedTextField(
                                    value = newPatientName,
                                    onValueChange = { newPatientName = it },
                                    label = { Text("Patient Full Name *") },
                                    placeholder = { Text("e.g. Suresh Sharma") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newPatientAge,
                                        onValueChange = { input ->
                                            newPatientAge = input.filter { it.isDigit() }.take(3)
                                        },
                                        label = { Text("Age *") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    OutlinedTextField(
                                        value = newPatientRelation,
                                        onValueChange = { newPatientRelation = it },
                                        label = { Text("Relation") },
                                        placeholder = { Text("Grandfather") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = newPatientBloodGroup,
                                    onValueChange = { newPatientBloodGroup = it },
                                    label = { Text("Blood Group") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Gender.entries.forEach { g ->
                                        FilterChip(
                                            selected = newPatientGender == g,
                                            onClick = { newPatientGender = g },
                                            label = { Text(g.label) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val parsedAge = newPatientAge.toIntOrNull() ?: 65
                                        onAddFamilyPatient(
                                            newPatientName,
                                            parsedAge,
                                            newPatientGender,
                                            newPatientRelation,
                                            newPatientBloodGroup
                                        )
                                        newPatientName = ""
                                        newPatientAge = ""
                                        showAddPatientForm = false
                                    },
                                    enabled = newPatientName.isNotBlank() && newPatientAge.isNotBlank(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Add to Family")
                                }
                            }
                        }
                    }
                }
            }

            // Patient Details Editor: Name, Gender, Age
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Edit Details · ${activePatient.fullName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Patient Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = ageInput,
                            onValueChange = { input ->
                                ageInput = input.filter { it.isDigit() }.take(3)
                            },
                            label = { Text("Age (Years)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text(
                            text = "Gender",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                FilterChip(
                                    selected = genderInput == g,
                                    onClick = { genderInput = g },
                                    label = { Text(g.label) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val parsedAge = ageInput.toIntOrNull() ?: activePatient.age
                                onUpdatePatientDetails(nameInput, parsedAge, genderInput)
                            },
                            enabled = nameInput.isNotBlank() && ageInput.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save Patient Details")
                        }
                    }
                }
            }

            // Capture Prescription Image Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Prescription Images · ${activePatient.fullName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Capture or attach a photo of the doctor's verified prescription for ${activePatient.fullName}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )

                        OutlinedTextField(
                            value = rxTitleInput,
                            onValueChange = { rxTitleInput = it },
                            label = { Text("Prescription Label (Optional)") },
                            placeholder = { Text("e.g. Monthly BP & Sugar Rx") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = rxDoctorInput,
                            onValueChange = { rxDoctorInput = it },
                            label = { Text("Prescribing Doctor (Optional)") },
                            placeholder = { Text("e.g. Dr. Priya Nair") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Capture Photo")
                            }
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gallery")
                            }
                        }

                        lastCapturedBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Captured prescription preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        uiState.activeCapturedPrescriptions.forEach { rx ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MediCareBlueLight)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = MediCareBluePrimary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rx.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${rx.doctorName} · ${rx.capturedAt}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MediCareTextSecondary
                                        )
                                    }
                                    IconButton(onClick = { onRemovePrescriptionCapture(rx.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove prescription"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Family Caregiver Contact",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = user.linkedPersonName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = user.linkedPersonPhone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice Language (TTS)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    VoiceSpeakButton(
                        label = "Test Voice",
                        onClick = speakSettings
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VoiceLanguage.entries) { language ->
                        FilterChip(
                            selected = uiState.preferredLanguage == language,
                            onClick = { onSelectLanguage(language) },
                            label = { Text("${language.displayName} (${language.nativeLabel})") }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingSwitchRow(
                            title = "Extra-Large Elderly Text",
                            subtitle = "High-visibility font scaling",
                            checked = uiState.largeTextMode,
                            onToggle = onToggleLargeText
                        )
                        SettingSwitchRow(
                            title = "Voice Reminders",
                            subtitle = "Speak medicine, box A–D & food timing",
                            checked = uiState.voiceRemindersEnabled,
                            onToggle = onToggleVoiceReminders
                        )
                        SettingSwitchRow(
                            title = "Family Caregiver Alerts",
                            subtitle = "Notify caregiver on missed doses or help",
                            checked = uiState.caregiverAlertsEnabled,
                            onToggle = onToggleCaregiverAlerts
                        )
                        SettingSwitchRow(
                            title = "Offline Background Reminders",
                            subtitle = "Ring, vibrate & speak even when app is closed",
                            checked = uiState.backgroundRemindersEnabled,
                            onToggle = onToggleBackgroundReminders
                        )
                        OutlinedButton(
                            onClick = onTestBackgroundReminder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Test Background Reminder (5s)")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Switch View Mode",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserRole.entries.forEach { role ->
                        OutlinedButton(
                            onClick = { onSwitchRole(role) },
                            enabled = role != user.role,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(role.displayName, maxLines = 1)
                        }
                    }
                }
            }

            // Dedicated About MediMitra Section
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.medimitra_logo),
                                contentDescription = "MediMitra Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                            )
                            Column {
                                Text(
                                    text = "About MediMitra",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MediCareBluePrimary
                                )
                                Text(
                                    text = "MediMitra — Your Trusted Medicine Companion",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = "Developed under the DICE Program at Kuppam Engineering College, Kuppam.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MediCareTextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MediCareBlueLight.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Reserved for officially approved DICE logo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onPreviewSplash,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("View Splash Screen")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MediCareTextSecondary
            )
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
