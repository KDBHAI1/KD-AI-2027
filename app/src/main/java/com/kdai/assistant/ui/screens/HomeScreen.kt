package com.kdai.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.WakeState
import com.kdai.assistant.ui.components.Body
import com.kdai.assistant.ui.components.OrbState
import com.kdai.assistant.ui.components.Panel
import com.kdai.assistant.ui.components.StatusChip
import com.kdai.assistant.ui.components.VoiceOrb
import com.kdai.assistant.ui.components.Waveform
import com.kdai.assistant.ui.theme.ElectricBlue

@Composable
fun HomeScreen(
    wake: WakeState,
    note: String,
    online: Boolean,
    orb: OrbState,
    running: Boolean,
    phraseCount: Int,
    onToggle: () -> Unit,
    onTalk: () -> Unit,
    go: (String) -> Unit
) {
    val level by AssistantBus.level.collectAsState()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("KD AI", Modifier.weight(1f), fontSize = 24.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
            StatusChip(online)
        }
        Text("Advanced Pro - Always Listening", color = ElectricBlue, fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        VoiceOrb(state = orb)
        Text(wake.label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground)
        if (note.isNotBlank()) {
            Text(note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
        }
        Waveform(level, Modifier.fillMaxWidth().height(48.dp).padding(vertical = 6.dp))
        Spacer(Modifier.height(8.dp))
        Button(onClick = onToggle, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text(if (running) "Stop always listening" else "Start always listening")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onTalk, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Tap to talk now")
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { go("chat") }, Modifier.weight(1f)) { Text("Chat", maxLines = 1) }
            OutlinedButton(onClick = { go("commands") }, Modifier.weight(1f)) { Text("Commands", maxLines = 1) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { go("settings") }, Modifier.weight(1f)) { Text("Settings", maxLines = 1) }
            OutlinedButton(
                onClick = { go("permissions") },
                Modifier.weight(1f)) { Text("Privacy", maxLines = 1) }
        }
        Spacer(Modifier.height(8.dp))
        Panel("How to wake me") {
            Body("Say \"Hey KD\" or \"Hello KD\" ($phraseCount similar wordings are accepted), " +
                "then say your command in Gujarati, Hindi or English.")
        }
        Panel("Good to know") {
            Body("While the notification is showing, the wake word is detected on this phone. " +
                "Nothing is recorded or uploaded. Your command is turned into text by your phone's " +
                "speech service. After a restart, open KD AI once and tap Start.")
        }
    }
}
