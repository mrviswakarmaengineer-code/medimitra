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
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.MediCareUiState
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
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun PatientHistoryScreen(uiState: MediCareUiState) {
    val strings = stringsFor(uiState.preferredLanguage)
    val activePatient = uiState.activePatient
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
            patientFirstName = activePatient?.fullName?.substringBefore(' ') ?: "",
            language = uiState.preferredLanguage
        )
        voicePlayer.speak(msg, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.medicineHistoryTitle,
            subtitle = activePatient?.let {
                String.format(strings.intakeLogSubtitleTemplate, it.fullName)
            } ?: strings.noPatientsYetTitle,
            onSpeakPage = speakHistory
        )

        if (activePatient == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(strings.noPatientsYetTitle, style = MaterialTheme.typography.titleLarge)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VoiceSpeakButton(
                    label = strings.hearHistoryGuide,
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
                            text = strings.safetyBannerHistory,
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
                        title = strings.metricTakenTitle,
                        value = taken.toString(),
                        subtitle = strings.metricPatientConfirmation,
                        accentColor = MediCareGreenSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    MetricSummaryCard(
                        title = strings.metricLaterMissedTitle,
                        value = other.toString(),
                        subtitle = strings.metricHelpAlertsLabel,
                        accentColor = MediCareBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (entries.isEmpty()) {
                item {
                    Text(
                        text = String.format(strings.noHistoryRecordedTemplate, activePatient.fullName),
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
                val localizedConfirmed = when (entry.status) {
                    DoseStatus.TAKEN -> String.format(strings.historyConfirmedByTemplate, activePatient.fullName)
                    DoseStatus.SNOOZED -> String.format(strings.historySnoozedByTemplate, activePatient.fullName)
                    DoseStatus.HELP_REQUESTED -> entry.confirmedBy.ifBlank {
                        String.format(strings.historyHelpByTemplate, strings.statusHelpNeeded)
                    }
                    DoseStatus.MISSED -> strings.historyMissedNote
                    DoseStatus.UPCOMING -> strings.statusDueNow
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
                                if (!uiState.hideMedicineNames) {
                                    Text(
                                        text = entry.medicineName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "${entry.dosage} · ${strings.boxWord} ${entry.compartment.code}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${strings.timeOfDayName(entry.compartment)} · ${entry.scheduledTime}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                            }
                            StatusTag(
                                text = strings.doseStatusLabel(entry.status),
                                containerColor = bg,
                                contentColor = fg
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodInstructionTag(
                                foodInstruction = entry.foodInstruction,
                                strings = strings
                            )
                            Text(
                                text = entry.actionTime,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }

                        Text(
                            text = localizedConfirmed,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )
                    }
                }
            }
        }
    }
}
