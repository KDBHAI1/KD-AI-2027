package com.kdai.assistant

import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.WakeState
import com.kdai.assistant.ui.components.OrbState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbStateTest {
    @Test fun idleLabel() = assertEquals("Idle", OrbState.Idle.label)

    @Test fun stateMachineBlocksBadJumps() {
        AssistantBus.move(WakeState.IDLE)
        assertFalse(AssistantBus.move(WakeState.SPEAKING_RESPONSE))
        assertTrue(AssistantBus.move(WakeState.INITIALIZING))
        assertTrue(AssistantBus.move(WakeState.LISTENING_FOR_WAKE_WORD))
        assertFalse(AssistantBus.move(WakeState.SPEAKING_RESPONSE))
        assertTrue(AssistantBus.move(WakeState.WAKE_WORD_DETECTED))
        assertTrue(AssistantBus.move(WakeState.COMMAND_LISTENING))
        AssistantBus.move(WakeState.IDLE)
    }
}
