package com.kdai.assistant.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class WakeState(val label: String) {
    IDLE("Idle"),
    INITIALIZING("Preparing"),
    LISTENING_FOR_WAKE_WORD("Listening for wake word"),
    WAKE_WORD_DETECTED("Wake word heard"),
    COMMAND_LISTENING("Listening to you"),
    PROCESSING_COMMAND("Thinking"),
    EXECUTING_COMMAND("Doing it"),
    SPEAKING_RESPONSE("Speaking"),
    RETURNING_TO_LISTENING("Going back to listening"),
    PAUSED("Paused"),
    ERROR("Error")
}

/** Shared, thread-safe state between the background service and the screens. */
object AssistantBus {
    private val _state = MutableStateFlow(WakeState.IDLE)
    val state: StateFlow<WakeState> = _state.asStateFlow()

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()

    private val _level = MutableStateFlow(0f)
    val level: StateFlow<Float> = _level.asStateFlow()

    @Volatile var lastAnswer: String = ""
    @Volatile var visibleActivities: Int = 0
    val appVisible: Boolean get() = visibleActivities > 0

    private val allowed: Map<WakeState, Set<WakeState>> = mapOf(
        WakeState.IDLE to setOf(WakeState.INITIALIZING),
        WakeState.INITIALIZING to setOf(WakeState.LISTENING_FOR_WAKE_WORD),
        WakeState.LISTENING_FOR_WAKE_WORD to setOf(
            WakeState.WAKE_WORD_DETECTED, WakeState.COMMAND_LISTENING
        ),
        WakeState.WAKE_WORD_DETECTED to setOf(WakeState.COMMAND_LISTENING),
        WakeState.COMMAND_LISTENING to setOf(
            WakeState.PROCESSING_COMMAND, WakeState.RETURNING_TO_LISTENING
        ),
        WakeState.PROCESSING_COMMAND to setOf(
            WakeState.EXECUTING_COMMAND, WakeState.RETURNING_TO_LISTENING
        ),
        WakeState.EXECUTING_COMMAND to setOf(
            WakeState.SPEAKING_RESPONSE, WakeState.RETURNING_TO_LISTENING
        ),
        WakeState.SPEAKING_RESPONSE to setOf(
            WakeState.RETURNING_TO_LISTENING, WakeState.COMMAND_LISTENING
        ),
        WakeState.RETURNING_TO_LISTENING to setOf(
            WakeState.LISTENING_FOR_WAKE_WORD, WakeState.COMMAND_LISTENING
        ),
        WakeState.PAUSED to setOf(
            WakeState.INITIALIZING, WakeState.LISTENING_FOR_WAKE_WORD
        ),
        WakeState.ERROR to setOf(WakeState.INITIALIZING)
    )

    /** Returns false (and changes nothing) when the transition is not allowed. */
    @Synchronized
    fun move(to: WakeState, note: String = ""): Boolean {
        val from = _state.value
        val always = to == WakeState.IDLE || to == WakeState.ERROR || to == WakeState.PAUSED
        if (from == to) { _note.value = note; return true }
        if (!always && allowed[from]?.contains(to) != true) return false
        _state.value = to
        _note.value = note
        return true
    }

    fun pushLevel(v: Float) { _level.value = v }
}
