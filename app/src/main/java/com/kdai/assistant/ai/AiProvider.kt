package com.kdai.assistant.ai

/**
 * Provider-independent AI brain. The Android app only talks to our own backend,
 * so no AI key ever lives in the APK or on GitHub.
 */
interface AiProvider {
    /** Returns the answer, or null when the AI is not configured or not reachable. */
    suspend fun ask(text: String, lang: String, history: List<Pair<Boolean, String>>): String?
}
