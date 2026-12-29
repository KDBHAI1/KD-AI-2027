package com.kdai.assistant.wake

/** All spoken variants that wake KD AI. Speech engines often mis-hear "KD", so we accept many. */
object WakePhrases {
    private val heyWords = listOf("hey", "hay", "hi", "okay", "ok")
    private val helloWords = listOf("hello", "hullo", "hallo")
    private val names = listOf(
        "kd", "k d", "kay dee", "kay d", "k dee", "katie", "katy",
        "cady", "caddy", "kady", "kaydee"
    )
    private val nameOnly = setOf("kay dee", "kaydee", "katie", "katy")

    fun heyList(): List<String> = heyWords.flatMap { h -> names.map { "$h $it" } }
    fun helloList(): List<String> = helloWords.flatMap { h -> names.map { "$h $it" } }

    fun list(hey: Boolean, hello: Boolean): List<String> =
        (if (hey) heyList() else emptyList()) + (if (hello) helloList() else emptyList())

    /** sensitivity: 0 = strict, 1 = normal, 2 = easy (also accepts the name alone). */
    fun isWake(text: String, phrases: List<String>, sensitivity: Int): Boolean {
        val t = text.trim().lowercase()
        if (t.isEmpty()) return false
        if (phrases.any { t == it || t.contains(it) }) return true
        return sensitivity >= 2 && nameOnly.any { t == it }
    }

    /** Removes a leading wake phrase from a command like "hey kd open youtube". */
    fun strip(text: String): String {
        var t = text.trim().lowercase()
        val all = (heyList() + helloList()).sortedByDescending { it.length }
        for (p in all) {
            if (t.startsWith(p)) { t = t.removePrefix(p).trim(); break }
        }
        return t
    }
}
