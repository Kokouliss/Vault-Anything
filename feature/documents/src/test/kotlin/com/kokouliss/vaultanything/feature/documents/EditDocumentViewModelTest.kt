package com.kokouliss.vaultanything.feature.documents

import com.google.common.truth.Truth.assertThat
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.User
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class EditDocumentViewModelTest {

    private val family = Space(
        "s1", "Family", "u1", "ABCD2345",
        listOf(Member("u1", "Panos", Role.ADULT), Member("u2", "Maria", Role.ADULT), Member("u3", "Nikos")),
        emptyList(),
    )
    private val spaces = FakeSpaceRepository(family)
    private val documents = FakeDocumentRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(key: EditDocumentKey, user: User = User("u1", "Panos", "panos@example.com")) =
        EditDocumentViewModel(key, documents, spaces, FakeAuthRepository(user))

    @Test
    fun `an adult may add for anyone in the family, a child only for themselves`() = runTest {
        val adult = viewModel(EditDocumentKey("s1", ownerId = "u3"))
        assertThat(adult.uiState.value.owners.map { it.id }).containsExactly("u1", "u2", "u3")
        assertThat(adult.uiState.value.ownerId).isEqualTo("u3")

        val child = viewModel(EditDocumentKey("s1", ownerId = "u1"), User("u3", "Nikos", null))
        assertThat(child.uiState.value.owners.map { it.id }).containsExactly("u3")
        // The child asked for Panos's documents; the space says no, so it is their own.
        assertThat(child.uiState.value.ownerId).isEqualTo("u3")
    }

    @Test
    fun `nothing is saved without a title and an attachment`() = runTest {
        val viewModel = viewModel(EditDocumentKey("s1"))
        assertThat(viewModel.uiState.value.canSave).isFalse()

        viewModel.setTitle("Passport")
        assertThat(viewModel.uiState.value.canSave).isFalse()

        viewModel.setLink("not a link")
        assertThat(viewModel.uiState.value.linkError).isTrue()
        assertThat(viewModel.uiState.value.canSave).isFalse()

        viewModel.setLink("gov.gr/passport")
        assertThat(viewModel.uiState.value.canSave).isTrue()
    }

    @Test
    fun `a picked file names the document and is saved with its details`() = runTest {
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setFile("content://files/1", "Car insurance 2026.pdf")
        viewModel.toggleCategory("car")
        viewModel.setTags("insurance, car,insurance")
        viewModel.setExpiresDay(20_500)
        viewModel.setDateDay(20_100)
        viewModel.setNote("  Renew in June  ")
        viewModel.setFavorite(true)

        assertThat(viewModel.uiState.value.title).isEqualTo("Car insurance 2026")
        assertThat(viewModel.uiState.value.categories).isEqualTo(DEFAULT_CATEGORIES)
        viewModel.save()

        assertThat(viewModel.uiState.value.savedId).isEqualTo("new")
        val saved = documents.added.single()
        assertThat(saved.ownerId).isEqualTo("u1")
        assertThat(saved.details).isEqualTo(DocumentDetails("car", listOf("insurance", "car"), 20_500, "Renew in June", true, 20_100))
    }

    @Test
    fun `several picked files are saved as one document each, with the details shared`() = runTest {
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setFiles(listOf("content://files/1" to "bill-march.pdf", "content://files/2" to "bill-april.pdf", "content://files/3" to "IMG_1.jpg"))
        viewModel.setFileTitle(0, "Bill, March")
        viewModel.removeFile(2)
        viewModel.toggleCategory("finance")
        assertThat(viewModel.uiState.value.canSave).isTrue()

        viewModel.save()

        assertThat(viewModel.uiState.value.savedId).isEqualTo("new")
        assertThat(documents.added.map { it.title }).containsExactly("Bill, March", "bill-april").inOrder()
        assertThat(documents.added.map { it.details.category }).containsExactly("finance", "finance")
    }

    @Test
    fun `a second category goes along after the main one, and dropping the main one promotes it`() = runTest {
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.toggleCategory("finance")
        viewModel.setField("amount", "120")
        viewModel.toggleCategory("home")
        assertThat(viewModel.uiState.value.category).isEqualTo("finance")
        assertThat(viewModel.uiState.value.extraCategories).containsExactly("home")
        assertThat(viewModel.uiState.value.fields).containsExactly("amount", "120")

        // Finance goes: Home is the main one now, and what Finance asked for goes with it.
        viewModel.toggleCategory("finance")
        assertThat(viewModel.uiState.value.category).isEqualTo("home")
        assertThat(viewModel.uiState.value.extraCategories).isEmpty()
        assertThat(viewModel.uiState.value.fields).isEmpty()
    }

    @Test
    fun `a link is stored normalized`() = runTest {
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setTitle("Tax portal")
        viewModel.setLink("  myaade.gov.gr ")
        viewModel.save()

        assertThat(documents.added.single().link).isEqualTo("https://myaade.gov.gr")
    }

    @Test
    fun `a file that is too large is reported and can be picked again`() = runTest {
        documents.addFileResult = AddResult.TooLarge
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setFile("content://files/big", "video.mp4")
        viewModel.save()

        val state = viewModel.uiState.value
        assertThat(state.error).isEqualTo(SaveError.TooLarge)
        assertThat(state.attachment).isNull()
        assertThat(state.savedId).isNull()
        assertThat(state.isSaving).isFalse()
    }

    @Test
    fun `a file over the limit is saved as the smaller copy when one can be made`() = runTest {
        documents.addFileResult = AddResult.TooLarge
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setFile("content://files/big", "Report.pdf")
        var asked: Pair<String, String>? = null
        viewModel.save(shrink = { uri, name ->
            asked = uri to name
            documents.addFileResult = AddResult.Added("new")
            "file:///cache/shrunk/Report.pdf"
        })

        assertThat(asked).isEqualTo("content://files/big" to "Report.pdf")
        assertThat(documents.added.single().fileName).isEqualTo("file:///cache/shrunk/Report.pdf")
        assertThat(viewModel.uiState.value.savedId).isEqualTo("new")
        assertThat(viewModel.uiState.value.isShrinking).isFalse()
    }

    @Test
    fun `a file that cannot be made smaller is still reported as too large`() = runTest {
        documents.addFileResult = AddResult.TooLarge
        val viewModel = viewModel(EditDocumentKey("s1"))
        viewModel.setFile("content://files/big", "video.mp4")
        viewModel.save(shrink = { _, _ -> null })

        assertThat(viewModel.uiState.value.error).isEqualTo(SaveError.TooLarge)
        assertThat(viewModel.uiState.value.isShrinking).isFalse()
        assertThat(documents.added).isEmpty()
    }

    @Test
    fun `shared text becomes a link when it looks like one and a title otherwise`() = runTest {
        val link = viewModel(EditDocumentKey("s1", sharedText = "https://example.com/bill"))
        assertThat(link.uiState.value.attachment).isEqualTo(Attachment.Link("https://example.com/bill"))
        assertThat(link.uiState.value.title).isEmpty()

        val text = viewModel(EditDocumentKey("s1", sharedText = "Dentist receipt"))
        assertThat(text.uiState.value.attachment).isNull()
        assertThat(text.uiState.value.title).isEqualTo("Dentist receipt")
    }

    @Test
    fun `editing loads the document and writes only its details`() = runTest {
        documents.documents.value = listOf(
            Document(
                "d1", "s1", "u3", "School report", DocumentKind.FILE,
                DocumentDetails("school", listOf("2026")), fileName = "report.pdf",
            ),
        )
        val viewModel = viewModel(EditDocumentKey("s1", documentId = "d1"))

        val loaded = viewModel.uiState.value
        assertThat(loaded.isNew).isFalse()
        assertThat(loaded.title).isEqualTo("School report")
        assertThat(loaded.existingFileName).isEqualTo("report.pdf")
        assertThat(loaded.tags).isEqualTo("2026")
        assertThat(loaded.canSave).isTrue()

        viewModel.setTitle("School report 2026")
        viewModel.save()

        assertThat(documents.updated.single().first).isEqualTo("d1")
        assertThat(documents.added).isEmpty()
        assertThat(viewModel.uiState.value.savedId).isEqualTo("d1")
    }
}
