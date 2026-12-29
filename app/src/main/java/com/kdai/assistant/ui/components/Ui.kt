package com.kdai.assistant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kdai.assistant.ui.theme.ElectricBlue
import com.kdai.assistant.ui.theme.NeonPurple

@Composable
fun Panel(title: String, content: @Composable () -> Unit) {
    Surface(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = ElectricBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun Body(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** A row of exclusive choices. Each option is value to label. */
@Composable
fun ChoiceRow(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (value, label) ->
            val m = Modifier.weight(1f)
            if (value == selected) {
                Button(
                    onClick = { onSelect(value) },
                    modifier = m,
                    contentPadding = PaddingValues(4.dp)) {
                    Text(label, maxLines = 1, fontSize = 13.sp)
                }
            } else {
                OutlinedButton(
                    onClick = { onSelect(value) },
                    modifier = m,
                    contentPadding = PaddingValues(4.dp)) {
                    Text(label, maxLines = 1, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun StatusChip(online: Boolean) {
    val c = if (online) ElectricBlue else NeonPurple
    Surface(shape = CircleShape, color = c.copy(alpha = 0.18f), border = BorderStroke(1.dp, c)) {
        Text(
            if (online) "Online" else "Offline",
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp
        )
    }
}
