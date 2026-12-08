package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.kokouliss.vaultanything.core.domain.model.Document
import com.kokouliss.vaultanything.core.domain.model.DocumentDetails
import com.kokouliss.vaultanything.core.domain.model.DocumentKind
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role as MemberRole
import com.kokouliss.vaultanything.core.domain.model.Space
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.FolderCard
import com.kokouliss.vaultanything.core.ui.component.categoryLabel
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.tabular
import ds.tokens.DsSpace
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** A document on the family's timeline: on the day it is about, or, without one, the day it was added. */
internal data class TimelineEntry(val document: Document, val day: LocalDate, val isAddedDay: Boolean)

/** [documents] newest first, a group per month. A document still being saved has no added day yet: it is [today]'s. */
internal fun timeline(documents: List<Document>, zone: ZoneId, today: LocalDate): List<Pair<YearMonth, List<TimelineEntry>>> =
    documents
        .map { document ->
            val about = document.details.dateDay
            when {
                about != null -> TimelineEntry(document, LocalDate.ofEpochDay(about), isAddedDay = false)
                document.createdAtMillis > 0 -> TimelineEntry(document, Instant.ofEpochMilli(document.createdAtMillis).atZone(zone).toLocalDate(), isAddedDay = true)
                else -> TimelineEntry(document, today, isAddedDay = true)
            }
        }
        .sortedWith(compareByDescending<TimelineEntry> { it.day }.thenBy { it.document.title.lowercase() })
        .groupBy { YearMonth.from(it.day) }
        .toList()

/** Everyone's documents the member may see, in one line by date, newest first. The member chips still pick whose. */
@Composable
internal fun Timeline(
    state: SpaceDetailUiState.Ready,
    onOpenDocument: (String) -> Unit,
    onShowMember: (String?) -> Unit,
    onUnlock: (ownerId: String) -> Unit,
) {
    val members = state.visibleMembers
    val names = members.associate { it.id to it.name }
    val shown = state.allDocuments.filter { state.filter.memberId == null || it.ownerId == state.filter.memberId }
    val months = remember(shown, state.today) { timeline(shown, ZoneId.systemDefault(), LocalDate.ofEpochDay(state.today)) }
    val locale = LocalConfiguration.current.locales[0]
    LazyColumn(
        Modifier.fillMaxSize(),
        // Bottom room so the last row is not hidden behind the floating button.
        contentPadding = PaddingValues(start = DsSpace.space16, end = DsSpace.space16, top = DsSpace.space8, bottom = DsSpace.space96),
        verticalArrangement = Arrangement.spacedBy(DsSpace.space8),
    ) {
        memberChips(state, onShowMember)
        lockedRow(state, names, onUnlock)
        if (months.isEmpty()) {
            item("nothing") {
                Text(
                    stringResource(R.string.feature_family_nothing_here),
                    Modifier.padding(vertical = DsSpace.space24),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        months.forEach { (month, entries) ->
            stickyHeader(key = month.toString()) { MonthHeader(month, locale) }
            items(entries, key = { it.document.id }) { entry ->
                TimelineRow(entry, names[entry.document.ownerId].takeIf { members.size > 1 }, locale, Modifier.animateItem()) {
                    onOpenDocument(entry.document.id)
                }
            }
        }
    }
}

/** The month over its documents. It stays at the top while they scroll under it. */
@Composable
private fun MonthHeader(month: YearMonth, locale: Locale) {
    Text(
        // The month on its own, as a calendar names it ("Δεκέμβριος", not "Δεκεμβρίου").
        month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)).replaceFirstChar { it.titlecase(locale) },
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = DsSpace.space8)
            .semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun TimelineRow(entry: TimelineEntry, ownerName: String?, locale: Locale, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val document = entry.document
    FolderCard(modifier.fillMaxWidth(), strapped = document.isLocked, onClick = onClick) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            // The day as a desk calendar shows it: the number, and the weekday under it.
            leadingContent = {
                Column(Modifier.widthIn(min = DsSpace.space40), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(entry.day.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge.tabular())
                    Text(
                        entry.day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            headlineContent = {
                Text(document.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = {
                val parts = listOfNotNull(
                    ownerName,
                    document.details.category.takeIf { it.isNotEmpty() }?.let { categoryLabel(it) },
                    // Without a day of its own, the document stands on the day it was added, and says so.
                    if (entry.isAddedDay) stringResource(R.string.feature_family_timeline_added) else null,
                )
                if (parts.isNotEmpty()) Text(parts.joinToString(" · "), maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            trailingContent = if (document.isLocked) {
                { AppIcon(AppIcons.Lock, stringResource(R.string.feature_family_locked), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                null
            },
        )
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun TimelinePreview() {
    val today = 20_430L // 9 December 2025
    VaultAnythingTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Timeline(
                state = SpaceDetailUiState.Ready(
                    space = Space(
                        id = "1",
                        name = "Our family",
                        ownerId = "u1",
                        inviteCode = "ABCD2345",
                        members = listOf(Member("u1", "Panos", MemberRole.ADULT), Member("u2", "Maria", MemberRole.ADULT), Member("u3", "Nikos")),
                        invitedEmails = emptyList(),
                    ),
                    currentUserId = "u1",
                    allDocuments = listOf(
                        Document("d1", "1", "u2", "Blood test", DocumentKind.FILE, DocumentDetails("health", dateDay = today - 3), isLocked = true),
                        Document("d2", "1", "u3", "School report", DocumentKind.IMAGE, DocumentDetails("school", dateDay = today - 7)),
                        Document("d3", "1", "u1", "Car service", DocumentKind.FILE, DocumentDetails("car"), createdAtMillis = (today - 20) * 86_400_000L),
                        Document("d4", "1", "u1", "Passport", DocumentKind.FILE, DocumentDetails("identity", dateDay = today - 45)),
                        Document("d5", "1", "u3", "Vaccination card", DocumentKind.IMAGE, DocumentDetails("health", dateDay = today - 52)),
                    ),
                    today = today,
                ),
                onOpenDocument = {},
                onShowMember = {},
                onUnlock = {},
            )
        }
    }
}
