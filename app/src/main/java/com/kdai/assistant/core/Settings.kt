package com.kdai.assistant.core

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf

/** All user settings. Stored privately on the phone. */
class Settings private constructor(ctx: Context) {
    private val p: SharedPreferences =
        ctx.getSharedPreferences("kdai_settings", Context.MODE_PRIVATE)

    private val wakeS = mutableStateOf(p.getBoolean("wake", false))
    private val heyS = mutableStateOf(p.getBoolean("hey", true))
    private val helloS = mutableStateOf(p.getBoolean("hello", true))
    private val sensS = mutableStateOf(p.getInt("sens", 1))
    private val langS = mutableStateOf(p.getString("lang", "auto") ?: "auto")
    private val rateS = mutableStateOf(p.getFloat("rate", 1.0f))
    private val pitchS = mutableStateOf(p.getFloat("pitch", 1.1f))
    private val voiceS = mutableStateOf(p.getString("voice", "") ?: "")
    private val modeS = mutableStateOf(p.getString("mode", "auto") ?: "auto")
    private val confirmS = mutableStateOf(p.getBoolean("confirm", true))
    private val urlS = mutableStateOf(p.getString("url", "") ?: "")
    private val tokenS = mutableStateOf(p.getString("token", "") ?: "")

    val wakeEnabled: Boolean get() = wakeS.value
    val phraseHey: Boolean get() = heyS.value
    val phraseHello: Boolean get() = helloS.value
    val sensitivity: Int get() = sensS.value
    val language: String get() = langS.value
    val speechRate: Float get() = rateS.value
    val pitch: Float get() = pitchS.value
    val voiceName: String get() = voiceS.value
    val mode: String get() = modeS.value
    val confirmSensitive: Boolean get() = confirmS.value
    val backendUrl: String get() = urlS.value
    val backendToken: String get() = tokenS.value

    fun setWake(v: Boolean) { wakeS.value = v; p.edit().putBoolean("wake", v).apply() }
    fun setHey(v: Boolean) { heyS.value = v; p.edit().putBoolean("hey", v).apply() }
    fun setHello(v: Boolean) { helloS.value = v; p.edit().putBoolean("hello", v).apply() }
    fun setSensitivity(v: Int) { sensS.value = v; p.edit().putInt("sens", v).apply() }
    fun setLanguage(v: String) { langS.value = v; p.edit().putString("lang", v).apply() }
    fun setSpeechRate(v: Float) { rateS.value = v; p.edit().putFloat("rate", v).apply() }
    fun setPitch(v: Float) { pitchS.value = v; p.edit().putFloat("pitch", v).apply() }
    fun setVoiceName(v: String) { voiceS.value = v; p.edit().putString("voice", v).apply() }
    fun setMode(v: String) { modeS.value = v; p.edit().putString("mode", v).apply() }
    fun setConfirm(v: Boolean) { confirmS.value = v; p.edit().putBoolean("confirm", v).apply() }
    fun setBackendUrl(v: String) { urlS.value = v; p.edit().putString("url", v).apply() }
    fun setBackendToken(v: String) { tokenS.value = v; p.edit().putString("token", v).apply() }

    companion object {
        @Volatile private var inst: Settings? = null
        fun get(ctx: Context): Settings = inst ?: synchronized(this) {
            inst ?: Settings(ctx.applicationContext).also { inst = it }
        }
    }
}
