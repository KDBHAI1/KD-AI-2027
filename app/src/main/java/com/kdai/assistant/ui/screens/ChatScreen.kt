package com.kdai.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kdai.assistant.ui.theme.ElectricBlue
import com.kdai.assistant.ui.theme.NeonPurple

class Msg(val user: Boolean, val text: String)

@Composable
fun ChatScreen(
    messages: List<Msg>,
    hasPending: Boolean,
    status: String,
    onSend: (String) -> Unit,
    onMic: () -> Unit,
    onStopSpeaking: () -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().imePadding().padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(status, Modifier.weight(1f), color = ElectricBlue)
            TextButton(onClick = onStopSpeaking) { Text("Stop voice") }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (m.user) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = (if (m.user) ElectricBlue else NeonPurple).copy(alpha = 0.22f)
                    ) {
                        Text(
                            m.text,
                            Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
        if (hasPending) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onSend("yes") }, Modifier.weight(1f)) { Text("Yes, do it") }
                OutlinedButton(onClick = { onSend("no") }, Modifier.weight(1f)) { Text("No, cancel") }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f), singleLine = true,
                placeholder = { Text("Type a command") }
            )
            Spacer(Modifier.width(6.dp))
            OutlinedButton(onClick = onMic) { Text("Mic") }
            Spacer(Modifier.width(6.dp))
            Button(onClick = {
                val t = input
                input = ""
                onSend(t)
            }) { Text("Send") }
        }
    }
}
