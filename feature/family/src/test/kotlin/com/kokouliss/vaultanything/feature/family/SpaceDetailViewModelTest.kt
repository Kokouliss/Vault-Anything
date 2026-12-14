package com.kokouliss.vaultanything.feature.family

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role
import com.kokouliss.vaultanything.core.domain.model.Share
import com.kokouliss.vaultanything.core.domain.model.DEFAULT_CATEGORIES
import com.kokouliss.vaultanything.core.domain.model.DocumentSort
import com.kokouliss.vaultanything.core.domain.model.DocumentType
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.domain.model.User
import com.kokouliss.vaultanything.core.domain.repository.AddResult
import com.kokouliss.vaultanything.core.domain.repository.DocumentRepository
import com.kokouliss.vaultanything.core.domain.repository.PinResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class SpaceDetailViewModelTest {

    private val family = Space(
        "s1", "Family", "u1", "ABCD2345",
        listOf(Member("u1", "Panos", Role.ADULT), Member("u3", "Nikos")),
        emptyList(),
    )
    private val today = 20_000L
    private val passport = Document("d1", "s1", "u1", "Passport", DocumentKind.FILE, DocumentDetails("identity", expiresDay = today + 30))
    private val report = Document("d2", "s1", "u3", "School report", DocumentKind.IMAGE, DocumentDetails("school", isFavorite = true))
    private val spaces = FakeSpaceRepository(family)
    private val documents = FakeDocumentRepository(listOf(passport, report))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private val locks = FakeLockRepository(hasPin = true)

    private fun viewModel(user: User) = SpaceDetailViewModel(SpaceDetailKey("s1"), spaces, documents, FakeAuthRepository(user), locks)

    @Test
    fun `an adult sees everyone's documents, a child only their own`() = runTest {
        viewModel(User("u1", "Panos", null)).uiState.test {
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.allDocuments).containsExactly(passport, report)
            assertThat(state.visibleMembers.map { it.id }).containsExactly("u1", "u3")
            assertThat(documents.lastQuery).isEqualTo("u1" to true)
        }
        viewModel(User("u3", "Nikos", null)).uiState.test {
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.allDocuments).containsExactly(report)
            assertThat(state.visibleMembers.map { it.id }).containsExactly("u3")
            assertThat(documents.lastQuery).isEqualTo("u3" to false)
        }
    }

    @Test
    fun `filters narrow the list and favorites come first`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(report, passport).inOrder()

            viewModel.showMember("u3")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(report)

            viewModel.showMember(null)
            viewModel.showCategory("identity")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(passport)

            viewModel.showFavorites()
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.documents).containsExactly(report)
            assertThat(state.filter.category).isNull()
        }
    }

    @Test
    fun `a category switched off keeps its documents out of the list until searched for`() = runTest {
        spaces.spaces.value = listOf(family.copy(hiddenCategories = listOf("school")))
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.documents).containsExactly(passport)
            assertThat(state.space.shownCategories).doesNotContain("school")

            viewModel.showCategory("school")
            assertThat((viewModel.uiState.value as SpaceDetailUiState.Ready).filter.category).isNull()

            viewModel.search("report")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(report)
        }
    }

    @Test
    fun `a document under two categories shows under both chips, and is put away only when both are off`() = runTest {
        documents.documents.value = listOf(passport, report.copy(details = report.details.copy(extraCategories = listOf("health"))))
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).chipCategories).containsExactly("identity", "health", "school").inOrder()

            viewModel.showCategory("health")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2")

            viewModel.showCategory(null)
            spaces.spaces.value = listOf(family.copy(hiddenCategories = listOf("school")))
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2", "d1").inOrder()

            spaces.spaces.value = listOf(family.copy(hiddenCategories = listOf("school", "health")))
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(passport)
        }
    }

    @Test
    fun `a category's documents group by one of its fields, numbers in order, those without it last`() = runTest {
        documents.documents.value = listOf(
            Document("b1", "s1", "u1", "Electricity", DocumentKind.FILE, DocumentDetails("finance", fields = mapOf("amount" to "120"))),
            Document("b2", "s1", "u1", "Water", DocumentKind.FILE, DocumentDetails("finance", fields = mapOf("amount" to "95"))),
            Document("b3", "s1", "u1", "Internet", DocumentKind.FILE, DocumentDetails("finance")),
        )
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            viewModel.showCategory("finance")
            val plain = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(plain.groupFields).containsExactly("amount", "number", "payee").inOrder()
            assertThat(plain.groups).isNull()

            viewModel.groupBy("amount")
            val grouped = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(grouped.groups!!.map { it.value }).containsExactly("95", "120", null).inOrder()
            assertThat(grouped.groups!!.last().documents.map { it.id }).containsExactly("b3")

            viewModel.setGroupDescending(true)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).groups!!.map { it.value }).containsExactly("120", "95", null).inOrder()

            // Another category asks for other fields: the grouping goes.
            viewModel.showCategory("identity")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).filter.groupBy).isNull()
        }
    }

    @Test
    fun `a parent's chip covers its children, and a second row narrows to one child`() = runTest {
        spaces.spaces.value = listOf(family.copy(categories = DEFAULT_CATEGORIES + "dentist", categoryParents = mapOf("dentist" to "health")))
        documents.documents.value = listOf(
            passport,
            Document("h1", "s1", "u1", "Blood test", DocumentKind.FILE, DocumentDetails("health")),
            Document("h2", "s1", "u1", "Filling", DocumentKind.FILE, DocumentDetails("dentist")),
        )
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            val top = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(top.chipCategories).containsExactly("identity", "health").inOrder()
            assertThat(top.childChips).isEmpty()

            viewModel.showCategory("health")
            val health = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(health.documents.map { it.id }).containsExactly("h1", "h2")
            assertThat(health.childChips).containsExactly("dentist")

            viewModel.showCategory("dentist")
            val dentist = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(dentist.documents.map { it.id }).containsExactly("h2")
            assertThat(dentist.chosenParent).isEqualTo("health")
            // A child without fields of its own asks for its parent's.
            assertThat(dentist.groupFields).containsExactly("doctor", "medication", "dose").inOrder()
        }
    }

    @Test
    fun `a selection is deleted, but only what this member may delete`() = runTest {
        val child = viewModel(User("u3", "Nikos", null))
        child.uiState.test {
            val ready = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(ready.canDelete("d2")).isTrue()
            assertThat(ready.canDelete("d1")).isFalse()
        }
        val adult = viewModel(User("u1", "Panos", null))
        adult.uiState.test {
            expectMostRecentItem()
            adult.deleteDocuments(setOf("d1", "d2", "nope"))
        }
        assertThat(documents.deleted).containsExactly("d1", "d2")
    }

    @Test
    fun `a selection is shared as the files this phone can fetch, and the rest are counted`() = runTest {
        documents.onPhone += "d2"
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            expectMostRecentItem()
            val fetched = viewModel.fetchFiles(setOf("d1", "d2", "nope"))
            assertThat(fetched.paths).containsExactly("/files/d2")
            assertThat(fetched.missing).isEqualTo(1)
        }
    }

    @Test
    fun `the list narrows to one kind of document, from the kinds this member has`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).types).containsExactly(DocumentType.PICTURE, DocumentType.OTHER).inOrder()
            viewModel.showType(DocumentType.PICTURE)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(report)
            viewModel.showType(null)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).hasSize(2)
        }
    }

    @Test
    fun `the list sorts by name or by age, favourites still first`() = runTest {
        val insurance = Document("d3", "s1", "u1", "Car insurance", DocumentKind.FILE, DocumentDetails("car"), updatedAtMillis = 5)
        documents.documents.value = listOf(passport, report, insurance)
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2", "d3", "d1").inOrder()
            viewModel.sortBy(DocumentSort.NAME)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2", "d3", "d1").inOrder()
            viewModel.sortBy(DocumentSort.NAME_DESC)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2", "d1", "d3").inOrder()
            viewModel.sortBy(DocumentSort.OLDEST)
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents.map { it.id }).containsExactly("d2", "d1", "d3").inOrder()
        }
    }

    @Test
    fun `only the categories in use are offered as chips, and an emptied one takes its filter with it`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).chipCategories).containsExactly("identity", "school").inOrder()

            viewModel.showCategory("school")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(report)

            documents.documents.value = listOf(passport)
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.chipCategories).containsExactly("identity")
            assertThat(state.filter.category).isNull()
            assertThat(state.documents).containsExactly(passport)
        }
    }

    @Test
    fun `a category taken off the list takes its filter with it`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            viewModel.showCategory("identity")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(passport)

            spaces.spaces.value = listOf(family.copy(categories = listOf("health")))
            val state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.filter.category).isNull()
            assertThat(state.documents).containsExactly(report, passport).inOrder()
        }
    }

    @Test
    fun `documents that run out soon are listed whatever the filter`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            viewModel.showFavorites()
            val state = (expectMostRecentItem() as SpaceDetailUiState.Ready).copy(today = today)
            assertThat(state.expiring).containsExactly(passport)
            assertThat(state.addFor).isEqualTo("u1")
        }
    }

    @Test
    fun `search narrows the list by title, case aside, and says when nothing matches`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            viewModel.search("PASS")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).containsExactly(passport)
            viewModel.search("nothing like this")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).documents).isEmpty()
        }
    }

    @Test
    fun `locked documents wait behind their owner's PIN`() = runTest {
        val diary = report.copy(id = "d3", title = "Diary", isLocked = true)
        val secret = passport.copy(id = "d4", title = "Test result", isLocked = true)
        documents.documents.value = listOf(passport, report, diary, secret)
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            var state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.allDocuments).containsExactly(passport, report)
            assertThat(state.lockedOwnCount).isEqualTo(1)
            assertThat(state.ownLockedHidden).isTrue()

            assertThat(viewModel.unlock("u1", "0000")).isEqualTo(PinResult.Wrong)
            assertThat(viewModel.unlock("u1", "1234")).isEqualTo(PinResult.Ok)
            state = expectMostRecentItem() as SpaceDetailUiState.Ready
            assertThat(state.allDocuments).containsExactly(passport, report, secret)
            assertThat(state.ownLockedHidden).isFalse()

            viewModel.unlock("u3", "1234")
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).allDocuments).containsExactly(passport, report, secret, diary)
        }
    }

    @Test
    fun `a member who left takes their filter with them`() = runTest {
        val viewModel = viewModel(User("u1", "Panos", null))
        viewModel.uiState.test {
            viewModel.showMember("u3")
            spaces.spaces.value = listOf(family.copy(members = listOf(Member("u1", "Panos", Role.ADULT))))
            assertThat((expectMostRecentItem() as SpaceDetailUiState.Ready).filter.memberId).isNull()
        }
    }
}

private class FakeDocumentRepository(all: List<Document>) : DocumentRepository {
    val documents = MutableStateFlow(all)
    var lastQuery: Pair<String, Boolean>? = null

    override fun observeDocuments(spaceId: String, userId: String, isAdult: Boolean): Flow<List<Document>> {
        lastQuery = userId to isAdult
        return documents.map { all -> if (isAdult) all else all.filter { it.ownerId == userId } }
    }

    override fun observeLockedDocuments(spaceId: String, ownerId: String): Flow<List<Document>> =
        documents.map { all -> all.filter { it.ownerId == ownerId && it.isLocked } }

    override fun observeDocument(spaceId: String, documentId: String): Flow<Document?> =
        documents.map { all -> all.firstOrNull { it.id == documentId } }

    override suspend fun addLink(spaceId: String, ownerId: String, title: String, link: String, details: DocumentDetails) = "new"
    override suspend fun addNote(spaceId: String, ownerId: String, title: String, details: DocumentDetails) = "new"
    override suspend fun addFile(spaceId: String, ownerId: String, title: String, sourceUri: String, details: DocumentDetails): AddResult = AddResult.Added("new")
    override suspend fun replaceFile(document: Document, sourceUri: String): AddResult = AddResult.Added(document.id)

    override suspend fun update(spaceId: String, documentId: String, title: String, details: DocumentDetails) = Unit
    override suspend fun setFavorite(spaceId: String, documentId: String, favorite: Boolean) = Unit
    override suspend fun setLocked(document: Document, locked: Boolean) = Unit
    override suspend fun suggestTitle(sourceUri: String): String? = null
    val deleted = mutableListOf<String>()
    override suspend fun delete(document: Document) {
        deleted += document.id
    }
    override suspend fun move(document: Document, toSpaceId: String): Boolean = true
    /** The documents whose file this phone can fetch, by id. */
    val onPhone = mutableSetOf<String>()
    override suspend fun fetchFile(document: Document): String? = if (document.id in onPhone) "/files/${document.id}" else null
    override fun observeShares(document: Document): Flow<List<Share>> = MutableStateFlow(emptyList())
    override suspend fun share(document: Document, hours: Int): Share? = null
    override suspend fun unshare(shareId: String) = true
    override suspend fun isKept(document: Document) = false
    override suspend fun setKept(document: Document, kept: Boolean) = true
    override suspend fun forgetFiles() = Unit
    override suspend fun refreshThumbnail(document: Document) = true
}
