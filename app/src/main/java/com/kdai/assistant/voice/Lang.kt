package com.kdai.assistant.voice

object Lang {
    /** Detects the language from the script: Gujarati, Hindi (Devanagari) or English. */
    fun detect(text: String): String {
        var gu = 0
        var hi = 0
        for (c in text) {
            when (c.code) {
                in 0x0A80..0x0AFF -> gu++
                in 0x0900..0x097F -> hi++
            }
        }
        return if (gu > 0 && gu >= hi) "gu" else if (hi > 0) "hi" else "en"
    }

    fun recognizerTag(code: String): String = when (code) {
        "gu" -> "gu-IN"
        "hi" -> "hi-IN"
        else -> "en-IN"
    }
}
