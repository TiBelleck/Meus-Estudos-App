package io.github.tibelleck.meusestudos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.tibelleck.meusestudos.notify.Reminders
import io.github.tibelleck.meusestudos.ui.MeusEstudosApp
import io.github.tibelleck.meusestudos.ui.theme.MeusEstudosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Reminders.createChannel(this)
        setContent {
            MeusEstudosTheme {
                MeusEstudosApp()
            }
        }
    }
}
