package com.kdai.assistant.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.kdai.assistant.MainActivity
import com.kdai.assistant.ai.BackendAiProvider
import com.kdai.assistant.commands.CommandEngine
import com.kdai.assistant.commands.Reply
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.Settings
import com.kdai.assistant.core.WakeState
import com.kdai.assistant.voice.Lang
import com.kdai.assistant.voice.Speaker
import com.kdai.assistant.wake.CommandListener
import com.kdai.assistant.wake.WakePhrases
import com.kdai.assistant.wake.WakeWordDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * The always-listening microphone foreground service.
 * Wake word: on-device (Vosk). Command: the phone's speech recognizer, only AFTER the wake word.
 */
class WakeWordService : Service() {

    companion object {
        const val ACTION_START = "com.kdai.assistant.START"
        const val ACTION_STOP = "com.kdai.assistant.STOP"
        const val ACTION_SLEEP = "com.kdai.assistant.SLEEP"
        const val ACTION_WAKE = "com.kdai.assistant.WAKE"
        private const val CHANNEL = "kdai_listening"
        private const val NOTIF_ID = 1001
        private const val COOLDOWN_MS = 2500L

        @Volatile var instance: WakeWordService? = null

        fun start(ctx: Context) {
            val i = Intent(ctx, WakeWordService::class.java).setAction(ACTION_START)
            ContextCompat.startForegroundService(ctx, i)
        }

        fun stop(ctx: Context) {
            val s = instance
            if (s != null) s.shutdown()
            else ctx.stopService(Intent(ctx, WakeWordService::class.java))
        }
    }

    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var settings: Settings
    private lateinit var speaker: Speaker
    private lateinit var detector: WakeWordDetector
    private lateinit var listener: CommandListener
    private lateinit var engine: CommandEngine

    private var foregrounded = false
    private var started = false
    @Volatile private var destroyed = false
    private var continuous = false
    private var sleepRequested = false
    private var stopRequested = false
    private var pauseNote: String? = null
    private var lastTrigger = 0L
    private var emptyStreak = 0
    private var errorRestarts = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        settings = Settings.get(this)
        speaker = Speaker(this, settings)
        listener = CommandListener(this, settings)
        detector = WakeWordDetector(
            this,
            { t -> main.post { onWake(t) } },
            { m -> main.post { onDetectorError(m) } }
        )
        engine = CommandEngine(
            this,
            settings,
            DefaultControl(this, settings),
            BackendAiProvider(settings))
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "KD AI listening", NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { shutdown(); return START_NOT_STICKY }
            ACTION_SLEEP -> { if (foregrounded) pause("Paused") else stopSelf(); return START_NOT_STICKY }
            ACTION_WAKE -> { if (foregrounded) resume() else stopSelf(); return START_NOT_STICKY }
            else -> begin()
        }
        return START_NOT_STICKY
    }

    // ---------- start ----------
    private fun hasMic() =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun begin() {
        if (!hasMic()) {
            AssistantBus.move(WakeState.ERROR, "Microphone permission is missing.")
            stopSelf()
            return
        }
        if (!foregrounded) {
            try {
                val type = if (Build.VERSION.SDK_INT >= 30) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
                ServiceCompat.startForeground(
                    this,
                    NOTIF_ID,
                    buildNotification("Starting...", false),
                    type)
                foregrounded = true
            } catch (e: Exception) {
                AssistantBus.move(
                    WakeState.ERROR,
                    "Android did not allow the microphone service: " + (e.message ?: ""))
                stopSelf()
                return
            }
        }
        if (started) { resume(); return }
        started = true
        AssistantBus.move(WakeState.IDLE)
        AssistantBus.move(WakeState.INITIALIZING, "Preparing the wake-word model")
        notifyText("Preparing the wake-word model (first start can take a minute)...", false)
        detector.prepare { ok ->
            main.post {
                if (destroyed) return@post
                if (ok) listenForWake()
                else fail("The wake-word model is missing from this build.")
            }
        }
    }

    // ---------- wake word ----------
    private fun toListening(): Boolean {
        if (AssistantBus.move(WakeState.LISTENING_FOR_WAKE_WORD)) return true
        AssistantBus.move(WakeState.IDLE)
        AssistantBus.move(WakeState.INITIALIZING)
        return AssistantBus.move(WakeState.LISTENING_FOR_WAKE_WORD)
    }

    private fun listenForWake() {
        if (destroyed) return
        if (!settings.wakeEnabled) { doPause("Wake word is off"); return }
        if (inCall()) {
            notifyText("Paused during a phone call", true)
            main.postDelayed({ listenForWake() }, 2000)
            return
        }
        val phrases = WakePhrases.list(settings.phraseHey, settings.phraseHello)
        if (phrases.isEmpty()) { doPause("Choose Hey KD or Hello KD in Settings"); return }
        toListening()
        if (detector.start(phrases, settings.sensitivity)) {
            notifyText("Listening for Hey KD or Hello KD", false)
        }
    }

    private fun onWake(text: String) {
        if (destroyed || AssistantBus.state.value != WakeState.LISTENING_FOR_WAKE_WORD) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastTrigger < COOLDOWN_MS) { listenForWake(); return }
        if (!AssistantBus.move(WakeState.WAKE_WORD_DETECTED, text)) return
        lastTrigger = now
        errorRestarts = 0
        detector.stop()
        beep()
        main.postDelayed({ startCommand() }, 250)
    }

    private fun onDetectorError(msg: String) {
        if (destroyed) return
        detector.stop()
        errorRestarts++
        AssistantBus.move(WakeState.ERROR, msg)
        if (errorRestarts > 3) { notifyText("Stopped: $msg", true); return }
        notifyText("Retrying: $msg", false)
        main.postDelayed({
            if (!destroyed && AssistantBus.state.value == WakeState.ERROR) {
                AssistantBus.move(WakeState.INITIALIZING)
                listenForWake()
            }
        }, 3000)
    }

    private fun fail(msg: String) {
        AssistantBus.move(WakeState.ERROR, msg)
        notifyText(msg, true)
    }

    // ---------- command ----------
    private fun startCommand() {
        if (destroyed) return
        if (!AssistantBus.move(WakeState.COMMAND_LISTENING, "Say your command")) { listenForWake(); return }
        notifyText("Listening to you...", false)
        listener.listen({ onCommandText(it) }, { onCommandFail(it) })
    }

    private fun onCommandText(text: String) {
        if (destroyed) return
        emptyStreak = 0
        if (!AssistantBus.move(WakeState.PROCESSING_COMMAND, text)) return
        scope.launch {
            AssistantBus.move(WakeState.EXECUTING_COMMAND)
            val reply = try {
                engine.handle(text)
            } catch (e: Exception) {
                Reply("Something went wrong with that command.")
            }
            val lang = Lang.detect(text)
            val out = reply.text(lang)
            AssistantBus.lastAnswer = out
            AssistantBus.move(WakeState.SPEAKING_RESPONSE, out)
            notifyText(out, false)
            speaker.speak(out, lang) { afterSpeech(reply) }
        }
    }

    private fun onCommandFail(why: String) {
        if (destroyed) return
        emptyStreak++
        if (continuous && emptyStreak < 3) { startCommand(); return }
        if (emptyStreak >= 3) continuous = false
        AssistantBus.move(WakeState.RETURNING_TO_LISTENING, why)
        main.postDelayed({ listenForWake() }, 400)
    }

    private fun afterSpeech(reply: Reply) {
        if (destroyed) return
        if (stopRequested) { shutdown(); return }
        if (sleepRequested) { sleepRequested = false; doPause(pauseNote ?: "Sleeping"); return }
        if (reply.confirm || continuous) { startCommand(); return }
        AssistantBus.move(WakeState.RETURNING_TO_LISTENING)
        main.postDelayed({ listenForWake() }, 600)
    }

    // ---------- controls ----------
    fun triggerManual(): Boolean {
        if (AssistantBus.state.value != WakeState.LISTENING_FOR_WAKE_WORD) return false
        detector.stop()
        if (!AssistantBus.move(WakeState.WAKE_WORD_DETECTED, "button")) return false
        beep()
        main.postDelayed({ startCommand() }, 250)
        return true
    }

    fun pause(note: String) { main.post { doPause(note) } }

    private fun doPause(note: String) {
        detector.stop()
        listener.cancel()
        speaker.stop()
        AssistantBus.move(WakeState.PAUSED, note)
        notifyText("$note. Tap Resume to listen again.", true)
    }

    fun resume() {
        main.post {
            if (destroyed) return@post
            val s = AssistantBus.state.value
            if (s != WakeState.PAUSED && s != WakeState.ERROR && s != WakeState.IDLE) return@post
            settings.setWake(true)
            errorRestarts = 0
            if (detector.isReady) listenForWake()
            else detector.prepare { ok -> main.post { if (ok) listenForWake() else fail("Wake-word model missing.") } }
        }
    }

    fun setContinuous(on: Boolean) { continuous = on; emptyStreak = 0 }

    fun pauseAfterSpeech(note: String) { sleepRequested = true; pauseNote = note }

    fun shutdownAfterSpeech() { stopRequested = true }

    fun shutdown() {
        main.post {
            settings.setWake(false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    // ---------- helpers ----------
    private fun inCall(): Boolean {
        val m = getSystemService(AudioManager::class.java).mode
        return m == AudioManager.MODE_IN_CALL || m == AudioManager.MODE_IN_COMMUNICATION ||
            m == AudioManager.MODE_RINGTONE
    }

    private fun beep() {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            main.postDelayed({ tg.release() }, 500)
        } catch (e: Exception) { }
    }

    private fun buildNotification(text: String, paused: Boolean): Notification {
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            flags
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, WakeWordService::class.java).setAction(ACTION_STOP), flags
        )
        val toggle = PendingIntent.getService(
            this, 2,
            Intent(this, WakeWordService::class.java).setAction(if (paused) ACTION_WAKE else ACTION_SLEEP),
            flags
        )
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("KD AI is listening")
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, "Stop listening", stop)
            .addAction(0, if (paused) "Resume" else "Pause", toggle)
            .build()
    }

    private fun notifyText(text: String, paused: Boolean) {
        if (!foregrounded) return
        try {
            getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification(text, paused))
        } catch (e: Exception) { }
    }

    override fun onDestroy() {
        destroyed = true
        main.removeCallbacksAndMessages(null)
        detector.release()
        listener.cancel()
        speaker.shutdown()
        scope.cancel()
        AssistantBus.move(WakeState.IDLE)
        instance = null
        super.onDestroy()
    }
}
