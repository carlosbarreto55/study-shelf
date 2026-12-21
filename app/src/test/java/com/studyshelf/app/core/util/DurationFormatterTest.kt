package com.studyshelf.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {

    @Test
    fun `formatDurationShort handles zero, minutes, exact hours, and mixed hours`() {
        assertEquals("0min", formatDurationShort(0L))
        assertEquals("45min", formatDurationShort(45 * 60L))
        assertEquals("6h", formatDurationShort(6 * 3600L))
        assertEquals("1h 30min", formatDurationShort(90 * 60L))
    }

    @Test
    fun `formatMinutesLabel formats cleanly`() {
        assertEquals("30min", formatMinutesLabel(30))
        assertEquals("4h", formatMinutesLabel(240))
        assertEquals("4h 30m", formatMinutesLabel(270))
    }

    @Test
    fun `formatStopwatch pads hh mm ss`() {
        assertEquals("00:00:00", formatStopwatch(0L))
        assertEquals("00:05:09", formatStopwatch(309L))
        assertEquals("01:05:09", formatStopwatch(3909L))
    }
}
