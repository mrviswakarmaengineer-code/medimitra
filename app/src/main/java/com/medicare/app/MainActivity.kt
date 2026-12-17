package com.medicare.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.medicare.app.navigation.MediCareAppRoot
import com.medicare.app.notifications.MediCareAlarmScheduler
import com.medicare.app.ui.theme.MediCareTheme

class MainActivity : ComponentActivity() {

    private var notificationLaunchTarget by mutableStateOf<Pair<String, String?>?>(null)

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        MediCareAlarmScheduler.syncFromStore(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MediCareAlarmScheduler.ensureNotificationChannel(this)
        ensureNotificationPermission()
        handleIntentExtras(intent)

        setContent {
            MediCareTheme {
                MediCareAppRoot(
                    notificationTarget = notificationLaunchTarget,
                    onConsumeNotificationTarget = { notificationLaunchTarget = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentExtras(intent)
    }

    private fun handleIntentExtras(intent: Intent?) {
        val schedId = intent?.getStringExtra(MediCareAlarmScheduler.EXTRA_SCHEDULE_ID)
        val patId = intent?.getStringExtra(MediCareAlarmScheduler.EXTRA_PATIENT_ID)
        if (!schedId.isNullOrBlank()) {
            notificationLaunchTarget = schedId to patId
        }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
