package com.medicare.app.ui.screens.patient

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.MedicinePhotoCard
import com.medicare.app.ui.components.TimeOfDayIllustration
import com.medicare.app.ui.components.boxPaletteFor
import com.medicare.app.ui.components.saveBitmapToInternalStorage
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareTextSecondary

@Composable
fun AddMedicineScreen(
    activePatientName: String,
    selectedFoodInstruction: FoodInstruction,
    onBack: () -> Unit,
    onOpenFoodTimingPicker: () -> Unit,
    onSaveMedicine: (
        medicineName: String,
        dosage: String,
        compartment: BoxCompartment,
        timeLabel: String,
        foodInstruction: FoodInstruction,
        prescriptionCode: String,
        prescribingDoctor: String,
        medicineImageUri: String?,
        visualStyle: MedicineVisualStyle
    ) -> Unit
) {
    val context = LocalContext.current
    var medicineName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1 Tablet") }
    var timeLabel by remember { mutableStateOf("09:00 AM") }
    var compartment by remember { mutableStateOf(BoxCompartment.A) }
    var prescriptionCode by remember { mutableStateOf("") }
    var prescribingDoctor by remember { mutableStateOf("") }
    var medicineImageUri by remember { mutableStateOf<String?>(null) }
    var visualStyle by remember { mutableStateOf(MedicineVisualStyle.WHITE_STRIP) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val saved = saveBitmapToInternalStorage(context, bitmap, "med_photo")
            if (saved != null) {
                medicineImageUri = saved
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            medicineImageUri = uri.toString()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = "Add Medicine",
            subtitle = "Caregiver Entry · $activePatientName",
            showBack = true,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MediCareBlueLight)
                ) {
                    Text(
                        text = "Caregiver only: Enter verified prescription details and upload a clear photo of the actual medicine strip or bottle for $activePatientName.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MediCareBluePrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Medicine Strip / Bottle Photograph Upload
            item {
                Text(
                    text = "Medicine Strip / Bottle Photo *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                MedicinePhotoCard(
                    medicineName = medicineName.ifBlank { "Medicine Preview" },
                    dosage = dosage,
                    compartment = compartment,
                    imageUri = medicineImageUri,
                    visualStyle = visualStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Take Photo")
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload Photo")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Or pick default strip look:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MediCareTextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MedicineVisualStyle.entries) { style ->
                        FilterChip(
                            selected = visualStyle == style && medicineImageUri == null,
                            onClick = {
                                medicineImageUri = null
                                visualStyle = style
                            },
                            label = { Text(style.label) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = medicineName,
                    onValueChange = { medicineName = it },
                    label = { Text("Medicine Name *") },
                    placeholder = { Text("e.g. Metformin ER 500 mg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("Reminder Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            item {
                Text(
                    text = "Time of Day & Physical Box Section",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val pairs = listOf(
                        BoxCompartment.A to BoxCompartment.B,
                        BoxCompartment.C to BoxCompartment.D
                    )
                    pairs.forEach { (left, right) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(left, right).forEach { box ->
                                val palette = boxPaletteFor(box)
                                val selected = compartment == box
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { compartment = box },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = palette.background),
                                    border = BorderStroke(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = palette.border
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TimeOfDayIllustration(
                                            compartment = box,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Column {
                                            Text(
                                                text = box.timeOfDay,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Text(
                                                text = "${box.colorLabel} · Box ${box.code}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.text
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Food Timing Instruction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFoodTimingPicker),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MediCareBluePrimary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedFoodInstruction.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MediCareBluePrimary
                            )
                            Text(
                                text = selectedFoodInstruction.shortNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Choose Food Timing",
                            tint = MediCareBluePrimary
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = prescriptionCode,
                        onValueChange = { prescriptionCode = it },
                        label = { Text("Prescription Ref") },
                        placeholder = { Text("RX-2026-9012") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = prescribingDoctor,
                        onValueChange = { prescribingDoctor = it },
                        label = { Text("Doctor Name") },
                        placeholder = { Text("Dr. Nair") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        onSaveMedicine(
                            medicineName,
                            dosage,
                            compartment,
                            timeLabel,
                            selectedFoodInstruction,
                            prescriptionCode,
                            prescribingDoctor,
                            medicineImageUri,
                            visualStyle
                        )
                    },
                    enabled = medicineName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Save to Box ${compartment.code} (${compartment.colorLabel})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
