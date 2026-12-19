package com.medicare.app.ui.screens.shared

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medicare.app.R
import com.medicare.app.data.MediCareProgressEngine
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BloodGroup
import com.medicare.app.model.Gender
import com.medicare.app.model.VoiceLanguage
import com.medicare.app.ui.components.DiceAcknowledgementCard
import com.medicare.app.ui.components.PatientProfileAvatar
import com.medicare.app.ui.components.RecoveryCodeDialog
import com.medicare.app.ui.components.saveBitmapToInternalStorage
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareCrimson
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import com.medicare.app.viewmodel.PatientProfileDraft

@Composable
fun OnboardingScreen(
    preferredLanguage: VoiceLanguage,
    onSelectLanguage: (VoiceLanguage) -> Unit,
    onCompleteOnboarding: (
        language: VoiceLanguage,
        pin: String,
        securityQuestionIndex: Int,
        securityAnswer: String,
        firstPatient: PatientProfileDraft
    ) -> String?,
    onFinished: () -> Unit
) {
    val strings = stringsFor(preferredLanguage)
    val context = LocalContext.current

    var step by remember { mutableIntStateOf(0) } // 0=Welcome, 1=Language, 2=PIN, 3=First Patient
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var questionIndex by remember { mutableIntStateOf(0) }
    var answerInput by remember { mutableStateOf("") }

    var patientName by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(Gender.OTHER) }
    var bloodGroup by remember { mutableStateOf(BloodGroup.UNSPECIFIED) }
    var emergencyName by remember { mutableStateOf("") }
    var emergencyPhone by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    var errorMsg by remember { mutableStateOf<String?>(null) }
    var generatedRecoveryCode by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            saveBitmapToInternalStorage(context, bitmap, "patient_photo")?.let { uri ->
                photoUri = uri
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F9FF)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (0..3).forEach { idx ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = if (idx <= step) MediCareBluePrimary else Color(0xFFDBEAFE)
                    ) {}
                }
            }
        }

        when (step) {
            0 -> {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Image(
                            painter = painterResource(id = R.drawable.medimitra_logo),
                            contentDescription = strings.appName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .padding(10.dp)
                        )
                        Text(
                            text = strings.onboardingWelcomeTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MediCareBluePrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.onboardingWelcomeSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MediCareTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { step = 1; errorMsg = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(strings.onboardingBtnGetStarted, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    DiceAcknowledgementCard(diceLogoContentDesc = strings.diceLogoContentDesc)
                }
            }

            1 -> {
                item {
                    Text(
                        text = strings.onboardingStepLanguageTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(VoiceLanguage.entries) { lang ->
                    val selected = preferredLanguage == lang
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MediCareBlueLight else Color.White
                        ),
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MediCareBluePrimary else MediCareOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MediCareBluePrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediCareTextSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = lang.nativeLabel,
                                    tint = MediCareBluePrimary
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = 0 },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.onboardingBtnBack)
                        }
                        Button(
                            onClick = { step = 2; errorMsg = null },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.btnContinue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            2 -> {
                item {
                    Text(
                        text = strings.onboardingStepPinTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.onboardingStepPinSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MediCareTextSecondary
                    )
                }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = {
                                    pinInput = it.filter { ch -> ch.isDigit() }.take(8)
                                    errorMsg = null
                                },
                                label = { Text(strings.newPinLabel) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = confirmPinInput,
                                onValueChange = {
                                    confirmPinInput = it.filter { ch -> ch.isDigit() }.take(8)
                                    errorMsg = null
                                },
                                label = { Text(strings.confirmPinLabel) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Text(
                                text = strings.securityQuestionLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            strings.securityQuestions.forEachIndexed { idx, question ->
                                FilterChip(
                                    selected = questionIndex == idx,
                                    onClick = { questionIndex = idx },
                                    label = { Text(question) }
                                )
                            }
                            OutlinedTextField(
                                value = answerInput,
                                onValueChange = { answerInput = it; errorMsg = null },
                                label = { Text(strings.securityAnswerLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            if (errorMsg != null) {
                                Text(
                                    text = errorMsg!!,
                                    color = MediCareCrimson,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = 1; errorMsg = null },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.onboardingBtnBack)
                        }
                        Button(
                            onClick = {
                                when {
                                    pinInput.length < 4 -> errorMsg = strings.pinTooShortError
                                    pinInput != confirmPinInput -> errorMsg = strings.pinMismatchError
                                    answerInput.trim().length < 2 -> errorMsg = strings.pinResetFailedError
                                    else -> {
                                        errorMsg = null
                                        step = 3
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.btnContinue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            3 -> {
                val previewAge = MediCareProgressEngine.calculateAgeFromDob(dobInput)
                val dobIsValid = MediCareProgressEngine.isValidDob(dobInput)
                item {
                    Text(
                        text = strings.onboardingStepPatientTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.onboardingStepPatientSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MediCareTextSecondary
                    )
                }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MediCareOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PatientProfileAvatar(
                                    photoUri = photoUri,
                                    patientName = patientName.ifBlank { strings.appName },
                                    modifier = Modifier.size(68.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.patientPhotoSectionTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { cameraLauncher.launch(null) },
                                            modifier = Modifier.weight(1f).height(42.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(strings.btnTakePhoto, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { galleryLauncher.launch("image/*") },
                                            modifier = Modifier.weight(1f).height(42.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(strings.btnUploadPhoto, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = patientName,
                                onValueChange = { patientName = it; errorMsg = null },
                                label = { Text(strings.patientFullNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = dobInput,
                                onValueChange = { dobInput = it; errorMsg = null },
                                label = { Text(strings.patientDobLabel) },
                                placeholder = { Text(strings.patientDobPlaceholder) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (dobIsValid) {
                                Surface(
                                    color = MediCareBlueLight,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = String.format(strings.calculatedAgeTemplate, previewAge),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MediCareBluePrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Text(
                                text = strings.genderLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(Gender.entries) { g ->
                                    FilterChip(
                                        selected = gender == g,
                                        onClick = { gender = g },
                                        label = { Text(strings.genderLabel(g)) }
                                    )
                                }
                            }

                            Text(
                                text = strings.bloodGroupOptionalLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(BloodGroup.entries) { bg ->
                                    FilterChip(
                                        selected = bloodGroup == bg,
                                        onClick = { bloodGroup = bg },
                                        label = { Text(strings.bloodGroupLabel(bg)) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = emergencyName,
                                onValueChange = { emergencyName = it },
                                label = { Text(strings.emergencyContactNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = emergencyPhone,
                                onValueChange = { emergencyPhone = it },
                                label = { Text(strings.emergencyContactPhoneLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (errorMsg != null) {
                                Text(
                                    text = errorMsg!!,
                                    color = MediCareCrimson,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = 2; errorMsg = null },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.onboardingBtnBack)
                        }
                        Button(
                            onClick = {
                                when {
                                    patientName.isBlank() -> errorMsg = strings.errMissingPatientName
                                    !MediCareProgressEngine.isValidDob(dobInput) -> errorMsg = strings.errInvalidDob
                                    else -> {
                                        val recCode = onCompleteOnboarding(
                                            preferredLanguage,
                                            pinInput,
                                            questionIndex,
                                            answerInput,
                                            PatientProfileDraft(
                                                fullName = patientName.trim(),
                                                dateOfBirth = dobInput.trim(),
                                                gender = gender,
                                                bloodGroup = bloodGroup,
                                                emergencyContactName = emergencyName.trim(),
                                                emergencyContactPhone = emergencyPhone.trim(),
                                                preferredLanguage = preferredLanguage,
                                                photoUri = photoUri
                                            )
                                        )
                                        if (recCode != null) {
                                            generatedRecoveryCode = recCode
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.4f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.onboardingBtnFinish, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    val code = generatedRecoveryCode
    if (code != null) {
        RecoveryCodeDialog(
            strings = strings,
            recoveryCode = code,
            onDismiss = {
                generatedRecoveryCode = null
                onFinished()
            }
        )
    }
}
