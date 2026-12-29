package com.kdai.assistant

import com.kdai.assistant.commands.COMMANDS
import com.kdai.assistant.commands.CommandMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandMatcherTest {
    private fun id(text: String): Int? = CommandMatcher.match(text)?.cmd?.id

    @Test fun hasAtLeast100Commands() = assertTrue(COMMANDS.size >= 100)

    @Test fun idsAreUnique() = assertEquals(COMMANDS.size, COMMANDS.map { it.id }.toSet().size)

    @Test fun everyTriggerFindsItsOwnCommand() {
        for (c in COMMANDS) for (t in c.triggers) {
            assertEquals("trigger '$t' of command ${c.id}", c.id, id(t))
        }
    }

    @Test fun controlCommands91to100() {
        assertEquals(91, id("start background assistant"))
        assertEquals(92, id("stop background assistant"))
        assertEquals(93, id("activate wake word"))
        assertEquals(94, id("deactivate wake word"))
        assertEquals(95, id("start continuous listening"))
        assertEquals(96, id("stop listening"))
        assertEquals(97, id("switch to offline mode"))
        assertEquals(98, id("switch to online mode"))
        assertEquals(99, id("repeat your last answer"))
        assertEquals(100, id("go to sleep kd"))
    }

    @Test fun englishHindiGujaratiOpenYoutube() {
        assertEquals(43, id("open youtube"))
        assertEquals(43, id("\u092f\u0942\u091f\u094d\u092f\u0942\u092c \u0916\u094b\u0932\u094b"))
        assertEquals(43, id("\u0aaf\u0ac1\u0a9f\u0acd\u0aaf\u0ac1\u0aac \u0a96\u0acb\u0ab2\u0acb"))
    }

    @Test fun wakePhraseIsIgnoredInsideCommand() {
        assertEquals(21, id("hey kd open whatsapp"))
        assertEquals(21, id("hello kd open whatsapp"))
    }

    @Test fun genericOpenKeepsAppName() {
        val m = CommandMatcher.match("open instagram")
        assertNotNull(m)
        assertEquals(101, m!!.cmd.id)
        assertEquals("instagram", m.rest)
    }

    @Test fun callKeepsNumberAndAsksConfirmation() {
        val m = CommandMatcher.match("call 98765 43210")!!
        assertEquals(13, m.cmd.id)
        assertTrue(m.cmd.confirm)
        assertEquals("98765 43210", m.rest)
    }

    @Test fun yesNoWords() {
        assertEquals(true, CommandMatcher.yesNo("Yes"))
        assertEquals(true, CommandMatcher.yesNo("haan"))
        assertEquals(false, CommandMatcher.yesNo("cancel"))
        assertEquals(null, CommandMatcher.yesNo("open youtube"))
    }

    @Test fun sensitiveCommandsAskFirst() {
        for (n in listOf(13, 20, 22, 24, 28, 102)) {
            assertTrue("command $n", COMMANDS.first { it.id == n }.confirm)
        }
    }
}
