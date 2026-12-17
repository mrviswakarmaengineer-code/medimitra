package com.medicare.app.ui.screens.patient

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.UserRole
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.FoodTimingIllustration
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.StatusTag
import com.medicare.app.ui.components.TimeOfDayIllustration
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
import com.medicare.app.viewmodel.MediCareUiState
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun TodayScheduleScreen(
    uiState: MediCareUiState,
    onOpenReminder: (String) -> Unit,
    onAddMedicine: () -> Unit
) {
    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakPage = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.SCHEDULE,
            patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = "Today's Medicines",
            subtitle = "${uiState.activePatient.fullName} · ${uiState.takenTodayCount} of ${uiState.activeSchedules.size} taken",
            onSpeakPage = speakPage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VoiceSpeakButton(
                    label = "Hear Today's Medicines",
                    large = true,
                    onClick = speakPage,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.currentUser.role == UserRole.CAREGIVER) {
                item {
                    OutlinedButton(
                        onClick = onAddMedicine,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+ Add Medicine (Caregiver)", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            if (uiState.activeSchedules.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MediCareBlueLight)
                    ) {
                        Text(
                            text = "No medicines scheduled yet for ${uiState.activePatient.fullName}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MediCareBluePrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            items(uiState.activeSchedules, key = { it.id }) { schedule ->
                val (bg, fg) = when (schedule.status) {
                    DoseStatus.TAKEN -> MediCareGreenContainer to MediCareGreenSuccess
                    DoseStatus.UPCOMING -> MediCareBlueLight to MediCareBluePrimary
                    DoseStatus.SNOOZED -> MediCareAmberContainer to MediCareAmber
                    DoseStatus.MISSED, DoseStatus.HELP_REQUESTED -> MediCareCrimsonContainer to MediCareCrimson
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenReminder(schedule.id) },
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MedicinePhotoCard(
                                medicineName = schedule.medicineName,
                                dosage = schedule.dosage,
                                compartment = schedule.compartment,
                                imageUri = schedule.medicineImageUri,
                                visualStyle = schedule.visualStyle,
                                modifier = Modifier
                                    .width(116.dp)
                                    .height(78.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${schedule.compartment.timeOfDay} · ${schedule.timeLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MediCareBluePrimary
                                    )
                                    StatusTag(
                                        text = schedule.status.label,
                                        containerColor = bg,
                                        contentColor = fg
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = schedule.medicineName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = schedule.dosage,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MediCareTextSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TimeOfDayIllustration(
                                    compartment = schedule.compartment,
                                    modifier = Modifier.size(34.dp)
                                )
                                FoodTimingIllustration(
                                    foodInstruction = schedule.foodInstruction,
                                    modifier = Modifier.size(34.dp)
                                )
                                FoodInstructionTag(foodInstruction = schedule.foodInstruction)
                            }
                            VoiceSpeakButton(
                                label = "Hear",
                                onClick = {
                                    val spoken = VoiceReminderScripts.buildSpokenMessage(
                                        schedule,
                                        uiState.preferredLanguage
                                    )
                                    voicePlayer.speak(spoken, uiState.preferredLanguage)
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
                            Text(
                                text = if (schedule.status == DoseStatus.TAKEN) "View Details" else "Open Medicine",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
