package com.kdai.assistant.wake

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.kdai.assistant.core.AssistantBus
import org.json.JSONArray
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.StorageService
import kotlin.math.sqrt

/**
 * On-device wake-word detection with Vosk (no audio leaves the phone).
 * Audio is processed in memory only and is never saved.
 */
class WakeWordDetector(
    private val ctx: Context,
    private val onDetected: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    @Volatile private var model: Model? = null
    @Volatile private var running = false
    private var thread: Thread? = null

    val isReady: Boolean get() = model != null

    fun prepare(done: (Boolean) -> Unit) {
        if (model != null) { done(true); return }
        StorageService.unpack(
            ctx, "model-en", "model",
            { m: Model -> model = m; done(true) },
            { e: java.io.IOException ->
                onError("Wake-word model could not be loaded: " + (e.message ?: "unknown"))
                done(false)
            }
        )
    }

    @SuppressLint("MissingPermission")
    fun start(phrases: List<String>, sensitivity: Int): Boolean {
        val m = model ?: return false
        if (running) return true
        val rate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) { onError("Microphone is not available."); return false }
        val rec = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION, rate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuf, 4096) * 2
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            onError("Microphone is busy (another app may be using it).")
            return false
        }
        running = true
        thread = Thread({ loop(rec, m, phrases, sensitivity) }, "kdai-wake").also { it.start() }
        return true
    }

    private fun loop(rec: AudioRecord, m: Model, phrases: List<String>, sens: Int) {
        var detected: String? = null
        var failure: String? = null
        var recognizer: Recognizer? = null
        try {
            val grammar = JSONArray(phrases + "[unk]").toString()
            recognizer = Recognizer(m, 16000f, grammar)
            val buf = ShortArray(2048)
            rec.startRecording()
            while (running) {
                val n = rec.read(buf, 0, buf.size)
                if (n < 0) { failure = "Audio read error ($n)"; break }
                if (n == 0) continue
                AssistantBus.pushLevel(level(buf, n))
                val text = if (recognizer.acceptWaveForm(buf, n)) {
                    JSONObject(recognizer.result).optString("text")
                } else if (sens >= 1) {
                    JSONObject(recognizer.partialResult).optString("partial")
                } else ""
                if (text.isNotEmpty() && WakePhrases.isWake(text, phrases, sens)) {
                    detected = text
                    break
                }
            }
        } catch (e: Exception) {
            failure = "Wake-word engine error: " + (e.message ?: "unknown")
        } finally {
            running = false
            try { rec.stop() } catch (e: Exception) { }
            rec.release()
            try { recognizer?.close() } catch (e: Exception) { }
            AssistantBus.pushLevel(0f)
        }
        // The microphone is released before we tell the service.
        detected?.let { onDetected(it) }
        failure?.let { onError(it) }
    }

    private fun level(b: ShortArray, n: Int): Float {
        var sum = 0.0
        for (i in 0 until n) sum += b[i].toDouble() * b[i].toDouble()
        val rms = sqrt(sum / n)
        return (rms / 6000.0).toFloat().coerceIn(0f, 1f)
    }

    fun stop() {
        running = false
        val t = thread
        if (t != null && t != Thread.currentThread()) {
            try { t.join(1500) } catch (e: InterruptedException) { }
        }
        thread = null
    }

    fun release() {
        stop()
        try { model?.close() } catch (e: Exception) { }
        model = null
    }
}
