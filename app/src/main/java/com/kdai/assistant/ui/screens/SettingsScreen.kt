package com.kdai.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kdai.assistant.core.Settings
import com.kdai.assistant.ui.components.Body
import com.kdai.assistant.ui.components.ChoiceRow
import com.kdai.assistant.ui.components.Panel
import com.kdai.assistant.ui.components.ToggleRow

@Composable
fun SettingsScreen(
    settings: Settings,
    voices: List<String>,
    onWakeToggle: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onBack: () -> Unit
) {
    var url by remember { mutableStateOf(settings.backendUrl) }
    var token by remember { mutableStateOf(settings.backendToken) }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)

        Panel("Wake word") {
            ToggleRow("Always listening", settings.wakeEnabled, onWakeToggle)
            ToggleRow("Hey KD (and similar)", settings.phraseHey) { settings.setHey(it) }
            ToggleRow("Hello KD (and similar)", settings.phraseHello) { settings.setHello(it) }
            Body("Sensitivity")
            ChoiceRow(
                listOf("0" to "Strict", "1" to "Normal", "2" to "Easy"),
                settings.sensitivity.toString()) {
                settings.setSensitivity(it.toInt())
            }
            Spacer(Modifier.height(4.dp))
            Body("Strict = fewer false wake-ups. Easy = hears you more often but may wake by mistake.")
        }

        Panel("Language") {
            ChoiceRow(
                listOf("auto" to "Auto", "gu" to "Gujarati", "hi" to "Hindi", "en" to "English"),
                settings.language
            ) { settings.setLanguage(it) }
            Spacer(Modifier.height(4.dp))
            Body("Auto tries English, Hindi and Gujarati one after another.")
        }

        Panel("Voice") {
            Body("Speed: " + String.format("%.1f", settings.speechRate))
            Slider(
                value = settings.speechRate,
                onValueChange = { settings.setSpeechRate(it) },
                valueRange = 0.5f..2.0f)
            Body("Pitch: " + String.format("%.1f", settings.pitch))
            Slider(
                value = settings.pitch,
                onValueChange = { settings.setPitch(it) },
                valueRange = 0.5f..2.0f)
            if (voices.isNotEmpty()) {
                Body("Voice (pick one that sounds female):")
                voices.take(8).forEach { v ->
                    OutlinedButton(
                        onClick = { settings.setVoiceName(if (settings.voiceName == v) "" else v) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text((if (settings.voiceName == v) "Selected: " else "") + v, maxLines = 1) }
                }
            } else {
                Body("No voice list yet. Install or update Google Text-to-speech and reopen " +
                    "this screen.")
            }
            OutlinedButton(
                onClick = onTestVoice,
                modifier = Modifier.fillMaxWidth()) { Text("Test voice") }
        }

        Panel("Online / offline") {
            ChoiceRow(
                listOf("auto" to "Auto", "online" to "Online", "offline" to "Offline"),
                settings.mode) {
                settings.setMode(it)
            }
            Spacer(Modifier.height(4.dp))
            Body("Offline mode never uses the internet for AI answers.")
        }

        Panel("Safety") {
            ToggleRow(
                "Ask before calls, messages, emails",
                settings.confirmSensitive) { settings.setConfirm(it) }
        }

        Panel("AI backend (optional)") {
            Body("Your own server (see the backend folder). The AI key stays on the server, " +
                    "never in this app.")
            OutlinedTextField(
                value = url, onValueChange = { url = it; settings.setBackendUrl(it) },
                label = { Text("Backend URL, e.g. https://kdai.onrender.com") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = token, onValueChange = { token = it; settings.setBackendToken(it) },
                label = { Text("App token") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
