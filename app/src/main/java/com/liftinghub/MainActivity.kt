package com.liftinghub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.navigation.LiftingShell
import com.liftinghub.ui.theme.LiftingHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LiftingHubTheme {
                AppHapticsProvider {
                    LiftingShell()
                }
            }
        }
    }
}
