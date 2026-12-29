package com.kdai.assistant.commands

enum class Cat(val title: String) {
    PHONE("Phone controls"),
    CALLING("Calling and contacts"),
    MESSAGING("WhatsApp and messaging"),
    CAMERA("Camera and photos"),
    MEDIA("Music and media"),
    INTERNET("Internet and search"),
    AI("AI conversation"),
    TIME("Time and reminders"),
    ALARMS("Alarms and calendar"),
    DEVICE("Battery and device info"),
    NAVIGATION("Navigation"),
    PRODUCTIVITY("Productivity"),
    APPS("App management"),
    CONTROL("Assistant control")
}

/**
 * One voice command. [triggers] hold English, Hindi and Gujarati wordings (script and romanized).
 * [prio] decides ties: higher wins, then the longer matching trigger.
 */
class Cmd(
    val id: Int,
    val cat: Cat,
    val name: String,
    val triggers: List<String>,
    val confirm: Boolean = false,
    val prio: Int = 0
)

/** A reply in up to three languages. [confirm] means "I am waiting for yes or no". */
class Reply(
    val en: String,
    val hi: String? = null,
    val gu: String? = null,
    val confirm: Boolean = false
) {
    fun text(lang: String): String = when (lang) {
        "hi" -> hi ?: en
        "gu" -> gu ?: en
        else -> en
    }
}
