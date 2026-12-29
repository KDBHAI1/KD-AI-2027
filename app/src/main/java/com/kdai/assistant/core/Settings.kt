package com.kdai.assistant.core

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** All user settings. Stored privately on the phone. */
class Settings private constructor(ctx: Context) {
    private val p: SharedPreferences =
        ctx.getSharedPreferences("kdai_settings", Context.MODE_PRIVATE)

    var wakeEnabled by mutableStateOf(p.getBoolean("wake", false)); private set
    var phraseHey by mutableStateOf(p.getBoolean("hey", true)); private set
    var phraseHello by mutableStateOf(p.getBoolean("hello", true)); private set
    var sensitivity by mutableStateOf(p.getInt("sens", 1)); private set
    var language by mutableStateOf(p.getString("lang", "auto") ?: "auto"); private set
    var speechRate by mutableStateOf(p.getFloat("rate", 1.0f)); private set
    var pitch by mutableStateOf(p.getFloat("pitch", 1.1f)); private set
    var voiceName by mutableStateOf(p.getString("voice", "") ?: ""); private set
    var mode by mutableStateOf(p.getString("mode", "auto") ?: "auto"); private set
    var confirmSensitive by mutableStateOf(p.getBoolean("confirm", true)); private set
    var backendUrl by mutableStateOf(p.getString("url", "") ?: ""); private set
    var backendToken by mutableStateOf(p.getString("token", "") ?: ""); private set

    fun setWake(v: Boolean) { wakeEnabled = v; p.edit().putBoolean("wake", v).apply() }
    fun setHey(v: Boolean) { phraseHey = v; p.edit().putBoolean("hey", v).apply() }
    fun setHello(v: Boolean) { phraseHello = v; p.edit().putBoolean("hello", v).apply() }
    fun setSensitivity(v: Int) { sensitivity = v; p.edit().putInt("sens", v).apply() }
    fun setLanguage(v: String) { language = v; p.edit().putString("lang", v).apply() }
    fun setSpeechRate(v: Float) { speechRate = v; p.edit().putFloat("rate", v).apply() }
    fun setPitch(v: Float) { pitch = v; p.edit().putFloat("pitch", v).apply() }
    fun setVoiceName(v: String) { voiceName = v; p.edit().putString("voice", v).apply() }
    fun setMode(v: String) { mode = v; p.edit().putString("mode", v).apply() }
    fun setConfirm(v: Boolean) { confirmSensitive = v; p.edit().putBoolean("confirm", v).apply() }
    fun setBackendUrl(v: String) { backendUrl = v; p.edit().putString("url", v).apply() }
    fun setBackendToken(v: String) { backendToken = v; p.edit().putString("token", v).apply() }

    companion object {
        @Volatile private var inst: Settings? = null
        fun get(ctx: Context): Settings = inst ?: synchronized(this) {
            inst ?: Settings(ctx.applicationContext).also { inst = it }
        }
    }
}
