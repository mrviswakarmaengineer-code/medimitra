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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.MediCareUiState
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.ui.components.FoodInstructionTag
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.boxPaletteFor
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareCrimsonContainer
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary

@Composable
fun ManageMedicinesScreen(
    uiState: MediCareUiState,
    onAddMedicine: () -> Unit,
    onEditMedicine: (String) -> Unit,
    onConfirmDeleteMedicine: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = stringsFor(uiState.preferredLanguage)
    val activePatient = uiState.activePatient
    var pendingDeleteSchedule by remember { mutableStateOf<MedicationSchedule?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.manageMedicinesTitle,
            subtitle = activePatient?.fullName ?: "",
            showBack = true,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = onAddMedicine,
                    enabled = activePatient != null,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addMedicineBtn, fontWeight = FontWeight.Bold)
                }
            }

            if (uiState.activeSchedules.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.noScheduleTodayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.noScheduleTodaySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                    }
                }
            }

            items(uiState.activeSchedules, key = { it.id }) { schedule ->
                val palette = boxPaletteFor(schedule.compartment)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, MediCareOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MedicinePhotoCard(
                                medicineName = schedule.medicineName,
                                dosage = schedule.dosage,
                                compartment = schedule.compartment,
                                imageUri = schedule.medicineImageUri,
                                visualStyle = schedule.visualStyle,
                                boxWord = strings.boxWord,
                                modifier = Modifier.size(84.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listOf(schedule.medicineName, schedule.strength)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" "),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${schedule.dosage} · ${strings.medicineFormLabel(schedule.form)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                                Text(
                                    text = "${schedule.times.joinToString(", ")} · ${strings.colorName(schedule.compartment)} ${strings.boxWord} ${schedule.compartment.code}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.text
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                FoodInstructionTag(
                                    foodInstruction = schedule.foodInstruction,
                                    strings = strings,
                                    customText = schedule.customFoodInstruction
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEditMedicine(schedule.id) },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnEdit, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { pendingDeleteSchedule = schedule },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MediCareCrimson),
                                border = BorderStroke(1.dp, MediCareCrimson)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnDelete, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    val deleteTarget = pendingDeleteSchedule
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteSchedule = null },
            title = { Text(strings.deleteMedDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.deleteMedQuestion, fontWeight = FontWeight.SemiBold)
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MediCareOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("${strings.deleteMedPatientLabel}: ${activePatient?.fullName ?: ""}")
                            Text("${strings.deleteMedNameLabel}: ${deleteTarget.medicineName}")
                            Text(
                                "${strings.deleteMedStrengthLabel}: ${
                                    listOf(deleteTarget.strength, deleteTarget.dosage)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                }"
                            )
                        }
                    }
                    Surface(
                        color = MediCareCrimsonContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MediCareCrimson)
                            Text(
                                text = strings.deleteMedDoctorWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MediCareCrimson,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmDeleteMedicine(deleteTarget.id)
                        pendingDeleteSchedule = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MediCareCrimson)
                ) {
                    Text(strings.btnConfirmDelete)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingDeleteSchedule = null }) {
                    Text(strings.btnCancelUpper)
                }
            }
        )
    }
}
