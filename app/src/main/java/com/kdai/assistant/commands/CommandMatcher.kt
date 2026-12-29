package com.kdai.assistant.commands

import com.kdai.assistant.wake.WakePhrases

/** Finds the command for a sentence. Pure Kotlin so it can be unit tested. */
object CommandMatcher {
    class Match(val cmd: Cmd, val trigger: String, val rest: String)

    private val latin = Regex("^[a-z0-9 .'&+@-]+$")
    private val stopWords = setOf(
        "to", "for", "on", "of", "the", "a", "an", "please", "plz", "ko", "ne", "par",
        "\u0915\u094b", "\u0928\u0947", "\u0915\u0947", "\u0932\u093f\u090f", "\u092a\u0930",
        "\u0aa8\u0ac7", "\u0aae\u0abe\u0a9f\u0ac7", "\u0aaa\u0ab0"
    )
    private val yes = setOf(
        "yes", "yeah", "yep", "ok", "okay", "confirm", "sure", "haan", "ha", "haa", "han",
        "\u0939\u093e\u0901", "\u0939\u093e\u0902", "\u0939\u093e", "\u0920\u0940\u0915 \u0939\u0948",
        "\u0915\u0930\u094b", "\u0939\u093e\u0901 \u091c\u0940",
        "\u0ab9\u0abe", "\u0ab9\u0abe \u0a9c\u0ac0", "\u0aad\u0ab2\u0ac7", "\u0a95\u0ab0\u0acb"
    )
    private val no = setOf(
        "no", "nope", "cancel", "stop", "nahi", "na", "dont",
        "\u0928\u0939\u0940\u0902", "\u0928\u093e", "\u092e\u0924", "\u0930\u0926\u094d\u0926",
        "\u0aa8\u0abe", "\u0aa8\u0ab9\u0ac0\u0a82", "\u0aa8\u0ab9\u0abf", "\u0ab0\u0aa6"
    )

    fun normalize(s: String): String =
        s.lowercase().replace(Regex("[?!,;\"()\\u0964]"), " ").replace(Regex("\\s+"), " ").trim()

    private fun rx(trigger: String): Regex? =
        if (latin.matches(trigger))
            Regex("(^|[^a-z0-9])" + Regex.escape(trigger) + "($|[^a-z0-9])")
        else null

    private fun contains(t: String, trigger: String): Boolean {
        val r = rx(trigger)
        return if (r != null) r.containsMatchIn(t) else t.contains(trigger)
    }

    private fun remove(t: String, trigger: String): String {
        val r = rx(trigger)
        val out = if (r != null) r.replaceFirst(t, " ") else t.replaceFirst(trigger, " ")
        return out.replace(Regex("\\s+"), " ").trim()
    }

    fun cleanRest(s: String): String {
        val words = s.trim().split(" ").filter { it.isNotEmpty() }.toMutableList()
        while (words.isNotEmpty() && words.first() in stopWords) words.removeAt(0)
        while (words.isNotEmpty() && words.last() in stopWords) words.removeAt(words.size - 1)
        return words.joinToString(" ")
    }

    fun match(text: String, commands: List<Cmd> = COMMANDS): Match? {
        val t = normalize(WakePhrases.strip(text))
        if (t.isEmpty()) return null
        var best: Match? = null
        var bestKey = Long.MIN_VALUE
        for (c in commands) {
            for (trig in c.triggers) {
                if (trig.isEmpty() || !contains(t, trig)) continue
                val key = c.prio.toLong() * 1000L + trig.length
                if (key > bestKey) {
                    bestKey = key
                    best = Match(c, trig, cleanRest(remove(t, trig)))
                }
            }
        }
        return best
    }

    /** true = yes, false = no, null = something else. */
    fun yesNo(text: String): Boolean? {
        val t = normalize(text)
        if (t in yes) return true
        if (t in no) return false
        return null
    }
}
