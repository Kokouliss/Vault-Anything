package com.kokouliss.vaultanything.core.domain.model

import java.text.Normalizer
import kotlin.math.roundToInt

/**
 * The categories every space starts with, as the keys the database stores, so each phone shows
 * them in its own language. A family adds its own by name, and removes any of these.
 */
val DEFAULT_CATEGORIES = listOf("identity", "health", "home", "car", "school", "finance", "other")
const val MAX_CATEGORIES = 20
const val MAX_CATEGORY_LENGTH = 30

/**
 * What each built-in category asks for besides the title, as the keys the database stores, so each
 * phone shows them in its own language. A family changes any category's list, and gives its own
 * categories one. The date a document is about is asked of every document already.
 */
val DEFAULT_CATEGORY_FIELDS: Map<String, List<String>> = mapOf(
    "identity" to listOf("number", "issued_by"),
    "health" to listOf("doctor", "medication", "dose"),
    "home" to listOf("provider", "account_number"),
    "car" to listOf("plate", "insurer"),
    "school" to listOf("school", "grade"),
    "finance" to listOf("amount", "number", "payee"),
)
/**
 * The icon each built-in category shows, as a key the database stores; CATEGORY_ICONS in core/ui
 * draws them. A family picks any category's icon from that set; a category without one shows a folder.
 */
val DEFAULT_CATEGORY_ICONS: Map<String, String> = mapOf(
    "identity" to "badge",
    "health" to "health",
    "home" to "home",
    "car" to "car",
    "school" to "school",
    "finance" to "finance",
)
const val DEFAULT_CATEGORY_ICON = "folder"

/** The icon key of [category]: the family's pick, else the built-in one, else a folder. */
fun iconKeyOf(category: String, icons: Map<String, String>): String = icons[category] ?: DEFAULT_CATEGORY_ICONS[category] ?: DEFAULT_CATEGORY_ICON

const val MAX_FIELDS = 10
const val MAX_FIELD_LENGTH = 30
const val MAX_FIELD_VALUE_LENGTH = 100

/** What a document holds: a file of any kind, a picture, a web link, or nothing but its details. */
enum class DocumentKind(val key: String) {
    FILE("file"),
    IMAGE("image"),
    LINK("link"),
    NOTE("note");

    /** A file or a picture: something in Cloud Storage to download, open and send. */
    val hasFile: Boolean get() = this == FILE || this == IMAGE

    companion object {
        fun fromKey(key: String?): DocumentKind = entries.firstOrNull { it.key == key } ?: FILE
    }
}

/** What a file is, as far as a list needs to know to show it with the right icon. */
enum class FileType { PDF, PICTURE, WORD, SHEET, SLIDES, TEXT, OTHER }

private val EXTENSION_TYPES = mapOf(
    "pdf" to FileType.PDF,
    "doc" to FileType.WORD, "docx" to FileType.WORD, "odt" to FileType.WORD, "rtf" to FileType.WORD,
    "xls" to FileType.SHEET, "xlsx" to FileType.SHEET, "ods" to FileType.SHEET, "csv" to FileType.SHEET,
    "ppt" to FileType.SLIDES, "pptx" to FileType.SLIDES, "odp" to FileType.SLIDES,
    "txt" to FileType.TEXT, "md" to FileType.TEXT,
)

/** What a list can be narrowed to: the kinds and file types as a person sees them. */
enum class DocumentType { PDF, PICTURE, OFFICE, TEXT, OTHER, LINK, NOTE }

fun Document.isOf(type: DocumentType): Boolean = when (type) {
    DocumentType.LINK -> kind == DocumentKind.LINK
    DocumentType.NOTE -> kind == DocumentKind.NOTE
    DocumentType.PICTURE -> kind == DocumentKind.IMAGE || (kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) == FileType.PICTURE)
    DocumentType.PDF -> kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) == FileType.PDF
    DocumentType.OFFICE -> kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) in setOf(FileType.WORD, FileType.SHEET, FileType.SLIDES)
    DocumentType.TEXT -> kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) == FileType.TEXT
    DocumentType.OTHER -> kind == DocumentKind.FILE && fileTypeOf(mimeType, fileName) == FileType.OTHER
}

/** The type of a file from what the picker said it is, or from its name's extension when the type says nothing. */
fun fileTypeOf(mimeType: String?, fileName: String?): FileType {
    val mime = mimeType.orEmpty().lowercase()
    val byMime = when {
        mime == "application/pdf" -> FileType.PDF
        mime.startsWith("image/") -> FileType.PICTURE
        "opendocument.text" in mime || "word" in mime || mime.endsWith("/rtf") -> FileType.WORD
        "spreadsheet" in mime || "excel" in mime || mime == "text/csv" -> FileType.SHEET
        "presentation" in mime || "powerpoint" in mime -> FileType.SLIDES
        mime.startsWith("text/") -> FileType.TEXT
        else -> null
    }
    return byMime ?: EXTENSION_TYPES[fileName?.substringAfterLast('.', "")?.lowercase()] ?: FileType.OTHER
}

/** Scales [width] x [height] down so the longer side is at most [maxPx]. Never scales up. */
fun fitWithin(width: Int, height: Int, maxPx: Int): Pair<Int, Int> {
    val longest = maxOf(width, height)
    if (longest <= maxPx) return width to height
    val scale = maxPx.toFloat() / longest
    return (width * scale).roundToInt().coerceAtLeast(1) to (height * scale).roundToInt().coerceAtLeast(1)
}

/** JPEG bytes. Compared by content, so a document whose picture did not change is equal to itself. */
class ImageData(val bytes: ByteArray) {
    override fun equals(other: Any?): Boolean = other is ImageData && bytes.contentEquals(other.bytes)
    override fun hashCode(): Int = bytes.contentHashCode()
}

const val MAX_TITLE_LENGTH = 100
const val MAX_NOTE_LENGTH = 1000

/** The marks a document can carry, as a small colour flag on its sheet; MARK_COLORS in core/ui draws them. */
val MARKS = listOf("red", "orange", "gold", "green", "blue", "purple")
const val MAX_TAGS = 10
const val MAX_TAG_LENGTH = 30
const val MAX_LINK_LENGTH = 2000
/** How much of the words read off a scan is kept. Enough to find a paper by what it says. */
const val MAX_TEXT_LENGTH = 10_000

/** The largest file the app uploads. firebase/storage.rules refuses bigger ones as well. */
const val MAX_FILE_BYTES = 25L * 1024 * 1024

/** One thing to do about a document, ticked off when done. */
data class Task(val text: String, val isDone: Boolean = false)

const val MAX_TASKS = 20
const val MAX_TASK_LENGTH = 100

/** The details a person fills in besides the title and the file itself. */
data class DocumentDetails(
    /** One of the space's categories (see [Space.categories]), or empty for none. The main one: its fields are asked for. */
    val category: String = "",
    val tags: List<String> = emptyList(),
    /** The day it stops being valid, as days since 1970 in the phone's time zone. */
    val expiresDay: Long? = null,
    val note: String? = null,
    val isFavorite: Boolean = false,
    /** The day it is about, when that is not the day it was added: the examination, the signing. Days since 1970. */
    val dateDay: Long? = null,
    /** What its category asks for (see [Space.categoryFields]), by the field's name, as typed. Blank ones are left out. */
    val fields: Map<String, String> = emptyMap(),
    /** The other categories it is also under, after [category]. */
    val extraCategories: List<String> = emptyList(),
    /** Things to do about it, at most [MAX_TASKS], ticked off on its page. */
    val tasks: List<Task> = emptyList(),
    /** One of [MARKS], shown as a small colour flag on its sheet, or none. */
    val mark: String? = null,
) {
    /** Every category it is under, the main one first. */
    val allCategories: List<String> get() = listOfNotNull(category.takeIf { it.isNotEmpty() }) + extraCategories

    fun has(category: String): Boolean = category in allCategories
}

/** One document of one member of a space. */
data class Document(
    val id: String,
    val spaceId: String,
    /** The member it belongs to, which decides who may see it. */
    val ownerId: String,
    val title: String,
    val kind: DocumentKind,
    val details: DocumentDetails,
    /** For a [DocumentKind.LINK]. */
    val link: String? = null,
    /** For a file or an image: the name it was picked with, its type, and its size once uploaded. */
    val fileName: String? = null,
    val mimeType: String? = null,
    val sizeBytes: Long? = null,
    /** How many pages a PDF has, counted on the phone when the file came in; 1 for a picture; nothing for other files. */
    val pageCount: Int? = null,
    /** False while the file is still on its way to the server. */
    val isUploaded: Boolean = true,
    /** A small picture of the first page, for pictures and PDFs. */
    val thumbnail: ImageData? = null,
    /** The words read off a picture or a PDF on the phone, for search. Nothing for a link or a file without words. */
    val text: String? = null,
    /** Behind the owner's PIN: hidden from the list, and from other adults, until it is given. */
    val isLocked: Boolean = false,
    val addedByName: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    /** Written on this phone and not on the server yet. */
    val isPending: Boolean = false,
) {
    val isFavorite: Boolean get() = details.isFavorite

    /** Days until it expires, negative once it has, or null for a document without a date. */
    fun daysLeft(today: Long): Long? = details.expiresDay?.let { it - today }
}

/** How soon "expiring soon" is: three months, like the warning on a passport renewal. */
const val EXPIRY_WARNING_DAYS = 90L

/** The orders a list offers: the newest change on top, the oldest, or the title either way. */
enum class DocumentSort { NEWEST, OLDEST, NAME, NAME_DESC }

/** The documents as a list shows them: favorites first, then in the order picked, the newest change on top unless told otherwise. */
fun List<Document>.sortedForDisplay(sort: DocumentSort = DocumentSort.NEWEST): List<Document> {
    val order: Comparator<Document> = when (sort) {
        DocumentSort.NEWEST -> compareByDescending { it.updatedAtMillis }
        DocumentSort.OLDEST -> compareBy { it.updatedAtMillis }
        DocumentSort.NAME -> compareBy { it.title.folded() }
        DocumentSort.NAME_DESC -> compareByDescending { it.title.folded() }
    }
    return sortedWith(compareByDescending<Document> { it.isFavorite }.then(order))
}

/** The documents that expire within [EXPIRY_WARNING_DAYS] of [today], or already have, soonest first. */
fun List<Document>.expiringSoon(today: Long): List<Document> =
    filter { (it.daysLeft(today) ?: Long.MAX_VALUE) <= EXPIRY_WARNING_DAYS }.sortedBy { it.details.expiresDay }

private val ACCENTS = Regex("\\p{Mn}+")

/**
 * The text as search and tags compare it: no accents, no capitals and one kind of sigma, so
 * "Ασφάλεια", "ασφαλεια" and "ΑΣΦΑΛΕΙΑ" are the same word.
 */
fun String.folded(): String =
    ACCENTS.replace(Normalizer.normalize(this, Normalizer.Form.NFD), "").lowercase().replace('ς', 'σ')

/** The tags typed as one line, separated by commas: trimmed, cut to size, no empty ones and no repeats. */
fun parseTags(input: String): List<String> = input.split(',', '\n')
    .map { it.trim().take(MAX_TAG_LENGTH) }
    .filter { it.isNotEmpty() }
    .distinctBy { it.folded() }
    .take(MAX_TAGS)

/**
 * True when [query] is found in the title, the tags, the note, the fields, the categories (by the name
 * stored: a family's own as typed, a built-in one by its key), the file name or the words read off it,
 * accents and case aside.
 */
fun Document.matches(query: String): Boolean {
    val needle = query.folded().trim()
    if (needle.isEmpty()) return true
    return sequenceOf(
        title, details.note.orEmpty(), fileName.orEmpty(), details.tags.joinToString(" "),
        details.fields.values.joinToString(" "), details.allCategories.joinToString(" "), text.orEmpty(),
    ).any { needle in it.folded() }
}

private val WEB_SCHEME = Regex("^[A-Za-z][A-Za-z0-9+.-]*://")
// The host has no ":" or "@", so "mailto:a@b.com" is not read as a web page. A port may follow it.
private val WEB_LINK = Regex("^https?://[^\\s/?#:@]+\\.[^\\s/?#:@]+(?::\\d+)?(?:[/?#]\\S*)?$")

/** The link as the app opens and stores it: "example.com/page" becomes https, anything that is not a web page is null. */
fun normalizeLink(input: String): String? {
    val text = input.trim()
    val scheme = WEB_SCHEME.find(text)?.value
    val link = if (scheme == null) "https://$text" else scheme.lowercase() + text.removePrefix(scheme)
    return link.takeIf { it.length <= MAX_LINK_LENGTH && WEB_LINK.matches(it) }
}
