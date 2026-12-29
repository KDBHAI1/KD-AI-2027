package com.kdai.assistant.wake

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.Settings
import com.kdai.assistant.voice.Lang

/**
 * Listens for ONE spoken command (after the wake word or a mic tap).
 * Tries the chosen language first, then the other two. Must be used on the main thread.
 */
class CommandListener(private val ctx: Context, private val settings: Settings) {
    private val main = Handler(Looper.getMainLooper())
    private var rec: SpeechRecognizer? = null
    private var active = false
    private var timeout: Runnable? = null

    val isActive: Boolean get() = active

    private fun languageOrder(): List<String> {
        val all = listOf("en", "hi", "gu")
        val first = settings.language
        val order = if (first == "auto") all else listOf(first) + all.filter { it != first }
        return order.map { Lang.recognizerTag(it) }
    }

    fun listen(onText: (String) -> Unit, onFail: (String) -> Unit) {
        cancel()
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            onFail("Speech recognition is not available on this phone.")
            return
        }
        active = true
        attempt(0, languageOrder(), onText, onFail)
    }

    private fun attempt(
        i: Int,
        langs: List<String>,
        onText: (String) -> Unit,
        onFail: (String) -> Unit) {
        if (!active) return
        if (i >= langs.size) { finishWith(null); onFail("I did not hear a command."); return }
        val r = SpeechRecognizer.createSpeechRecognizer(ctx)
        rec = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                AssistantBus.pushLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                if (!active) return
                val retry = error == SpeechRecognizer.ERROR_NO_MATCH ||
                    error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                dispose(r)
                if (retry) attempt(i + 1, langs, onText, onFail)
                else { active = false; onFail(describe(error)) }
            }
            override fun onResults(results: Bundle?) {
                if (!active) return
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                dispose(r)
                if (text.isNullOrBlank()) attempt(i + 1, langs, onText, onFail)
                else { active = false; AssistantBus.pushLevel(0f); onText(text) }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, langs[i])
            .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.packageName)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, settings.mode == "offline")
        if (Build.VERSION.SDK_INT >= 33) {
            intent.putStringArrayListExtra(
                RecognizerIntent.EXTRA_ADDITIONAL_LANGUAGES, ArrayList(langs.filter { it != langs[i] })
            )
        }
        r.startListening(intent)
        val t = Runnable {
            if (active && rec === r) { dispose(r); attempt(i + 1, langs, onText, onFail) }
        }
        timeout = t
        main.postDelayed(t, 9000)
    }

    private fun describe(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "This language needs internet for speech recognition."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "The microphone is busy."
        else -> "Speech recognition error ($error)."
    }

    private fun dispose(r: SpeechRecognizer) {
        timeout?.let { main.removeCallbacks(it) }
        timeout = null
        try { r.cancel() } catch (e: Exception) { }
        main.post { try { r.destroy() } catch (e: Exception) { } }
        if (rec === r) rec = null
    }

    private fun finishWith(unused: String?) { active = false }

    fun cancel() {
        active = false
        rec?.let { dispose(it) }
    }
}
