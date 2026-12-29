package com.kdai.assistant

import com.kdai.assistant.wake.WakePhrases
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakePhrasesTest {
    @Test fun atLeast50Phrases() = assertTrue(WakePhrases.list(true, true).size >= 50)

    @Test fun heyOnlyAndHelloOnly() {
        assertTrue(WakePhrases.list(true, false).all { !it.startsWith("hello") })
        assertTrue(WakePhrases.list(false, true).all { it.startsWith("hel") || it.startsWith("hal") || it.startsWith("hul") })
    }

    @Test fun detects() {
        val p = WakePhrases.list(true, true)
        assertTrue(WakePhrases.isWake("hey k d", p, 1))
        assertTrue(WakePhrases.isWake("hello kay dee", p, 1))
        assertFalse(WakePhrases.isWake("hey google", p, 1))
        assertFalse(WakePhrases.isWake("katie", p, 1))
        assertTrue(WakePhrases.isWake("katie", p, 2))
    }

    @Test fun stripsLeadingWakePhrase() {
        assertEquals("open youtube", WakePhrases.strip("Hey KD open YouTube"))
    }
}
