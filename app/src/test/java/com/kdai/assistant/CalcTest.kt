package com.kdai.assistant

import com.kdai.assistant.commands.Calc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcTest {
    @Test fun basic() = assertEquals(60.0, Calc.eval("12 * 5")!!, 0.0001)
    @Test fun words() = assertEquals(8.0, Calc.eval("5 plus 3")!!, 0.0001)
    @Test fun division() = assertEquals(25.0, Calc.eval("100 divided by 4")!!, 0.0001)
    @Test fun brackets() = assertEquals(14.0, Calc.eval("2 * (3 + 4)")!!, 0.0001)
    @Test fun rejectsText() = assertNull(Calc.eval("rm -rf"))
    @Test fun detects() {
        assertTrue(Calc.looksLikeMath("5+3"))
        assertFalse(Calc.looksLikeMath("call 9876543210"))
    }
}
