package com.medicare.app.ui.screens.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MetricSummaryCard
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
fun PatientHistoryScreen(uiState: MediCareUiState) {
    val entries = uiState.activeHistoryEntries
    val taken = entries.count { it.status == DoseStatus.TAKEN }
    val other = entries.count { it.status != DoseStatus.TAKEN }

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakHistory = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.HISTORY,
            patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = "Medicine History",
            subtitle = "${uiState.activePatient.fullName} · Intake log",
            onSpeakPage = speakHistory
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VoiceSpeakButton(
                    label = "Hear History Guide",
                    large = true,
                    onClick = speakHistory,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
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
                            text = "Never double a missed dose. Wait for the next scheduled time or call your caregiver.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MediCareCrimson
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricSummaryCard(
                        title = "Taken",
                        value = taken.toString(),
                        subtitle = "Patient confirmation",
                        accentColor = MediCareGreenSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    MetricSummaryCard(
                        title = "Later / Missed",
                        value = other.toString(),
                        subtitle = "Caregiver notified",
                        accentColor = MediCareBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (entries.isEmpty()) {
                item {
                    Text(
                        text = "No dose history recorded yet for ${uiState.activePatient.fullName}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MediCareTextSecondary
                    )
                }
            }

            items(entries, key = { it.id }) { entry ->
                val (bg, fg) = when (entry.status) {
                    DoseStatus.TAKEN -> MediCareGreenContainer to MediCareGreenSuccess
                    DoseStatus.SNOOZED -> MediCareAmberContainer to MediCareAmber
                    DoseStatus.MISSED, DoseStatus.HELP_REQUESTED -> MediCareCrimsonContainer to MediCareCrimson
                    DoseStatus.UPCOMING -> MediCareBlueLight to MediCareBluePrimary
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TimeOfDayIllustration(
                                compartment = entry.compartment,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.medicineName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${entry.compartment.timeOfDay} · ${entry.scheduledTime}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                            }
                            StatusTag(
                                text = entry.status.label,
                                containerColor = bg,
                                contentColor = fg
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodInstructionTag(foodInstruction = entry.foodInstruction)
                            Text(
                                text = entry.actionTime,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }

                        Text(
                            text = entry.confirmedBy,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )
                    }
                }
            }
        }
    }
}
