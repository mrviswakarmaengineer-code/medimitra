package com.medicare.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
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
import androidx.compose.runtime.remember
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
import com.medicare.app.ui.screens.patient.AddMedicineScreen
import com.medicare.app.ui.screens.patient.FoodTimingScreen
import com.medicare.app.ui.screens.patient.MedicineBoxScreen
import com.medicare.app.ui.screens.patient.MedicineReminderScreen
import com.medicare.app.ui.screens.patient.PatientHistoryScreen
import com.medicare.app.ui.screens.patient.PatientHomeScreen
import com.medicare.app.ui.screens.patient.TodayScheduleScreen
import com.medicare.app.ui.screens.shared.ProfileScreen
import com.medicare.app.ui.screens.shared.SplashScreen
import com.medicare.app.viewmodel.MediCareViewModel
import com.medicare.app.voice.VoiceGuidanceTopic
import com.medicare.app.voice.VoiceReminderPlayer
import com.medicare.app.voice.VoiceReminderScripts

object MediCareRoutes {
    const val SPLASH = "shared/splash"
    const val HOME = "patient/home"
    const val SCHEDULE = "patient/schedule"
    const val REMINDER = "patient/reminder"
    const val ADD_MEDICINE = "patient/add_medicine"
    const val FOOD_TIMING = "patient/food_timing"
    const val MEDICINE_BOX = "patient/medicine_box"
    const val HISTORY = "patient/history"
    const val PROFILE = "patient/profile"
}

data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val mainTabs = listOf(
    BottomNavTab(MediCareRoutes.HOME, "Home", Icons.Rounded.Home),
    BottomNavTab(MediCareRoutes.SCHEDULE, "Schedule", Icons.Rounded.CalendarToday),
    BottomNavTab(MediCareRoutes.MEDICINE_BOX, "Box A–D", Icons.Rounded.GridView),
    BottomNavTab(MediCareRoutes.HISTORY, "History", Icons.Rounded.History),
    BottomNavTab(MediCareRoutes.PROFILE, "Profile", Icons.Rounded.Person)
)

@Composable
fun MediCareAppRoot(
    notificationTarget: Pair<String, String?>? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    viewModel: MediCareViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val navVoicePlayer = remember { VoiceReminderPlayer(context) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshFromOfflineStore()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            navVoicePlayer.shutdown()
        }
    }

    LaunchedEffect(notificationTarget) {
        if (notificationTarget != null) {
            val (scheduleId, patientId) = notificationTarget
            viewModel.openFromNotification(scheduleId, patientId)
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
                                        MediCareRoutes.SCHEDULE -> VoiceGuidanceTopic.SCHEDULE
                                        MediCareRoutes.MEDICINE_BOX -> VoiceGuidanceTopic.BOX
                                        MediCareRoutes.HISTORY -> VoiceGuidanceTopic.HISTORY
                                        else -> null
                                    }
                                    if (topic != null) {
                                        val script = VoiceReminderScripts.buildGuidanceMessage(
                                            topic = topic,
                                            patientFirstName = uiState.activePatient.fullName.substringBefore(' '),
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
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(text = tab.label, maxLines = 1)
                            }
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
                    onContinue = {
                        navController.navigate(MediCareRoutes.HOME) {
                            popUpTo(MediCareRoutes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 1. Patient Home Dashboard
            composable(MediCareRoutes.HOME) {
                PatientHomeScreen(
                    uiState = uiState,
                    onSelectPatient = viewModel::selectPatient,
                    onOpenAddFamilyPatient = { navController.navigate(MediCareRoutes.PROFILE) },
                    onOpenSchedule = { navController.navigate(MediCareRoutes.SCHEDULE) },
                    onOpenReminder = { schedId ->
                        viewModel.setActiveReminder(schedId)
                        navController.navigate(MediCareRoutes.REMINDER)
                    },
                    onOpenAddMedicine = { navController.navigate(MediCareRoutes.ADD_MEDICINE) },
                    onOpenBoxSection = { box ->
                        viewModel.selectCompartmentFilter(box)
                        navController.navigate(MediCareRoutes.MEDICINE_BOX)
                    },
                    onOpenHistory = { navController.navigate(MediCareRoutes.HISTORY) }
                )
            }

            // 2. Today's Medicine Schedule
            composable(MediCareRoutes.SCHEDULE) {
                TodayScheduleScreen(
                    uiState = uiState,
                    onOpenReminder = { schedId ->
                        viewModel.setActiveReminder(schedId)
                        navController.navigate(MediCareRoutes.REMINDER)
                    },
                    onAddMedicine = { navController.navigate(MediCareRoutes.ADD_MEDICINE) }
                )
            }

            // 3. Medicine Reminder (TAKEN, SNOOZE, NEED HELP)
            composable(MediCareRoutes.REMINDER) {
                MedicineReminderScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onTaken = { schedId ->
                        viewModel.confirmDoseTaken(schedId)
                        navController.popBackStack()
                    },
                    onSnooze = { schedId ->
                        viewModel.snoozeDose(schedId)
                        navController.popBackStack()
                    },
                    onNeedHelp = { schedId, reason ->
                        viewModel.requestHelpForDose(schedId, reason)
                    }
                )
            }

            // 4. Add Medicine Form
            composable(MediCareRoutes.ADD_MEDICINE) {
                AddMedicineScreen(
                    activePatientName = uiState.activePatient.fullName,
                    selectedFoodInstruction = uiState.pendingFoodSelection,
                    onBack = { navController.popBackStack() },
                    onOpenFoodTimingPicker = { navController.navigate(MediCareRoutes.FOOD_TIMING) },
                    onSaveMedicine = { name, dosage, box, time, food, rxCode, doctor, medImageUri, visualStyle ->
                        viewModel.addMedicineSchedule(
                            medicineName = name,
                            dosage = dosage,
                            compartment = box,
                            timeLabel = time,
                            foodInstruction = food,
                            prescriptionCode = rxCode,
                            prescribingDoctor = doctor,
                            medicineImageUri = medImageUri,
                            visualStyle = visualStyle
                        )
                        navController.navigate(MediCareRoutes.SCHEDULE) {
                            popUpTo(MediCareRoutes.HOME)
                        }
                    }
                )
            }

            // 5. Food Timing Selection
            composable(MediCareRoutes.FOOD_TIMING) {
                FoodTimingScreen(
                    selectedFoodInstruction = uiState.pendingFoodSelection,
                    onSelectFoodInstruction = viewModel::setPendingFoodInstruction,
                    onConfirm = { navController.popBackStack() }
                )
            }

            // 6. My Medicine Box (Yellow Morning A, Pink Afternoon B, Blue Evening C, Purple Night D)
            composable(MediCareRoutes.MEDICINE_BOX) {
                MedicineBoxScreen(
                    uiState = uiState,
                    onSelectCompartment = viewModel::selectCompartmentFilter,
                    onOpenReminder = { schedId ->
                        viewModel.setActiveReminder(schedId)
                        navController.navigate(MediCareRoutes.REMINDER)
                    }
                )
            }

            // 7. Medicine History
            composable(MediCareRoutes.HISTORY) {
                PatientHistoryScreen(uiState = uiState)
            }

            // 8. Patient Profile and Settings
            composable(MediCareRoutes.PROFILE) {
                ProfileScreen(
                    uiState = uiState,
                    onSelectPatient = viewModel::selectPatient,
                    onAddFamilyPatient = viewModel::addFamilyPatient,
                    onRemoveFamilyPatient = viewModel::removeFamilyPatient,
                    onUpdatePatientDetails = viewModel::updatePatientDetails,
                    onAddPrescriptionCapture = viewModel::addCapturedPrescription,
                    onRemovePrescriptionCapture = viewModel::removeCapturedPrescription,
                    onSelectLanguage = viewModel::selectLanguage,
                    onToggleLargeText = viewModel::toggleLargeTextMode,
                    onToggleVoiceReminders = viewModel::toggleVoiceReminders,
                    onToggleCaregiverAlerts = viewModel::toggleCaregiverAlerts,
                    onToggleBackgroundReminders = viewModel::toggleBackgroundReminders,
                    onTestBackgroundReminder = viewModel::scheduleTestBackgroundReminder,
                    onSwitchRole = viewModel::switchRole,
                    onPreviewSplash = {
                        navController.navigate(MediCareRoutes.SPLASH) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
