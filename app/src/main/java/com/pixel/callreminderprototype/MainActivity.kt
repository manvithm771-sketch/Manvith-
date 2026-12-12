package com.pixel.callreminderprototype

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pixel.callreminderprototype.core.designsystem.RemindoTheme
import com.pixel.callreminderprototype.feature.navigation.RemindoAppRoot
import com.pixel.callreminderprototype.system.notification.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var startTabState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        startTabState = intent?.getStringExtra(NotificationHelper.EXTRA_START_TAB)

        setContent {
            RemindoTheme {
                RemindoAppRoot(
                    requestedTab = startTabState,
                    onConsumeRequestedTab = { startTabState = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NotificationHelper.EXTRA_START_TAB)?.let { tab ->
            startTabState = tab
        }
    }
}
