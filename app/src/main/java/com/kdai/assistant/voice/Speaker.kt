package com.kdai.assistant.voice

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.kdai.assistant.core.Settings
import java.util.Locale

/** Text to speech with the phone's own engine. Prefers a female voice. */
class Speaker(ctx: Context, private val settings: Settings) {
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var ready = false
    private var tts: TextToSpeech? = null
    private var pendingDone: (() -> Unit)? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(text: String, lang: String, onDone: () -> Unit = {}) {
        val t = tts
        if (t == null || !ready || text.isBlank()) { main.post { onDone() }; return }
        var code = lang
        var r = t.setLanguage(Locale(code, "IN"))
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            code = "en"
            t.setLanguage(Locale("en", "IN"))
        }
        pickVoice(t, code)
        t.setSpeechRate(settings.speechRate)
        t.setPitch(settings.pitch)
        pendingDone = onDone
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { finish() }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { finish() }
        })
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kdai")
    }

    private fun finish() {
        val cb = pendingDone
        pendingDone = null
        main.post { cb?.invoke() }
    }

    private fun pickVoice(t: TextToSpeech, code: String) {
        val all = try { t.voices?.toList().orEmpty() } catch (e: Exception) { emptyList() }
        val inLang = all.filter { it.locale.language == code }
        val chosen = inLang.firstOrNull { it.name == settings.voiceName }
            ?: inLang.firstOrNull { it.name.contains("female", ignoreCase = true) }
            ?: inLang.firstOrNull { it.name.contains("-x-", ignoreCase = true) && !it.isNetworkConnectionRequired }
        if (chosen != null) t.voice = chosen
    }

    fun voiceNames(code: String): List<String> {
        val t = tts ?: return emptyList()
        return try {
            t.voices?.filter { it.locale.language == code }?.map { it.name }?.sorted().orEmpty()
        } catch (e: Exception) { emptyList() }
    }

    val isSpeaking: Boolean get() = tts?.isSpeaking == true

    fun stop() {
        tts?.stop()
        pendingDone = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
