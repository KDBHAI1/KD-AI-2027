package com.kdai.assistant.commands

/** Understands times like "7 am", "7:30 pm", "19:45" and durations like "5 minutes". */
object TimeParse {
    private val clock = Regex("(\\d{1,2})(?:[:.](\\d{2}))?\\s*(am|pm|a\\.m\\.|p\\.m\\.)?")
    private val eveningWords = listOf(
        "shaam", "sham", "raat", "evening", "night",
        "\u0936\u093e\u092e",
        "\u0930\u093e\u0924",
        "\u0ab8\u0abe\u0a82\u0a9c\u0ac7",
        "\u0ab0\u0abe\u0aa4\u0ac7"
    )

    /** Returns hour (0-23) and minute, or null. */
    fun clockTime(text: String): Pair<Int, Int>? {
        val t = text.lowercase()
        val m = clock.find(t) ?: return null
        var h = m.groupValues[1].toInt()
        val min = m.groupValues[2].ifEmpty { "0" }.toInt()
        val ap = m.groupValues[3].replace(".", "")
        if (ap == "pm" && h < 12) h += 12
        if (ap == "am" && h == 12) h = 0
        if (ap.isEmpty() && h < 12 && eveningWords.any { t.contains(it) }) h += 12
        if (h !in 0..23 || min !in 0..59) return null
        return h to min
    }

    /** Returns seconds, or null. Defaults to minutes when no unit is spoken. */
    fun seconds(text: String): Int? {
        val t = text.lowercase()
        val m = Regex("(\\d+)\\s*([a-z\\u0900-\\u097f\\u0a80-\\u0aff]*)").find(t) ?: return null
        val n = m.groupValues[1].toInt()
        val u = m.groupValues[2]
        val mult = when {
            u.startsWith("sec") || u.contains("\u0938\u0947\u0915\u0902\u0921") ||
                u.contains("\u0ab8\u0ac7\u0a95\u0a82\u0aa1") -> 1
            u.startsWith("hour") || u.startsWith("hr") || u.contains("\u0918\u0902\u091f") ||
                u.contains("\u0a95\u0ab2\u0abe\u0a95") || u.contains("\u0a98\u0a82\u0a9f") -> 3600
            else -> 60
        }
        return n * mult
    }
}
