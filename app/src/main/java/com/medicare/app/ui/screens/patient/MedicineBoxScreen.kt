package com.medicare.app.ui.screens.patient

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.model.BoxCompartment
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.PhysicalBoxGrid
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.MediCareUiState
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun MedicineBoxScreen(
    uiState: MediCareUiState,
    onSelectCompartment: (BoxCompartment?) -> Unit,
    onOpenReminder: (String) -> Unit
) {
    val filtered = uiState.activeSchedules.filter {
        uiState.selectedCompartment == null || it.compartment == uiState.selectedCompartment
    }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakBox = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.BOX,
            patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = "My Medicine Box",
            subtitle = "${uiState.activePatient.fullName} · Yellow · Pink · Blue · Purple",
            onSpeakPage = speakBox
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VoiceSpeakButton(
                    label = "Hear Box Guide",
                    large = true,
                    onClick = speakBox,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                PhysicalBoxGrid(
                    schedules = uiState.activeSchedules,
                    selectedCompartment = uiState.selectedCompartment,
                    onSelectCompartment = { box ->
                        onSelectCompartment(if (uiState.selectedCompartment == box) null else box)
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.selectedCompartment?.let { "${it.timeOfDay} · ${it.colorLabel} (Box ${it.code})" }
                            ?: "All Medicine Photos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.selectedCompartment != null) {
                        TextButton(onClick = { onSelectCompartment(null) }) {
                            Text("Show All")
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Text(
                        text = "No medicines assigned to this box section for ${uiState.activePatient.fullName}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MediCareTextSecondary
                    )
                }
            }

            items(filtered, key = { it.id }) { schedule ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MediCareOutline)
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
                                medicineName = schedule.medicineName,
                                dosage = schedule.dosage,
                                compartment = schedule.compartment,
                                imageUri = schedule.medicineImageUri,
                                visualStyle = schedule.visualStyle,
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(74.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = schedule.medicineName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${schedule.dosage} · ${schedule.timeLabel}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MediCareTextSecondary
                                )
                                Text(
                                    text = "${schedule.compartment.colorLabel} ${schedule.compartment.timeOfDay} · Box ${schedule.compartment.code}",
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
                            FoodInstructionTag(foodInstruction = schedule.foodInstruction)
                            VoiceSpeakButton(
                                label = "Hear",
                                onClick = {
                                    val msg = VoiceReminderScripts.buildSpokenMessage(
                                        schedule,
                                        uiState.preferredLanguage
                                    )
                                    voicePlayer.speak(msg, uiState.preferredLanguage)
                                }
                            )
                        }

                        Button(
                            onClick = { onOpenReminder(schedule.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Open Medicine", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
