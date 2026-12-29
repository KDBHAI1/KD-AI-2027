package com.kdai.assistant.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kdai.assistant.ai.BackendAiProvider
import com.kdai.assistant.commands.CommandEngine
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.NetworkMonitor
import com.kdai.assistant.core.Notes
import com.kdai.assistant.core.Settings
import com.kdai.assistant.core.WakeState
import com.kdai.assistant.service.DefaultControl
import com.kdai.assistant.service.WakeWordService
import com.kdai.assistant.ui.components.OrbState
import com.kdai.assistant.ui.screens.ChatScreen
import com.kdai.assistant.ui.screens.CommandsScreen
import com.kdai.assistant.ui.screens.HomeScreen
import com.kdai.assistant.ui.screens.Msg
import com.kdai.assistant.ui.screens.PermRow
import com.kdai.assistant.ui.screens.PermissionsScreen
import com.kdai.assistant.ui.screens.SettingsScreen
import com.kdai.assistant.voice.Lang
import com.kdai.assistant.voice.Speaker
import com.kdai.assistant.wake.CommandListener
import com.kdai.assistant.wake.WakePhrases
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun KdAiApp() {
    val ctx = LocalContext.current
    val app = ctx.applicationContext
    val settings = remember { Settings.get(app) }
    val speaker = remember { Speaker(app, settings) }
    val listener = remember { CommandListener(app, settings) }
    val engine = remember {
        CommandEngine(app, settings, DefaultControl(app, settings), BackendAiProvider(settings))
    }
    val monitor = remember { NetworkMonitor(app) }
    val online by monitor.isOnline.collectAsState(false)
    val wake by AssistantBus.state.collectAsState()
    val note by AssistantBus.note.collectAsState()
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf("home") }
    var localOrb by remember { mutableStateOf(OrbState.Idle) }
    var chatStatus by remember { mutableStateOf("") }
    var tick by remember { mutableIntStateOf(0) }
    var pendingStart by remember { mutableStateOf(false) }
    var hasPending by remember { mutableStateOf(false) }
    val messages = remember {
        mutableStateListOf(Msg(false, "Hi, I am KD AI. Type or tap Mic. Say help to hear what I can do."))
    }

    fun has(p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    // refresh permission status when coming back from Android settings
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    fun startAssistant() {
        settings.setWake(true)
        WakeWordService.start(app)
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        tick++
        if (pendingStart && has(Manifest.permission.RECORD_AUDIO)) startAssistant()
        pendingStart = false
    }

    fun requestAndStart() {
        val need = mutableListOf<String>()
        if (!has(Manifest.permission.RECORD_AUDIO)) need.add(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33 && !has(Manifest.permission.POST_NOTIFICATIONS)) {
            need.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (need.isEmpty()) startAssistant()
        else { pendingStart = true; permLauncher.launch(need.toTypedArray()) }
    }

    val running = wake != WakeState.IDLE
    val orb = if (localOrb != OrbState.Idle) localOrb else when (wake) {
        WakeState.COMMAND_LISTENING, WakeState.WAKE_WORD_DETECTED -> OrbState.Listening
        WakeState.PROCESSING_COMMAND,
        WakeState.EXECUTING_COMMAND,
        WakeState.INITIALIZING -> OrbState.Thinking
        WakeState.SPEAKING_RESPONSE -> OrbState.Speaking
        else -> OrbState.Idle
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        messages.add(Msg(true, t))
        localOrb = OrbState.Thinking
        scope.launch {
            val r = engine.handle(t)
            val lang = Lang.detect(t)
            val out = r.text(lang)
            messages.add(Msg(false, out))
            AssistantBus.lastAnswer = out
            hasPending = r.confirm
            localOrb = OrbState.Speaking
            speaker.speak(out, lang) { localOrb = OrbState.Idle }
        }
    }

    fun talk() {
        if (!has(Manifest.permission.RECORD_AUDIO)) {
            permLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
            return
        }
        val svc = WakeWordService.instance
        if (svc != null && AssistantBus.state.value == WakeState.LISTENING_FOR_WAKE_WORD) {
            svc.triggerManual()
            return
        }
        if (svc != null && AssistantBus.state.value != WakeState.PAUSED) {
            chatStatus = "The background assistant is busy. Try again in a moment."
            return
        }
        speaker.stop()
        localOrb = OrbState.Listening
        chatStatus = "Listening..."
        listener.listen(
            { text -> localOrb = OrbState.Idle; chatStatus = ""; screen = "chat"; send(text) },
            { why -> localOrb = OrbState.Idle; chatStatus = why }
        )
    }

    LaunchedEffect(chatStatus) {
        if (chatStatus.isNotEmpty() && chatStatus != "Listening...") {
            delay(4000)
            chatStatus = ""
        }
    }

    BackHandler(enabled = screen != "home") { screen = "home" }

    when (screen) {
        "chat" -> ChatScreen(
            messages = messages, hasPending = hasPending, status = chatStatus,
            onSend = { send(it) }, onMic = { talk() },
            onStopSpeaking = { speaker.stop(); localOrb = OrbState.Idle },
            onBack = { screen = "home" }
        )
        "commands" -> CommandsScreen(
            onTry = { screen = "chat"; send(it) },
            onBack = { screen = "home" }
        )
        "settings" -> SettingsScreen(
            settings = settings,
            voices = remember(settings.language, tick) {
                speaker.voiceNames(if (settings.language == "auto") "en" else settings.language)
            },
            onWakeToggle = { on ->
                if (on) requestAndStart()
                else { WakeWordService.stop(app); settings.setWake(false) }
            },
            onTestVoice = { speaker.speak("Hello, I am KD AI. How do I sound?", "en") },
            onBack = { screen = "home" }
        )
        "permissions" -> {
            val rows = mutableListOf<PermRow>()
            fun runtime(label: String, perm: String) {
                rows.add(PermRow(label, has(perm)) { permLauncher.launch(arrayOf(perm)) })
            }
            fun appSettings() {
                ctx.startActivity(
                    Intent(
                        AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + ctx.packageName))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            tick.let { }
            runtime("Microphone (needed)", Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) runtime(
                "Notifications (shows the listening notice)",
                Manifest.permission.POST_NOTIFICATIONS)
            runtime("Contacts (call people by name)", Manifest.permission.READ_CONTACTS)
            runtime("Phone calls (place a call after you say yes)", Manifest.permission.CALL_PHONE)
            rows.add(PermRow("Display over other apps (open apps from background)", AndroidSettings.canDrawOverlays(ctx)) {
                ctx.startActivity(
                    Intent(
                        AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + ctx.packageName))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            })
            rows.add(PermRow("Battery: let KD AI run in background", false) {
                ctx.startActivity(
                    Intent(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            })
            rows.add(PermRow("App settings (all permissions)", true) { appSettings() })
            PermissionsScreen(
                rows = rows,
                onStopListening = { WakeWordService.stop(app); settings.setWake(false) },
                onClearNotes = { Notes(app).clear() },
                onBack = { screen = "home" }
            )
        }
        else -> HomeScreen(
            wake = wake, note = note, online = online, orb = orb, running = running,
            phraseCount = WakePhrases.list(true, true).size,
            onToggle = {
                if (running) { WakeWordService.stop(app); settings.setWake(false) }
                else requestAndStart()
            },
            onTalk = { talk() },
            go = { screen = it }
        )
    }
}
