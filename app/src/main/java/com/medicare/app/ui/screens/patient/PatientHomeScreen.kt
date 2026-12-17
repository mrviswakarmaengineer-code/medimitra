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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.DoseStatus
import com.medicare.app.model.UserRole
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.FoodTimingIllustration
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.PhysicalBoxGrid
import com.medicare.app.ui.components.TimeOfDayIllustration
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.components.boxPaletteFor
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

@Composable
fun PatientHomeScreen(
    uiState: MediCareUiState,
    onSelectPatient: (String) -> Unit,
    onOpenAddFamilyPatient: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenReminder: (String) -> Unit,
    onOpenAddMedicine: () -> Unit,
    onOpenBoxSection: (BoxCompartment) -> Unit,
    onOpenHistory: () -> Unit
) {
    val activePatient = uiState.activePatient
    val active = uiState.activeSchedules
    val taken = uiState.takenTodayCount
    val nextDue = active.firstOrNull {
        it.status == DoseStatus.UPCOMING || it.status == DoseStatus.SNOOZED
    } ?: active.firstOrNull()
    val isCaregiver = uiState.currentUser.role == UserRole.CAREGIVER

    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    val speakHome = {
        val message = if (nextDue != null && !isCaregiver) {
            VoiceReminderScripts.buildSpokenMessage(nextDue, uiState.preferredLanguage)
        } else {
            VoiceReminderScripts.buildGuidanceMessage(
                topic = VoiceGuidanceTopic.HOME,
                patientFirstName = activePatient.fullName.substringBefore(' '),
                language = uiState.preferredLanguage
            )
        }
        voicePlayer.speak(message, uiState.preferredLanguage)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = if (isCaregiver) "Caregiver View" else "MediMitra",
            subtitle = activePatient.fullName,
            showBrandLogo = !isCaregiver,
            onSpeakPage = speakHome
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Prominent Voice Guidance Bar for Patient
            item {
                VoiceSpeakButton(
                    label = if (isCaregiver) "Hear Summary" else "Hear Instructions",
                    large = true,
                    onClick = speakHome,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Caregiver-Only Management Controls (kept separate from simple patient UI)
            if (isCaregiver) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MediCareBlueLight),
                        border = BorderStroke(1.5.dp, MediCareBluePrimary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Family Caregiver Controls",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MediCareBluePrimary
                            )
                            Text(
                                text = "Caring for ${activePatient.fullName} · Verified prescriptions only",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.familyPatients, key = { it.id }) { member ->
                                    FilterChip(
                                        selected = member.id == uiState.activePatientId,
                                        onClick = { onSelectPatient(member.id) },
                                        label = { Text("${member.fullName.substringBefore(' ')} (${member.age})") }
                                    )
                                }
                                item {
                                    OutlinedButton(
                                        onClick = onOpenAddFamilyPatient,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("+ Patient")
                                    }
                                }
                            }
                            Button(
                                onClick = onOpenAddMedicine,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Verified Medicine + Photo")
                            }
                        }
                    }
                }
            } else if (uiState.familyPatients.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.familyPatients, key = { it.id }) { member ->
                            FilterChip(
                                selected = member.id == uiState.activePatientId,
                                onClick = { onSelectPatient(member.id) },
                                label = {
                                    Text(
                                        member.fullName.substringBefore(' '),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Picture-First Next Medicine Card
            if (nextDue != null) {
                item {
                    val palette = boxPaletteFor(nextDue.compartment)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(2.5.dp, palette.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = palette.background,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${nextDue.compartment.timeOfDay} · ${nextDue.timeLabel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.text,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                VoiceSpeakButton(
                                    label = "Hear",
                                    onClick = {
                                        val msg = VoiceReminderScripts.buildSpokenMessage(
                                            nextDue,
                                            uiState.preferredLanguage
                                        )
                                        voicePlayer.speak(msg, uiState.preferredLanguage)
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MedicinePhotoCard(
                                    medicineName = nextDue.medicineName,
                                    dosage = nextDue.dosage,
                                    compartment = nextDue.compartment,
                                    imageUri = nextDue.medicineImageUri,
                                    visualStyle = nextDue.visualStyle,
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .height(118.dp)
                                )
                                TimeOfDayIllustration(
                                    compartment = nextDue.compartment,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(118.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nextDue.medicineName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${nextDue.dosage} · ${nextDue.compartment.colorLabel} Box ${nextDue.compartment.code}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MediCareTextSecondary
                                    )
                                }
                                FoodTimingIllustration(
                                    foodInstruction = nextDue.foodInstruction,
                                    modifier = Modifier.size(54.dp)
                                )
                            }

                            FoodInstructionTag(foodInstruction = nextDue.foodInstruction)

                            Button(
                                onClick = { onOpenReminder(nextDue.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MediCareGreenSuccess)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "OPEN MEDICINE",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MediCareGreenContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MediCareGreenSuccess,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "All done for today",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MediCareGreenSuccess
                            )
                            if (isCaregiver) {
                                Button(onClick = onOpenAddMedicine) {
                                    Text("+ Add Medicine")
                                }
                            }
                        }
                    }
                }
            }

            // Picture-Based 4 Time-of-Day Medicine Box Cards
            item {
                Text(
                    text = "Tap Time of Day",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                PhysicalBoxGrid(
                    schedules = active,
                    selectedCompartment = null,
                    onSelectCompartment = onOpenBoxSection
                )
            }

            // Simple Visual Navigation Tiles (Medicines & History)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenSchedule),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = MediCareBluePrimary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Medicines",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$taken / ${active.size} done",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareGreenSuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenHistory),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MediCareBluePrimary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Past doses",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
