package com.medicare.app.ui.screens.patient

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
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.FoodTimingIllustration
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.TimeOfDayIllustration
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.components.boxPaletteFor
import com.medicare.app.ui.theme.MediCareAmber
import com.medicare.app.ui.theme.MediCareAmberContainer
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareCrimsonContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.MediCareUiState
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun MedicineReminderScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onTaken: (String) -> Unit,
    onSnooze: (String) -> Unit,
    onNeedHelp: (String, String) -> Unit
) {
    val schedule = uiState.activeReminderSchedule
    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    var showHelpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(schedule?.id, uiState.voiceRemindersEnabled, uiState.preferredLanguage) {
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
            title = "Medicine Time",
            subtitle = schedule?.timeLabel ?: "No reminder",
            showBack = true,
            onBack = onBack,
            onSpeakPage = speakReminder
        )

        if (schedule == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("All medicines completed for today.", style = MaterialTheme.typography.titleLarge)
            }
            return
        }

        val boxPalette = boxPaletteFor(schedule.compartment)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Replay Voice Button
            VoiceSpeakButton(
                label = "Hear Reminder Again",
                large = true,
                onClick = speakReminder,
                modifier = Modifier.fillMaxWidth()
            )

            // Large Medicine Photograph as Primary Visual Identifier
            MedicinePhotoCard(
                medicineName = schedule.medicineName,
                dosage = schedule.dosage,
                compartment = schedule.compartment,
                imageUri = schedule.medicineImageUri,
                visualStyle = schedule.visualStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )

            // Time-of-Day Picture + Box Colour + Secondary Section Identifier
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
                            text = "${schedule.compartment.colorLabel} · ${schedule.compartment.timeOfDay}",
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
                                text = "Section ${schedule.compartment.code} · ${schedule.timeLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = boxPalette.text,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Medicine Name, Dosage & Food Timing Picture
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
                        Text(
                            text = schedule.medicineName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = schedule.dosage,
                            style = MaterialTheme.typography.titleLarge,
                            color = MediCareTextSecondary
                        )
                        FoodInstructionTag(foodInstruction = schedule.foodInstruction)
                    }
                    FoodTimingIllustration(
                        foodInstruction = schedule.foodInstruction,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            // Three Large Picture + Label Action Buttons
            Button(
                onClick = {
                    val confirmScript = VoiceReminderScripts.buildGuidanceMessage(
                        topic = VoiceGuidanceTopic.TAKEN,
                        patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
                        language = uiState.preferredLanguage
                    )
                    voicePlayer.speak(confirmScript, uiState.preferredLanguage)
                    onTaken(schedule.id)
                },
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
                    text = "TAKEN",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    val laterScript = VoiceReminderScripts.buildGuidanceMessage(
                        topic = VoiceGuidanceTopic.REMIND_LATER,
                        patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
                        language = uiState.preferredLanguage
                    )
                    voicePlayer.speak(laterScript, uiState.preferredLanguage)
                    onSnooze(schedule.id)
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
                    text = "REMIND ME LATER",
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
                    text = "NEED HELP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Safety Requirement Banner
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
                        text = "Patient confirmation only · Never double a missed dose.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MediCareCrimson
                    )
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Notify Family Caregiver") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tap a reason to alert ${uiState.currentUser.linkedPersonName}:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    listOf(
                        "Cannot open medicine box",
                        "Not sure about food timing",
                        "Feeling dizzy or unwell"
                    ).forEach { reason ->
                        Button(
                            onClick = {
                                val helpScript = VoiceReminderScripts.buildGuidanceMessage(
                                    topic = VoiceGuidanceTopic.HELP,
                                    patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
                                    language = uiState.preferredLanguage
                                )
                                voicePlayer.speak(helpScript, uiState.preferredLanguage)
                                onNeedHelp(schedule.id, reason)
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
                    Text("Cancel")
                }
            }
        )
    }
}
