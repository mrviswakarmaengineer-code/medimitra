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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.ui.components.FoodTimingIllustration
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary

@Composable
fun FoodTimingScreen(
    selectedFoodInstruction: FoodInstruction,
    customFoodInstruction: String,
    language: VoiceLanguage = VoiceLanguage.ENGLISH,
    onSelectFoodInstruction: (FoodInstruction, String) -> Unit,
    onConfirm: () -> Unit
) {
    val strings = stringsFor(language)
    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.foodTimingTitle,
            subtitle = strings.foodTimingSubtitle,
            showBack = true,
            onBack = onConfirm
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(FoodInstruction.entries) { option ->
                val selected = selectedFoodInstruction == option
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFoodInstruction(option, customFoodInstruction) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MediCareBlueLight else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MediCareBluePrimary else MediCareOutline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onSelectFoodInstruction(option, customFoodInstruction) }
                        )
                        FoodTimingIllustration(
                            foodInstruction = option,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.foodLabel(option),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.foodNote(option),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MediCareTextSecondary
                            )
                        }
                    }
                }
            }

            if (selectedFoodInstruction == FoodInstruction.CUSTOM) {
                item {
                    OutlinedTextField(
                        value = customFoodInstruction,
                        onValueChange = { onSelectFoodInstruction(FoodInstruction.CUSTOM, it) },
                        label = { Text(strings.customFoodInstructionLabel) },
                        placeholder = { Text(strings.customFoodInstructionPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = String.format(
                            strings.confirmFoodTimingTemplate,
                            strings.foodLabel(selectedFoodInstruction)
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
