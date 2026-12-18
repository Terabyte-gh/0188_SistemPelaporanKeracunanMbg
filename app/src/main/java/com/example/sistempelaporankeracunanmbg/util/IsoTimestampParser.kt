package com.example.sistempelaporankeracunanmbg.util

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * ISO-8601 timestamp parser & formatter safe for minSdk 24 via Android core library desugaring.
 */
object IsoTimestampParser {
    private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")
    private val displayFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", indonesianLocale)

    fun parseToInstant(isoString: String): Instant {
        val trimmed = isoString.trim()
        require(trimmed.isNotEmpty()) { "Timestamp ISO-8601 tidak boleh kosong." }

        return try {
            OffsetDateTime.parse(trimmed).toInstant()
        } catch (_: DateTimeParseException) {
            try {
                Instant.parse(trimmed)
            } catch (ex: DateTimeParseException) {
                throw IllegalArgumentException("Format timestamp ISO-8601 tidak valid.", ex)
            }
        }
    }

    fun parseToEpochMillis(isoString: String): Long = parseToInstant(isoString).toEpochMilli()

    fun formatUtcIso(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis).toString()

    fun formatDisplayId(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(zoneId)
            .format(displayFormatter)
    }
}
