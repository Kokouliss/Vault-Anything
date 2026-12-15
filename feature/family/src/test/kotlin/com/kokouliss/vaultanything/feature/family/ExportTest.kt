package com.kokouliss.vaultanything.feature.family

import com.google.common.truth.Truth.assertThat
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.Task
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Space
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExportTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val family = Space("s1", "Family", "u1", "ABCD2345", listOf(Member("u1", "Panos", Role.ADULT), Member("u3", "Nikos")), emptyList())

    @Test
    fun `the zip holds every file under its owner, and a list of every document`() = runTest {
        val passport = folder.newFile("passport.pdf").apply { writeText("pdf bytes") }
        val documents = listOf(
            Document("d1", "s1", "u1", "Passport, Panos", DocumentKind.FILE, DocumentDetails("identity", listOf("travel", "id"), expiresDay = 20_500), fileName = "scan.pdf", addedByName = "Panos"),
            Document("d2", "s1", "u1", "Passport, Panos", DocumentKind.FILE, DocumentDetails("identity", fields = mapOf("number" to "AB1234567", "issued_by" to "Chania"), tasks = listOf(Task("Book", true), Task("Photos"))), fileName = "copy.pdf"),
            Document("d3", "s1", "u3", "School portal", DocumentKind.LINK, DocumentDetails("school", note = "Says \"hi\"\nTwice"), link = "https://school.example.com"),
            Document("d4", "s1", "u3", "Lost report", DocumentKind.FILE, DocumentDetails(), fileName = "report.pdf"),
        )
        val out = ByteArrayOutputStream()
        val progress = mutableListOf<Int>()

        val result = exportDocuments(family, documents, { if (it.id == "d4") null else passport.absolutePath }, out, progress::add)

        assertThat(result).isEqualTo(ExportResult(4, 1))
        assertThat(progress).containsExactly(1, 2, 3, 4).inOrder()
        val entries = mutableMapOf<String, String>()
        ZipInputStream(out.toByteArray().inputStream()).use { zip ->
            generateSequence { zip.nextEntry }.forEach { entries[it.name] = zip.readBytes().decodeToString() }
        }
        assertThat(entries.keys).containsExactly("files/Panos/Passport, Panos.pdf", "files/Panos/Passport, Panos (2).pdf", EXPORT_LIST)
        assertThat(entries["files/Panos/Passport, Panos.pdf"]).isEqualTo("pdf bytes")
        val lines = entries.getValue(EXPORT_LIST).removePrefix("\uFEFF").split("\r\n")
        assertThat(lines[0]).isEqualTo("Title,Owner,Category,Tags,Date,Valid until,Note,Fields,Tasks,Link,File,Added by")
        assertThat(lines[1]).isEqualTo("\"Passport, Panos\",Panos,identity,\"travel, id\",,2026-02-16,,,,,\"files/Panos/Passport, Panos.pdf\",Panos")
        assertThat(lines[2]).isEqualTo("\"Passport, Panos\",Panos,identity,,,,,number: AB1234567; issued_by: Chania,[x] Book; [ ] Photos,,\"files/Panos/Passport, Panos (2).pdf\",")
        // A note with quotes and a line break stays one cell; a link has no file; a file that could not be fetched is listed without one.
        assertThat(lines[3]).isEqualTo("School portal,Nikos,school,,,,\"Says \"\"hi\"\"\nTwice\",,,https://school.example.com,,")
        assertThat(lines[4]).isEqualTo("Lost report,Nikos,,,,,,,,,,")
    }
}
