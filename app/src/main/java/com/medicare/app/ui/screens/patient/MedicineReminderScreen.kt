package com.medicare.app.ui.screens.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.MediCareUiState
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.FoodTimingIllustration
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.PatientProfileAvatar
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.components.TimeOfDayIllustration
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.components.boxPaletteFor
import com.medicare.app.ui.theme.MediCareAmber
import com.medicare.app.ui.theme.MediCareAmberContainer
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareCrimsonContainer
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun MedicineReminderScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onTaken: (scheduleId: String, slotTime: String) -> Unit,
    onSnooze: (scheduleId: String, slotTime: String) -> Unit,
    onNeedHelp: (scheduleId: String, reason: String, slotTime: String) -> Unit
) {
    val strings = stringsFor(uiState.preferredLanguage)
    val activePatient = uiState.activePatient
    val instance = uiState.activeReminderInstance
    val schedule = instance?.schedule ?: uiState.activeReminderSchedule
    val slotTime = instance?.timeLabel ?: uiState.activeReminderSlotTime ?: schedule?.timeLabel ?: ""
    val isAlreadyTaken = instance?.status == DoseStatus.TAKEN

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    var showHelpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(schedule?.id, slotTime, uiState.voiceRemindersEnabled, uiState.preferredLanguage) {
        if (schedule != null && uiState.voiceRemindersEnabled) {
            val script = VoiceReminderScripts.buildSpokenMessage(schedule, uiState.preferredLanguage)
            voicePlayer.speak(script, uiState.preferredLanguage)
        }
    }

    val speakReminder = {
        if (schedule != null) {
            val script = VoiceReminderScripts.buildSpokenMessage(
                schedule,
                uiState.preferredLanguage
            )
            voicePlayer.speak(script, uiState.preferredLanguage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.medicineTimeTitle,
            subtitle = if (slotTime.isNotBlank()) slotTime else strings.noReminderSubtitle,
            showBack = true,
            onBack = onBack,
            onSpeakPage = speakReminder
        )

        if (activePatient == null || schedule == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (activePatient == null) strings.noPatientsYetTitle else strings.allCompletedToday,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            return
        }

        val boxPalette = boxPaletteFor(schedule.compartment)
        val medNameLine = listOf(schedule.medicineName, schedule.strength).filter { it.isNotBlank() }.joinToString(" ")
        val dosageFormLine = "${schedule.dosage} · ${strings.medicineFormLabel(schedule.form)}"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MediCareOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PatientProfileAvatar(
                        photoUri = activePatient.photoUri,
                        patientName = activePatient.fullName,
                        modifier = Modifier.size(48.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = String.format(strings.notifPatientPrefixTemplate, activePatient.fullName),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (instance != null) {
                            StatusTag(
                                text = strings.doseStatusLabel(instance.status),
                                containerColor = if (isAlreadyTaken) MediCareGreenContainer else MediCareBlueLight,
                                contentColor = if (isAlreadyTaken) MediCareGreenSuccess else MediCareBluePrimary
                            )
                        }
                    }
                }
            }

            VoiceSpeakButton(
                label = strings.hearReminderAgain,
                large = true,
                onClick = speakReminder,
                modifier = Modifier.fillMaxWidth()
            )

            MedicinePhotoCard(
                medicineName = schedule.medicineName,
                dosage = schedule.dosage,
                compartment = schedule.compartment,
                imageUri = schedule.medicineImageUri,
                visualStyle = schedule.visualStyle,
                boxWord = strings.boxWord,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = boxPalette.background),
                border = BorderStroke(2.dp, boxPalette.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeOfDayIllustration(
                        compartment = schedule.compartment,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.colorName(schedule.compartment)} · ${strings.timeOfDayName(schedule.compartment)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = boxPalette.text
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${strings.sectionLabel} ${schedule.compartment.code} · $slotTime",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = boxPalette.text,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MediCareOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!uiState.hideMedicineNames) {
                            Text(
                                text = medNameLine,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = dosageFormLine,
                            style = if (uiState.hideMedicineNames) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                            fontWeight = if (uiState.hideMedicineNames) FontWeight.Bold else FontWeight.Normal,
                            color = if (uiState.hideMedicineNames) MaterialTheme.colorScheme.onSurface else MediCareTextSecondary
                        )
                        Text(
                            text = slotTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MediCareBluePrimary
                        )
                        FoodInstructionTag(
                            foodInstruction = schedule.foodInstruction,
                            strings = strings,
                            customText = schedule.customFoodInstruction
                        )
                        if (schedule.additionalInstructions.isNotBlank()) {
                            Text(
                                text = schedule.additionalInstructions,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                    }
                    FoodTimingIllustration(
                        foodInstruction = schedule.foodInstruction,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val confirmScript = VoiceReminderScripts.buildGuidanceMessage(
                        topic = VoiceGuidanceTopic.TAKEN,
                        patientFirstName = activePatient.fullName.substringBefore(' '),
                        language = uiState.preferredLanguage
                    )
                    voicePlayer.speak(confirmScript, uiState.preferredLanguage)
                    onTaken(schedule.id, slotTime)
                },
                enabled = !isAlreadyTaken,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MediCareGreenSuccess)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isAlreadyTaken) strings.statusTaken else strings.btnTaken,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!isAlreadyTaken) {
                Button(
                    onClick = {
                        val laterScript = VoiceReminderScripts.buildGuidanceMessage(
                            topic = VoiceGuidanceTopic.REMIND_LATER,
                            patientFirstName = activePatient.fullName.substringBefore(' '),
                            language = uiState.preferredLanguage
                        )
                        voicePlayer.speak(laterScript, uiState.preferredLanguage)
                        onSnooze(schedule.id, slotTime)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MediCareAmberContainer,
                        contentColor = MediCareAmber
                    ),
                    border = BorderStroke(2.dp, MediCareAmber)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.btnRemindMeLater,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { showHelpDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MediCareCrimson),
                    border = BorderStroke(2.dp, MediCareCrimson)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.btnNeedHelp,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                color = MediCareCrimsonContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MediCareCrimson
                    )
                    Text(
                        text = strings.safetyBannerReminder,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MediCareCrimson
                    )
                }
            }
        }
    }

    if (showHelpDialog && activePatient != null && schedule != null) {
        val contactName = activePatient.emergencyContactName.trim()
        val contactPhone = activePatient.emergencyContactPhone.trim()
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(strings.helpDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (contactName.isNotBlank() || contactPhone.isNotBlank()) {
                            String.format(
                                strings.helpDialogSubtitleTemplate,
                                contactName.ifBlank { strings.emergencyContactNameLabel },
                                contactPhone
                            )
                        } else {
                            strings.helpNoEmergencyContact
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (contactPhone.isNotBlank()) {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactPhone"))
                                context.startActivity(dialIntent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MediCareGreenSuccess)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.callEmergencyContactBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                    listOf(
                        strings.helpReasonBox,
                        strings.helpReasonFood,
                        strings.helpReasonDizzy
                    ).forEach { reason ->
                        Button(
                            onClick = {
                                val helpScript = VoiceReminderScripts.buildGuidanceMessage(
                                    topic = VoiceGuidanceTopic.HELP,
                                    patientFirstName = activePatient.fullName.substringBefore(' '),
                                    language = uiState.preferredLanguage
                                )
                                voicePlayer.speak(helpScript, uiState.preferredLanguage)
                                onNeedHelp(schedule.id, reason, slotTime)
                                showHelpDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MediCareBlueLight,
                                contentColor = MediCareBluePrimary
                            )
                        ) {
                            Text(reason)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(onClick = { showHelpDialog = false }) {
                    Text(strings.btnCancel)
                }
            }
        )
    }
}
