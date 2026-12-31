package com.chessvision.app

import com.chessvision.app.engine.*
import org.junit.Assert.*
import org.junit.Test

class FenTest {
    @Test fun startPositionRoundTrips() {
        val p = Position.parse(Position.START)!!
        assertEquals(Position.START, p.toFen()); assertNull(p.error())
    }
    @Test fun rejectsBadPositions() {
        assertNull(Position.parse("8/8 w"))
        assertNotNull(Position.parse("8/8/8/8/8/8/8/K7 w - -")!!.error())
        assertNotNull(Position.parse("k3R3/8/8/8/8/8/8/4K3 w - -")!!.error())
    }
    @Test fun parsesEngineInfo() {
        val a = parseInfo("info depth 12 score cp 35 nodes 1 pv e2e4 e7e5", Analysis())
        assertEquals(12, a.depth); assertEquals("e2e4 e7e5", a.pv)
    }
}
