package com.medicare.app.ui.screens.shared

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.ui.components.MediCareTopBar
import com.medicare.app.ui.components.VoiceSpeakButton
import com.medicare.app.ui.theme.MediCareAmber
import com.medicare.app.ui.theme.MediCareAmberContainer
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.voice.VoiceAvailabilityStatus
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

@Composable
fun LanguageSettingsScreen(
    patientFirstName: String,
    preferredLanguage: VoiceLanguage,
    onSelectLanguage: (VoiceLanguage) -> Unit,
    onBack: () -> Unit
) {
    val strings = stringsFor(preferredLanguage)
    val context = LocalContext.current
    val voicePlayer = remember { VoiceReminderPlayer(context) }
    var ttsStatus by remember { mutableStateOf(VoiceAvailabilityStatus.CHECKING) }

    DisposableEffect(Unit) {
        onDispose { voicePlayer.shutdown() }
    }

    LaunchedEffect(preferredLanguage) {
        voicePlayer.checkAvailabilityAsync(preferredLanguage) { status ->
            ttsStatus = status
        }
    }

    val speakSample = {
        val msg = VoiceReminderScripts.buildGuidanceMessage(
            topic = VoiceGuidanceTopic.HOME,
            patientFirstName = patientFirstName,
            language = preferredLanguage
        )
        voicePlayer.speak(msg, preferredLanguage) { status ->
            ttsStatus = status
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MediCareTopBar(
            title = strings.languageSettingsTitle,
            subtitle = strings.languageSettingsSubtitle,
            showBack = true,
            onBack = onBack,
            onSpeakPage = speakSample
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(VoiceLanguage.entries) { language ->
                val isSelected = preferredLanguage == language
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectLanguage(language) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MediCareBlueLight else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) MediCareBluePrimary else MediCareOutline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = language.nativeLabel,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MediCareBluePrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = language.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediCareTextSecondary
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = language.nativeLabel,
                                tint = MediCareBluePrimary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                VoiceSpeakButton(
                    label = strings.btnTestVoice,
                    large = true,
                    onClick = speakSample,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (ttsStatus != VoiceAvailabilityStatus.CHECKING) {
                item {
                    val isOk = ttsStatus == VoiceAvailabilityStatus.AVAILABLE
                    Surface(
                        color = if (isOk) MediCareGreenContainer else MediCareAmberContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isOk) {
                                String.format(strings.ttsAvailableMsgTemplate, preferredLanguage.nativeLabel)
                            } else {
                                String.format(
                                    strings.ttsUnavailableFallbackTemplate,
                                    preferredLanguage.nativeLabel,
                                    preferredLanguage.nativeLabel
                                )
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOk) MediCareGreenSuccess else MediCareAmber,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
