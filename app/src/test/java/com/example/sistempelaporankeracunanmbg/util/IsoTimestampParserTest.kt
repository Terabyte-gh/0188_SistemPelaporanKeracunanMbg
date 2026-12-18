package com.example.sistempelaporankeracunanmbg.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class IsoTimestampParserTest {

    @Test
    fun `parses UTC millis, UTC seconds, and +0700 offset consistently`() {
        val utcWithMillis = IsoTimestampParser.parseToEpochMillis("2026-12-18T07:25:10.000Z")
        val utcWithoutMillis = IsoTimestampParser.parseToEpochMillis("2026-12-18T07:25:10Z")
        val wibOffset = IsoTimestampParser.parseToEpochMillis("2026-12-18T14:25:10+07:00")

        assertEquals(utcWithMillis, utcWithoutMillis)
        assertEquals(utcWithMillis, wibOffset)
    }

    @Test
    fun `formats epoch millis to UTC ISO-8601 and Indonesian display string`() {
        val millis = IsoTimestampParser.parseToEpochMillis("2026-12-18T07:25:10.123Z")
        val iso = IsoTimestampParser.formatUtcIso(millis)
        val displayWib = IsoTimestampParser.formatDisplayId(millis, ZoneId.of("Asia/Jakarta"))

        assertEquals("2026-12-18T07:25:10.123Z", iso)
        assertTrue(displayWib.contains("18"))
        assertTrue(displayWib.contains("2026"))
        assertTrue(displayWib.contains("14:25"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws IllegalArgumentException for invalid timestamp`() {
        IsoTimestampParser.parseToEpochMillis("bukan-tanggal")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws IllegalArgumentException for blank timestamp`() {
        IsoTimestampParser.parseToEpochMillis("   ")
    }
}
