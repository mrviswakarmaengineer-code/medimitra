package com.medicare.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BoxCompartment
import com.medicare.app.ui.components.ManagementPinDialog
import com.medicare.app.ui.screens.patient.AddMedicineScreen
import com.medicare.app.ui.screens.patient.FoodTimingScreen
import com.medicare.app.ui.screens.patient.ManageMedicinesScreen
import com.medicare.app.ui.screens.patient.MedicineBoxScreen
import com.medicare.app.ui.screens.patient.MedicineReminderScreen
import com.medicare.app.ui.screens.patient.PatientHistoryScreen
import com.medicare.app.ui.screens.patient.PatientHomeScreen
import com.medicare.app.ui.screens.shared.LanguageSettingsScreen
import com.medicare.app.ui.screens.shared.ManagePatientsScreen
import com.medicare.app.ui.screens.shared.OnboardingScreen
import com.medicare.app.ui.screens.shared.ProfileScreen
import com.medicare.app.ui.screens.shared.SplashScreen
import com.medicare.app.viewmodel.MediCareViewModel
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts
import kotlinx.coroutines.delay

data class NotificationLaunchTarget(
    val scheduleId: String,
    val patientId: String?,
    val slotTime: String? = null
)

object MediCareRoutes {
    const val SPLASH = "shared/splash"
    const val ONBOARDING = "shared/onboarding"

    // Strictly 4 bottom navigation tabs
    const val HOME = "patient/home"
    const val MEDICINE_BOX = "patient/medicine_box"
    const val HISTORY = "patient/history"
    const val PROFILE = "patient/profile"

    // Secondary screens
    const val REMINDER = "patient/reminder"
    const val LANGUAGE_SETTINGS = "patient/language"

    // Local PIN-gated Management screens
    const val MANAGE_PATIENTS = "manage/patients"
    const val MANAGE_MEDICINES = "manage/medicines"
    const val MEDICINE_FORM = "manage/medicine_form"
    const val FOOD_TIMING = "manage/food_timing"
}

data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MediCareAppRoot(
    notificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    viewModel: MediCareViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = stringsFor(uiState.preferredLanguage)

    val mainTabs = remember(strings) {
        listOf(
            BottomNavTab(MediCareRoutes.HOME, strings.navHome, Icons.Rounded.Home),
            BottomNavTab(MediCareRoutes.MEDICINE_BOX, strings.navBox, Icons.Rounded.GridView),
            BottomNavTab(MediCareRoutes.HISTORY, strings.navHistory, Icons.Rounded.History),
            BottomNavTab(MediCareRoutes.PROFILE, strings.navProfile, Icons.Rounded.Person)
        )
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val navVoicePlayer = remember { VoiceReminderPlayer(context) }

    var pendingPinAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun requirePinUnlock(action: () -> Unit) {
        if (uiState.isManagementUnlocked) {
            action()
        } else {
            pendingPinAction = action
        }
    }

    // Periodic 30-second clock ticker to keep Current Medicine Home Card accurate
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            viewModel.refreshClockAndDate()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClockAndDate()
                viewModel.refreshFromOfflineStore()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            navVoicePlayer.shutdown()
        }
    }

    LaunchedEffect(notificationTarget, uiState.isLoaded) {
        if (notificationTarget != null && uiState.isLoaded) {
            viewModel.openFromNotification(
                scheduleId = notificationTarget.scheduleId,
                patientId = notificationTarget.patientId,
                slotTime = notificationTarget.slotTime
            )
            navController.navigate(MediCareRoutes.REMINDER) {
                launchSingleTop = true
            }
            onConsumeNotificationTarget()
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = mainTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    mainTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == tab.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (uiState.voiceRemindersEnabled) {
                                    val topic = when (tab.route) {
                                        MediCareRoutes.HOME -> VoiceGuidanceTopic.HOME
                                        MediCareRoutes.MEDICINE_BOX -> VoiceGuidanceTopic.BOX
                                        MediCareRoutes.HISTORY -> VoiceGuidanceTopic.HISTORY
                                        else -> null
                                    }
                                    if (topic != null) {
                                        val script = VoiceReminderScripts.buildGuidanceMessage(
                                            topic = topic,
                                            patientFirstName = uiState.activePatient?.fullName?.substringBefore(' ') ?: "",
                                            language = uiState.preferredLanguage
                                        )
                                        navVoicePlayer.speak(script, uiState.preferredLanguage)
                                    }
                                }
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                            label = { Text(text = tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MediCareRoutes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MediCareRoutes.SPLASH) {
                SplashScreen(
                    autoAdvance = true,
                    language = uiState.preferredLanguage,
                    onContinue = {
                        val dest = if (!uiState.onboardingComplete || !uiState.hasAnyPatients) {
                            MediCareRoutes.ONBOARDING
                        } else {
                            MediCareRoutes.HOME
                        }
                        navController.navigate(dest) {
                            popUpTo(MediCareRoutes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MediCareRoutes.ONBOARDING) {
                OnboardingScreen(
                    preferredLanguage = uiState.preferredLanguage,
                    onSelectLanguage = viewModel::selectLanguage,
                    onCompleteOnboarding = viewModel::completeOnboarding,
                    onFinished = {
                        navController.navigate(MediCareRoutes.HOME) {
                            popUpTo(MediCareRoutes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MediCareRoutes.HOME) {
                PatientHomeScreen(
                    uiState = uiState,
                    onOpenBoxSection = { box ->
                        viewModel.selectCompartmentFilter(box)
                        navController.navigate(MediCareRoutes.MEDICINE_BOX) { launchSingleTop = true }
                    },
                    onSwitchPatientClick = {
                        navController.navigate(MediCareRoutes.MANAGE_PATIENTS) { launchSingleTop = true }
                    },
                    onOpenReminder = { schedId, slotTime ->
                        viewModel.setActiveReminder(schedId, slotTime)
                        navController.navigate(MediCareRoutes.REMINDER) { launchSingleTop = true }
                    },
                    onTaken = viewModel::confirmDoseTaken,
                    onSnooze = viewModel::snoozeDose,
                    onNeedHelp = viewModel::requestHelpForDose,
                    onAddMedicineClick = {
                        requirePinUnlock {
                            viewModel.startAddMedicine()
                            navController.navigate(MediCareRoutes.MEDICINE_FORM) { launchSingleTop = true }
                        }
                    }
                )
            }

            composable(MediCareRoutes.REMINDER) {
                MedicineReminderScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onTaken = { schedId, slotTime ->
                        viewModel.confirmDoseTaken(schedId, slotTime)
                        navController.popBackStack()
                    },
                    onSnooze = { schedId, slotTime ->
                        viewModel.snoozeDose(schedId, slotTime)
                        navController.popBackStack()
                    },
                    onNeedHelp = viewModel::requestHelpForDose
                )
            }

            composable(MediCareRoutes.MEDICINE_BOX) {
                MedicineBoxScreen(
                    uiState = uiState,
                    onSelectCompartment = viewModel::selectCompartmentFilter,
                    onOpenReminder = { schedId, slotTime ->
                        viewModel.setActiveReminder(schedId, slotTime)
                        navController.navigate(MediCareRoutes.REMINDER) { launchSingleTop = true }
                    },
                    onTaken = viewModel::confirmDoseTaken,
                    onSnooze = viewModel::snoozeDose,
                    onNeedHelp = viewModel::requestHelpForDose,
                    onAddMedicineClick = {
                        requirePinUnlock {
                            viewModel.startAddMedicine(uiState.selectedCompartment)
                            navController.navigate(MediCareRoutes.MEDICINE_FORM) { launchSingleTop = true }
                        }
                    }
                )
            }

            composable(MediCareRoutes.HISTORY) {
                PatientHistoryScreen(uiState = uiState)
            }

            composable(MediCareRoutes.PROFILE) {
                ProfileScreen(
                    uiState = uiState,
                    onSavePatient = viewModel::savePatientProfile,
                    onOpenManagePatients = {
                        navController.navigate(MediCareRoutes.MANAGE_PATIENTS) { launchSingleTop = true }
                    },
                    onOpenManageMedicines = {
                        requirePinUnlock {
                            navController.navigate(MediCareRoutes.MANAGE_MEDICINES) { launchSingleTop = true }
                        }
                    },
                    onOpenLanguageSettings = {
                        navController.navigate(MediCareRoutes.LANGUAGE_SETTINGS) { launchSingleTop = true }
                    },
                    onRequirePinUnlock = ::requirePinUnlock,
                    onLockManagement = viewModel::lockManagement,
                    onChangePin = viewModel::changeManagementPin,
                    onRegenerateRecoveryCode = viewModel::regenerateRecoveryCode,
                    onToggleLargeText = viewModel::toggleLargeTextMode,
                    onToggleVoiceReminders = viewModel::toggleVoiceReminders,
                    onToggleBackgroundReminders = viewModel::toggleBackgroundReminders,
                    onToggleHideMedicineNames = viewModel::toggleHideMedicineNames,
                    onTestBackgroundReminder = viewModel::scheduleTestBackgroundReminder,
                    onPreviewSplash = {
                        navController.navigate(MediCareRoutes.SPLASH) { launchSingleTop = true }
                    }
                )
            }

            composable(MediCareRoutes.LANGUAGE_SETTINGS) {
                LanguageSettingsScreen(
                    patientFirstName = uiState.activePatient?.fullName?.substringBefore(' ') ?: "",
                    preferredLanguage = uiState.preferredLanguage,
                    onSelectLanguage = viewModel::selectLanguage,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MediCareRoutes.MANAGE_PATIENTS) {
                ManagePatientsScreen(
                    uiState = uiState,
                    onSelectPatient = viewModel::switchPatient,
                    onSavePatient = viewModel::savePatientProfile,
                    onDeletePatient = viewModel::deletePatient,
                    onRequirePinUnlock = ::requirePinUnlock,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MediCareRoutes.MANAGE_MEDICINES) {
                ManageMedicinesScreen(
                    uiState = uiState,
                    onAddMedicine = {
                        requirePinUnlock {
                            viewModel.startAddMedicine()
                            navController.navigate(MediCareRoutes.MEDICINE_FORM) { launchSingleTop = true }
                        }
                    },
                    onEditMedicine = { schedId ->
                        requirePinUnlock {
                            viewModel.startEditMedicine(schedId)
                            navController.navigate(MediCareRoutes.MEDICINE_FORM) { launchSingleTop = true }
                        }
                    },
                    onConfirmDeleteMedicine = { schedId ->
                        requirePinUnlock {
                            viewModel.deleteMedicineSchedule(schedId)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MediCareRoutes.MEDICINE_FORM) {
                val editing = uiState.editingSchedule
                AddMedicineScreen(
                    activePatientName = uiState.activePatient?.fullName ?: "",
                    selectedFoodInstruction = uiState.selectedFoodInstructionDraft,
                    customFoodInstruction = uiState.pendingCustomFoodInstruction,
                    defaultCompartment = uiState.selectedCompartment ?: BoxCompartment.A,
                    language = uiState.preferredLanguage,
                    editingSchedule = editing,
                    validationError = uiState.formValidationError,
                    onClearValidationError = viewModel::clearFormValidationError,
                    onBack = { navController.popBackStack() },
                    onOpenFoodTimingPicker = {
                        navController.navigate(MediCareRoutes.FOOD_TIMING) { launchSingleTop = true }
                    },
                    onCustomFoodChange = { text ->
                        viewModel.setPendingFoodInstruction(uiState.selectedFoodInstructionDraft, text)
                    },
                    onSaveMedicine = { draft ->
                        if (viewModel.saveMedicineSchedule(draft)) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(MediCareRoutes.FOOD_TIMING) {
                FoodTimingScreen(
                    selectedFoodInstruction = uiState.selectedFoodInstructionDraft,
                    customFoodInstruction = uiState.pendingCustomFoodInstruction,
                    language = uiState.preferredLanguage,
                    onSelectFoodInstruction = { inst, customText ->
                        viewModel.setPendingFoodInstruction(inst, customText)
                    },
                    onConfirm = { navController.popBackStack() }
                )
            }
        }
    }

    val pendingAction = pendingPinAction
    if (pendingAction != null) {
        ManagementPinDialog(
            strings = strings,
            securityQuestionIndex = uiState.securityQuestionIndex,
            onVerifyPin = viewModel::unlockManagementWithPin,
            onResetViaSecurityAnswer = viewModel::resetPinWithSecurityAnswer,
            onResetViaRecoveryCode = viewModel::resetPinWithRecoveryCode,
            onDismiss = { pendingPinAction = null },
            onUnlocked = {
                pendingPinAction = null
                pendingAction()
            }
        )
    }
}
