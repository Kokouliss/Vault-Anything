package com.kokouliss.vaultanything.core.domain.model

/**
 * What a member may see. Adults see every document in the space; a child sees only their own.
 * [key] is what the database stores and firebase/firestore.rules checks.
 */
enum class Role(val key: String) {
    ADULT("adult"),
    CHILD("child");

    companion object {
        fun fromKey(key: String?): Role? = entries.firstOrNull { it.key == key }
    }
}

/** A family: the people who share a space. */
data class Space(
    val id: String,
    val name: String,
    val ownerId: String,
    /** Anyone who has this code can join, as a child until an adult says otherwise. The owner can reset it. */
    val inviteCode: String,
    val members: List<Member>,
    /** Lower-case email addresses that were invited but have not joined yet. */
    val invitedEmails: List<String>,
    /** What documents are kept under, in the family's order. The adults edit it; a document keeps its category even when removed here. */
    val categories: List<String> = DEFAULT_CATEGORIES,
    /**
     * What a document of each category asks for, by category: at most [MAX_FIELDS] names of up to
     * [MAX_FIELD_LENGTH] characters, built-in keys or the family's own words. The adults edit it.
     */
    val categoryFields: Map<String, List<String>> = DEFAULT_CATEGORY_FIELDS,
    /**
     * Categories switched off by the adults: no chip on the space page, and their documents stay
     * out of the list until searched for. They are still [categories], so a document can keep one.
     */
    val hiddenCategories: List<String> = emptyList(),
    /**
     * Which category sits under which, child to parent, one level deep: "dentist" under "health".
     * A parent's chip covers its children's documents. The adults edit it.
     */
    val categoryParents: Map<String, String> = emptyMap(),
    /** The icon of each category, by the keys of DEFAULT_CATEGORY_ICONS; absent means the built-in one. The adults edit it. */
    val categoryIcons: Map<String, String> = emptyMap(),
) {
    fun member(id: String): Member? = members.firstOrNull { it.id == id }

    /** The categories the space page offers as chips. */
    val shownCategories: List<String> get() = categories.filter { it !in hiddenCategories }

    fun parentOf(category: String): String? = categoryParents[category]

    fun iconOf(category: String): String = iconKeyOf(category, categoryIcons)

    fun childrenOf(parent: String): List<String> = categories.filter { categoryParents[it] == parent }

    /** Whether [category] is [under], or sits under it. */
    fun isUnder(category: String, under: String): Boolean = category == under || categoryParents[category] == under

    /** The fields a document of [category] asks for: its own, or its parent's when it has none of its own. */
    fun fieldsOf(category: String): List<String> = categoryFields[category] ?: categoryParents[category]?.let { categoryFields[it] }.orEmpty()

    fun isAdult(userId: String): Boolean = member(userId)?.role == Role.ADULT

    /** Whose documents [userId] may open: everyone's for an adult, their own for a child. The same rule as the server's. */
    fun visibleMembers(userId: String): List<Member> =
        if (isAdult(userId)) members else members.filter { it.id == userId }

    /**
     * Whether [userId] may add, change or delete documents that belong to [ownerId]: their own, and a
     * child's when they are an adult. An adult's documents are theirs alone to change.
     */
    fun canManageDocumentsOf(userId: String, ownerId: String): Boolean =
        userId == ownerId || (isAdult(userId) && member(ownerId)?.role == Role.CHILD)
}

/** How many years old a child is when comeOfAge in firebase/functions makes them an adult. */
const val ADULT_AGE = 18

data class Member(
    val id: String,
    val name: String,
    val role: Role = Role.CHILD,
    /** Days since 1 January 1970, set by an adult. A child becomes an adult on their [ADULT_AGE]th birthday. */
    val birthDay: Long? = null,
    /**
     * The colour this person picked for themselves, as `#rrggbb` in lower case ([HEX_COLOR]), or null
     * for the app's own. Their phone takes it as its accent; the family sees it on their documents.
     */
    val color: String? = null,
)

/** The one way a colour is written: `#` and six lower-case hex digits. firebase/firestore.rules checks the same. */
val HEX_COLOR = Regex("#[0-9a-f]{6}")

/** Outcome of trying to join a space with an invite code. */
enum class JoinResult { Joined, AlreadyMember, InvalidCode, Unavailable }
