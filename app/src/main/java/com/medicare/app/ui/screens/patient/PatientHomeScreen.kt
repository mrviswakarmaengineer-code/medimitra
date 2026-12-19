package com.medicare.app.ui.screens.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.DailyDoseInstance
import com.medicare.app.model.MediCareUiState
import com.medicare.app.ui.components.CurrentMedicineHomeCard
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.PatientProfileAvatar
import com.medicare.app.ui.components.PhysicalBoxGrid
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun PatientHomeScreen(
    uiState: MediCareUiState,
    onOpenBoxSection: (BoxCompartment) -> Unit,
    onSwitchPatientClick: () -> Unit,
    onOpenReminder: (scheduleId: String, slotTime: String) -> Unit,
    onTaken: (scheduleId: String, slotTime: String) -> Unit,
    onSnooze: (scheduleId: String, slotTime: String) -> Unit,
    onNeedHelp: (scheduleId: String, reason: String, slotTime: String) -> Unit,
    onAddMedicineClick: () -> Unit
) {
    val activePatient = uiState.activePatient
    val strings = stringsFor(uiState.preferredLanguage)
    val progress = uiState.todayProgress
    val progressRatio = if (progress.total > 0) {
        progress.completed.toFloat() / progress.total.toFloat()
    } else {
        0f
    }

    var helpTargetInstance by remember { mutableStateOf<DailyDoseInstance?>(null) }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    if (activePatient == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            MediCareTopBar(
                title = strings.appName,
                subtitle = strings.noPatientsYetTitle,
                showBrandLogo = true
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.noPatientsYetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.noPatientsYetSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MediCareTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onSwitchPatientClick, shape = RoundedCornerShape(14.dp)) {
                    Text(strings.managePatientsBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val speakHome = {
        val message = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.HOME,
            patientFirstName = activePatient.fullName.substringBefore(' '),
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(message, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.appName,
            subtitle = activePatient.fullName,
            showBrandLogo = true,
            onSpeakPage = speakHome
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Patient Photo, Name, Greeting, Switch Patient & Daily Progress
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, MediCareBluePrimary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PatientProfileAvatar(
                                photoUri = activePatient.photoUri,
                                patientName = activePatient.fullName,
                                modifier = Modifier.size(70.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.currentGreeting(activePatient.fullName),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MediCareBluePrimary
                                )
                                Text(
                                    text = activePatient.fullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onSwitchPatientClick,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = strings.switchPatientBtn,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.switchPatientBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (progress.total > 0 && progress.completed == progress.total) {
                                    MediCareGreenContainer
                                } else {
                                    MediCareBlueLight
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = String.format(
                                        strings.todayProgressTemplate,
                                        progress.completed,
                                        progress.total
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (progress.total > 0 && progress.completed == progress.total) {
                                        MediCareGreenSuccess
                                    } else {
                                        MediCareBluePrimary
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = if (progress.total > 0 && progress.completed == progress.total) {
                                MediCareGreenSuccess
                            } else {
                                MediCareBluePrimary
                            },
                            trackColor = MediCareBlueLight
                        )
                    }
                }
            }

            // Dynamic CURRENT MEDICINE Card (Updates continuously from device local time & schedule)
            item {
                CurrentMedicineHomeCard(
                    resolution = uiState.currentMedicineResolution,
                    hideMedicineNames = uiState.hideMedicineNames,
                    strings = strings,
                    onSpeakMedicine = { sched ->
                        val msg = VoiceReminderScripts.buildSpokenMessage(sched, uiState.preferredLanguage)
                        voicePlayer.speak(msg, uiState.preferredLanguage)
                    },
                    onOpenReminder = onOpenReminder,
                    onTaken = { scheduleId, slotTime ->
                        val confirmScript = VoiceReminderScripts.buildGuidanceMessage(
                            topic = VoiceGuidanceTopic.TAKEN,
                            patientFirstName = activePatient.fullName.substringBefore(' '),
                            language = uiState.preferredLanguage
                        )
                        voicePlayer.speak(confirmScript, uiState.preferredLanguage)
                        onTaken(scheduleId, slotTime)
                    },
                    onSnooze = onSnooze,
                    onNeedHelp = { inst -> helpTargetInstance = inst },
                    onAddFirstMedicine = onAddMedicineClick
                )
            }

            // Prominent Voice Guidance Bar
            item {
                VoiceSpeakButton(
                    label = strings.hearInstructions,
                    large = true,
                    onClick = speakHome,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 4 Colour Medicine Box Cards
            item {
                Text(
                    text = strings.patientHomeBoxPrompt,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.tapTimeOfDay,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MediCareTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                PhysicalBoxGrid(
                    schedules = uiState.activeSchedules,
                    selectedCompartment = null,
                    onSelectCompartment = onOpenBoxSection,
                    strings = strings,
                    boxProgressMap = uiState.boxProgressMap
                )
            }
        }
    }

    val targetHelp = helpTargetInstance
    if (targetHelp != null) {
        val contactName = activePatient.emergencyContactName.ifBlank { strings.helpNoEmergencyContact }
        val contactPhone = activePatient.emergencyContactPhone.trim()
        AlertDialog(
            onDismissRequest = { helpTargetInstance = null },
            title = { Text(strings.helpDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (contactPhone.isNotBlank()) {
                            String.format(strings.helpDialogSubtitleTemplate, contactName, contactPhone)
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
                            Icon(Icons.Rounded.Call, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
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
                                onNeedHelp(targetHelp.scheduleId, reason, targetHelp.timeLabel)
                                helpTargetInstance = null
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
                OutlinedButton(onClick = { helpTargetInstance = null }) {
                    Text(strings.btnCancel)
                }
            }
        )
    }
}
