package com.kokouliss.vaultanything.feature.family

import com.google.common.truth.Truth.assertThat
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import org.junit.Test

class TimelineTest {

    private val today = LocalDate.of(2026, 12, 8)

    private fun document(id: String, title: String, dateDay: LocalDate? = null, added: LocalDate? = null) = Document(
        id, "s1", "u1", title, DocumentKind.FILE,
        DocumentDetails(dateDay = dateDay?.toEpochDay()),
        createdAtMillis = added?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli() ?: 0L,
    )

    @Test
    fun `documents go by the day they are about, newest first, in months`() {
        val months = timeline(
            listOf(
                document("a", "Blood test", dateDay = LocalDate.of(2026, 11, 3), added = LocalDate.of(2026, 12, 1)),
                document("b", "School report", dateDay = LocalDate.of(2026, 12, 2)),
                document("c", "Passport", dateDay = LocalDate.of(2026, 11, 20)),
            ),
            ZoneOffset.UTC,
            today,
        )

        assertThat(months.map { it.first }).containsExactly(YearMonth.of(2026, 12), YearMonth.of(2026, 11)).inOrder()
        assertThat(months[1].second.map { it.document.id }).containsExactly("c", "a").inOrder()
    }

    @Test
    fun `without a day of its own a document stands on the day it was added, and says so`() {
        val months = timeline(listOf(document("a", "Car service", added = LocalDate.of(2026, 10, 5))), ZoneOffset.UTC, today)

        val entry = months.single().second.single()
        assertThat(entry.day).isEqualTo(LocalDate.of(2026, 10, 5))
        assertThat(entry.isAddedDay).isTrue()
    }

    @Test
    fun `a document still being saved is today's`() {
        val entry = timeline(listOf(document("a", "Scan")), ZoneOffset.UTC, today).single().second.single()
        assertThat(entry.day).isEqualTo(today)
    }

    @Test
    fun `documents of the same day go by title`() {
        val day = LocalDate.of(2026, 12, 1)
        val months = timeline(listOf(document("b", "x-ray", day), document("a", "Bill", day)), ZoneOffset.UTC, today)
        assertThat(months.single().second.map { it.document.title }).containsExactly("Bill", "x-ray").inOrder()
    }
}
