package com.medicare.app.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.medicare.app.R
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.MediCareUiState
import com.medicare.app.ui.components.DiceAcknowledgementCard
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.PatientProfileAvatar
import com.medicare.app.ui.components.RecoveryCodeDialog
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.theme.MediCareAmber
import com.medicare.app.ui.theme.MediCareAmberContainer
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.PatientProfileDraft
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun ProfileScreen(
    uiState: MediCareUiState,
    onSavePatient: (PatientProfileDraft) -> Boolean,
    onOpenManagePatients: () -> Unit,
    onOpenManageMedicines: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onRequirePinUnlock: (() -> Unit) -> Unit,
    onLockManagement: () -> Unit,
    onChangePin: (currentPin: String, newPin: String) -> Boolean,
    onRegenerateRecoveryCode: (currentPin: String) -> String?,
    onToggleLargeText: () -> Unit,
    onToggleVoiceReminders: () -> Unit,
    onToggleBackgroundReminders: () -> Unit,
    onToggleHideMedicineNames: () -> Unit,
    onTestBackgroundReminder: () -> Unit,
    onPreviewSplash: () -> Unit = {}
) {
    val strings = stringsFor(uiState.preferredLanguage)
    val activePatient = uiState.activePatient
    var showEditPatientDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showRegenCodeDialog by remember { mutableStateOf(false) }
    var generatedCode by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakSettings = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.HOME,
            patientFirstName = activePatient?.fullName?.substringBefore(' ') ?: "",
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.profileSettingsTitle,
            subtitle = activePatient?.fullName ?: strings.noPatientsYetTitle,
            onSpeakPage = speakSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Patient Profile Summary Card
            if (activePatient != null) {
                val computedAge = if (activePatient.dateOfBirth.isNotBlank()) {
                    MediCareProgressEngine.calculateAgeFromDob(activePatient.dateOfBirth)
                } else {
                    activePatient.age
                }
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
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PatientProfileAvatar(
                                    photoUri = activePatient.photoUri,
                                    patientName = activePatient.fullName,
                                    modifier = Modifier.size(68.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activePatient.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${String.format(strings.calculatedAgeTemplate, computedAge)} · ${strings.genderLabel(activePatient.gender)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MediCareTextSecondary
                                    )
                                    if (activePatient.dateOfBirth.isNotBlank()) {
                                        Text(
                                            text = "${strings.patientDobLabel}: ${activePatient.dateOfBirth}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MediCareTextSecondary
                                        )
                                    }
                                    Text(
                                        text = "${strings.bloodGroupOptionalLabel}: ${strings.bloodGroupLabel(activePatient.bloodGroup)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MediCareTextSecondary
                                    )
                                    if (activePatient.emergencyContactName.isNotBlank() || activePatient.emergencyContactPhone.isNotBlank()) {
                                        Text(
                                            text = "${strings.emergencyContactNameLabel}: ${
                                                listOf(
                                                    activePatient.emergencyContactName,
                                                    activePatient.emergencyContactPhone
                                                ).filter { it.isNotBlank() }.joinToString(" · ")
                                            }",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MediCareBluePrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onRequirePinUnlock { showEditPatientDialog = true }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.patientFormEditTitle, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Patient & Medicine Management Shortcuts (PIN-Protected)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenManagePatients,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.managePatientsBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenManageMedicines,
                            enabled = activePatient != null,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Medication, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.manageMedicinesBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Local Management PIN Security Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isManagementUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (uiState.isManagementUnlocked) MediCareGreenSuccess else MediCareAmber
                                )
                                Text(
                                    text = strings.pinProtectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusTag(
                                text = if (uiState.isManagementUnlocked) strings.pinUnlockedBadge else strings.pinLockedBadge,
                                containerColor = if (uiState.isManagementUnlocked) MediCareGreenContainer else MediCareAmberContainer,
                                contentColor = if (uiState.isManagementUnlocked) MediCareGreenSuccess else MediCareAmber
                            )
                        }
                        Text(
                            text = strings.unlockManagementSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MediCareTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (uiState.isManagementUnlocked) {
                                OutlinedButton(
                                    onClick = onLockManagement,
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(strings.lockManagementBtn, maxLines = 1)
                                }
                            } else {
                                Button(
                                    onClick = { onRequirePinUnlock {} },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(strings.unlockBtn, maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = { showChangePinDialog = true },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.changePinBtn, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { showRegenCodeDialog = true },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(strings.recoveryCodeTitle)
                        }
                    }
                }
            }

            // Language Settings Shortcut
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLanguageSettings),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MediCareBlueLight),
                    border = BorderStroke(1.5.dp, MediCareBluePrimary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = MediCareBluePrimary,
                                modifier = Modifier.size(30.dp)
                            )
                            Column {
                                Text(
                                    text = strings.languageSettingsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MediCareBluePrimary
                                )
                                Text(
                                    text = "${uiState.preferredLanguage.nativeLabel} · ${strings.languageSettingsSubtitle}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = strings.navLanguage,
                            tint = MediCareBluePrimary
                        )
                    }
                }
            }

            // Accessibility Toggles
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
                            title = strings.settingLargeTextTitle,
                            subtitle = strings.settingLargeTextSubtitle,
                            checked = uiState.largeTextMode,
                            onToggle = onToggleLargeText
                        )
                        SettingSwitchRow(
                            title = strings.settingVoiceTitle,
                            subtitle = strings.settingVoiceSubtitle,
                            checked = uiState.voiceRemindersEnabled,
                            onToggle = onToggleVoiceReminders
                        )
                        SettingSwitchRow(
                            title = strings.settingHideMedNamesTitle,
                            subtitle = strings.settingHideMedNamesSubtitle,
                            checked = uiState.hideMedicineNames,
                            onToggle = onToggleHideMedicineNames
                        )
                        SettingSwitchRow(
                            title = strings.settingBackgroundAlarmsTitle,
                            subtitle = strings.settingBackgroundAlarmsSubtitle,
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
                            Text(strings.btnTestBackgroundReminder)
                        }
                    }
                }
            }

            // About MediMitra Section with Official DICE Logo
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.medimitra_logo),
                                contentDescription = strings.appName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                            )
                            Column {
                                Text(
                                    text = strings.aboutMediMitraTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MediCareBluePrimary
                                )
                                Text(
                                    text = "${strings.appName} — ${strings.tagline}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        DiceAcknowledgementCard(diceLogoContentDesc = strings.diceLogoContentDesc)

                        OutlinedButton(
                            onClick = onPreviewSplash,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.btnViewSplashScreen)
                        }
                    }
                }
            }
        }
    }

    if (showEditPatientDialog && activePatient != null) {
        PatientProfileFormDialog(
            strings = strings,
            initialPatient = activePatient,
            defaultLanguage = uiState.preferredLanguage,
            onDismiss = { showEditPatientDialog = false },
            onSave = { draft ->
                if (onSavePatient(draft)) {
                    showEditPatientDialog = false
                }
            }
        )
    }

    if (showChangePinDialog) {
        var currentPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text(strings.changePinBtn, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { currentPin = it.filter { c -> c.isDigit() }.take(8); errorMsg = null },
                        label = { Text(strings.currentPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(8); errorMsg = null },
                        label = { Text(strings.newPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = it.filter { c -> c.isDigit() }.take(8); errorMsg = null },
                        label = { Text(strings.confirmPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MediCareCrimson, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        newPin.length < 4 -> errorMsg = strings.pinTooShortError
                        newPin != confirmPin -> errorMsg = strings.pinMismatchError
                        onChangePin(currentPin, newPin) -> showChangePinDialog = false
                        else -> errorMsg = strings.pinInvalidError
                    }
                }) {
                    Text(strings.changePinBtn)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showChangePinDialog = false }) {
                    Text(strings.btnCancel)
                }
            }
        )
    }

    if (showRegenCodeDialog) {
        var currentPin by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRegenCodeDialog = false },
            title = { Text(strings.recoveryCodeTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.unlockManagementSubtitle, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { currentPin = it.filter { c -> c.isDigit() }.take(8); errorMsg = null },
                        label = { Text(strings.currentPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MediCareCrimson, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val code = onRegenerateRecoveryCode(currentPin)
                    if (code != null) {
                        showRegenCodeDialog = false
                        generatedCode = code
                    } else {
                        errorMsg = strings.pinInvalidError
                    }
                }) {
                    Text(strings.btnContinue)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRegenCodeDialog = false }) {
                    Text(strings.btnCancel)
                }
            }
        )
    }

    val codeToShow = generatedCode
    if (codeToShow != null) {
        RecoveryCodeDialog(
            strings = strings,
            recoveryCode = codeToShow,
            onDismiss = { generatedCode = null }
        )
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
