package com.kdai.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.ui.KdAiApp
import com.kdai.assistant.ui.theme.KdAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KdAiTheme { KdAiApp() } }
    }

    override fun onStart() {
        super.onStart()
        AssistantBus.visibleActivities++
    }

    override fun onStop() {
        super.onStop()
        AssistantBus.visibleActivities--
    }
}
