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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.DailyDoseInstance
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.MediCareUiState
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.PhysicalBoxGrid
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.components.VoiceSpeakButton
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
fun MedicineBoxScreen(
    uiState: MediCareUiState,
    onSelectCompartment: (BoxCompartment?) -> Unit,
    onOpenReminder: (scheduleId: String, slotTime: String) -> Unit,
    onTaken: (scheduleId: String, slotTime: String) -> Unit,
    onSnooze: (scheduleId: String, slotTime: String) -> Unit,
    onNeedHelp: (scheduleId: String, reason: String, slotTime: String) -> Unit,
    onAddMedicineClick: () -> Unit
) {
    val strings = stringsFor(uiState.preferredLanguage)
    val activePatient = uiState.activePatient
    val selectedBox = uiState.selectedCompartment
    val filteredInstances = if (selectedBox == null) {
        emptyList()
    } else {
        uiState.todayDoseInstances.filter { it.compartment == selectedBox }
    }

    var helpTargetInstance by remember { mutableStateOf<DailyDoseInstance?>(null) }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakBox = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.BOX,
            patientFirstName = activePatient?.fullName?.substringBefore(' ') ?: "",
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.myMedicineBoxTitle,
            subtitle = "${activePatient?.fullName ?: ""} · ${strings.colorYellow} · ${strings.colorPink} · ${strings.colorBlue} · ${strings.colorPurple}",
            onSpeakPage = speakBox
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VoiceSpeakButton(
                    label = strings.hearBoxGuide,
                    large = true,
                    onClick = speakBox,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                PhysicalBoxGrid(
                    schedules = uiState.activeSchedules,
                    selectedCompartment = selectedBox,
                    strings = strings,
                    boxProgressMap = uiState.boxProgressMap,
                    onSelectCompartment = { box ->
                        onSelectCompartment(if (selectedBox == box) null else box)
                    }
                )
            }

            item {
                OutlinedButton(
                    onClick = onAddMedicineClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addMedicineBtn, fontWeight = FontWeight.Bold)
                }
            }

            if (selectedBox == null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MediCareOutline)
                    ) {
                        Text(
                            text = strings.boxTapPrompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MediCareTextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                val boxCounts = uiState.boxProgressMap[selectedBox]
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.timeOfDayName(selectedBox)} · ${strings.colorName(selectedBox)} (${strings.boxWord} ${selectedBox.code})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (boxCounts != null) {
                                Text(
                                    text = String.format(
                                        strings.todayProgressTemplate,
                                        boxCounts.completed,
                                        boxCounts.total
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MediCareBluePrimary
                                )
                            }
                        }
                        TextButton(onClick = { onSelectCompartment(null) }) {
                            Text(strings.btnClose)
                        }
                    }
                }

                if (filteredInstances.isEmpty()) {
                    item {
                        Text(
                            text = String.format(
                                strings.noMedicinesInSectionTemplate,
                                activePatient?.fullName ?: ""
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MediCareTextSecondary
                        )
                    }
                }

                items(filteredInstances, key = { it.instanceKey }) { inst ->
                    val schedule = inst.schedule
                    val isTaken = inst.status == DoseStatus.TAKEN
                    val (bg, fg) = when (inst.status) {
                        DoseStatus.TAKEN -> MediCareGreenContainer to MediCareGreenSuccess
                        DoseStatus.SNOOZED -> MediCareAmberContainer to MediCareAmber
                        DoseStatus.MISSED, DoseStatus.HELP_REQUESTED -> MediCareCrimsonContainer to MediCareCrimson
                        DoseStatus.UPCOMING -> MediCareBlueLight to MediCareBluePrimary
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, if (isTaken) MediCareGreenSuccess else MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MedicinePhotoCard(
                                    medicineName = inst.medicineName,
                                    dosage = inst.dosage,
                                    compartment = inst.compartment,
                                    imageUri = schedule.medicineImageUri,
                                    visualStyle = schedule.visualStyle,
                                    boxWord = strings.boxWord,
                                    modifier = Modifier
                                        .width(108.dp)
                                        .height(78.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusTag(
                                        text = strings.doseStatusLabel(inst.status),
                                        containerColor = bg,
                                        contentColor = fg
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (!uiState.hideMedicineNames) {
                                        Text(
                                            text = listOf(inst.medicineName, inst.strength).filter { it.isNotBlank() }.joinToString(" "),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${inst.dosage} · ${strings.medicineFormLabel(inst.form)} · ${inst.timeLabel}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (uiState.hideMedicineNames) FontWeight.Bold else FontWeight.Normal,
                                        color = if (uiState.hideMedicineNames) MaterialTheme.colorScheme.onSurface else MediCareTextSecondary
                                    )
                                    Text(
                                        text = "${strings.colorName(inst.compartment)} ${strings.timeOfDayName(inst.compartment)} · ${strings.sectionLabel} ${inst.compartment.code}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MediCareTextSecondary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FoodInstructionTag(
                                    foodInstruction = inst.foodInstruction,
                                    strings = strings,
                                    customText = inst.customFoodInstruction
                                )
                                VoiceSpeakButton(
                                    label = strings.hearShort,
                                    onClick = {
                                        val msg = VoiceReminderScripts.buildSpokenMessage(
                                            schedule,
                                            uiState.preferredLanguage
                                        )
                                        voicePlayer.speak(msg, uiState.preferredLanguage)
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val confirmScript = VoiceReminderScripts.buildGuidanceMessage(
                                            topic = VoiceGuidanceTopic.TAKEN,
                                            patientFirstName = activePatient?.fullName?.substringBefore(' ') ?: "",
                                            language = uiState.preferredLanguage
                                        )
                                        voicePlayer.speak(confirmScript, uiState.preferredLanguage)
                                        onTaken(inst.scheduleId, inst.timeLabel)
                                    },
                                    enabled = !isTaken,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MediCareGreenSuccess)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.btnTaken, fontWeight = FontWeight.Bold, maxLines = 1)
                                }

                                OutlinedButton(
                                    onClick = { onOpenReminder(inst.scheduleId, inst.timeLabel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(strings.openMedicineBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }

                            if (!isTaken) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onSnooze(inst.scheduleId, inst.timeLabel) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.AccessTime, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.btnRemindMeLater, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { helpTargetInstance = inst },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MediCareCrimson),
                                        border = BorderStroke(1.5.dp, MediCareCrimson)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.btnNeedHelp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val targetHelp = helpTargetInstance
    if (targetHelp != null && activePatient != null) {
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
