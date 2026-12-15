package com.kokouliss.vaultanything.feature.documents

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import java.time.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DetailsTextTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun `the details read as the page shows them, a line each, and skip what is empty`() {
        val document = Document(
            id = "d",
            spaceId = "s",
            ownerId = "o",
            title = "Passport",
            kind = DocumentKind.IMAGE,
            details = DocumentDetails(
                category = "identity",
                tags = listOf("travel"),
                fields = mapOf("number" to "AB123"),
                expiresDay = LocalDate.of(2030, 5, 1).toEpochDay(),
                note = "Renew early",
            ),
        )

        val lines = context.detailsText(document).lines()

        assertThat(lines[0]).isEqualTo("Passport")
        assertThat(lines[1]).isEqualTo("Identity, travel")
        assertThat(lines[2]).isEqualTo("Number: AB123")
        assertThat(lines[3]).startsWith("Valid until ")
        assertThat(lines[3]).contains("2030")
        assertThat(lines[4]).isEqualTo("Note: Renew early")
        assertThat(lines).hasSize(5)
    }
}
