package com.kdai.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kdai.assistant.commands.COMMANDS
import com.kdai.assistant.ui.components.Body
import com.kdai.assistant.ui.components.Panel
import com.kdai.assistant.ui.theme.ElectricBlue

class PermRow(val label: String, val granted: Boolean, val action: () -> Unit)

@Composable
fun PermissionsScreen(
    rows: List<PermRow>,
    onStopListening: () -> Unit,
    onClearNotes: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Privacy and permissions", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)
        Panel("Permissions") {
            rows.forEach { r ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (if (r.granted) "[on] " else "[off] ") + r.label, Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp
                    )
                    if (r.granted) OutlinedButton(onClick = r.action) { Text("Change") }
                    else Button(onClick = r.action) { Text("Allow") }
                }
            }
        }
        Panel("Your control") {
            Button(
                onClick = onStopListening,
                modifier = Modifier.fillMaxWidth()) { Text("Stop listening now") }
            OutlinedButton(
                onClick = onClearNotes,
                modifier = Modifier.fillMaxWidth()) { Text("Delete all my notes") }
        }
        Panel("What stays private") {
            Body("Wake-word listening runs on this phone and audio is never saved or uploaded " +
                "by KD AI. " +
                "After the wake word, your phone's speech service turns your command into text " +
                "(Google may process it online unless an offline language pack is installed). " +
                "Only the text of a question is sent to your AI backend, and only if you set one up. " +
                "Calls, messages and emails always ask you first.")
        }
        Panel("Android limits") {
            Body("Opening other apps from the background needs Display over other apps; otherwise " +
                "you get a notification to tap. Android does not allow microphone services to start " +
                "automatically after a restart, so open KD AI once after rebooting. Battery saver " +
                "can stop background listening: allow KD AI in battery settings.")
        }
        Panel("About") {
            Body("KD AI Advanced Pro 2.0 - package com.kdai.assistant")
        }
    }
}

@Composable
fun CommandsScreen(onTry: (String) -> Unit, onBack: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val f = q.trim().lowercase()
    val list = COMMANDS.filter {
        f.isEmpty() || it.name.lowercase().contains(f) || it.cat.title.lowercase().contains(f) ||
            it.triggers.any { t -> t.contains(f) }
    }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("${COMMANDS.size} voice commands", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)
        OutlinedTextField(
            value = q, onValueChange = { q = it }, singleLine = true,
            label = { Text("Search commands") }, modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(list) { c ->
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${c.id}. ${c.name}", color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold)
                        Text(c.cat.title + (if (c.confirm) " - asks first" else ""),
                            color = ElectricBlue, fontSize = 12.sp)
                        Text(c.triggers.take(3).joinToString("  |  "),
                            color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { onTry(c.triggers.first()) }) { Text("Try") }
                }
            }
        }
    }
}
