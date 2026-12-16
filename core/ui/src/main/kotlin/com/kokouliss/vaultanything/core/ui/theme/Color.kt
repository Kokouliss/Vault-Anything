package com.kokouliss.vaultanything.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

// A family's document box: the paper of the AnyKind palette under white cards, the ink of the logos
// for writing, the mauve of the Vault piece for actions and its tint for notes, manila folders
// (surfaceVariant and secondaryContainer) for the documents, and the red of a stamp (tertiary).
// Chosen by hand with Panos. ColorContrastTest keeps every text pair at 4.5:1 or more.
val LightColors = lightColorScheme(
    primary = Color(0xFFA8556B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2DCE2),
    onPrimaryContainer = Color(0xFF5A2535),
    secondary = Color(0xFF6B5536),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E9D2),
    onSecondaryContainer = Color(0xFF171A21),
    tertiary = Color(0xFFB4472E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8D9D0),
    onTertiaryContainer = Color(0xFF4A1507),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF7F7FA),
    onBackground = Color(0xFF171A21),
    surface = Color(0xFFF7F7FA),
    onSurface = Color(0xFF171A21),
    surfaceVariant = Color(0xFFF3E9D2),
    onSurfaceVariant = Color(0xFF4A4650),
    outline = Color(0xFF6B6670),
    outlineVariant = Color(0xFFCFCAD4),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2C3039),
    inverseOnSurface = Color(0xFFF2EFF3),
    inversePrimary = Color(0xFFE39DB2),
    surfaceDim = Color(0xFFDEDCE3),
    surfaceBright = Color(0xFFFFFFFF),
    // Cards, sheets and the inside of an open box are white, so they stand out from the paper under them.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEFEEF3),
    surfaceContainerHigh = Color(0xFFE9E7EE),
    surfaceContainerHighest = Color(0xFFE3E1E8),
    primaryFixed = Color(0xFFF2DCE2),
    primaryFixedDim = Color(0xFFE6C3CD),
    onPrimaryFixed = Color(0xFF3B1420),
    onPrimaryFixedVariant = Color(0xFF5A2535),
    secondaryFixed = Color(0xFFF3E9D2),
    secondaryFixedDim = Color(0xFFE6D6B3),
    onSecondaryFixed = Color(0xFF241B0A),
    onSecondaryFixedVariant = Color(0xFF4A3C22),
    tertiaryFixed = Color(0xFFF8D9D0),
    tertiaryFixedDim = Color(0xFFF0907A),
    onTertiaryFixed = Color(0xFF4A1507),
    onTertiaryFixedVariant = Color(0xFF7A2E1A),
)

// The same box at night: the ink of the AnyKind logos as the table, bright writing, the mauve
// lightened so it reads on the ink, and the folders a shade above the table.
val DarkColors = darkColorScheme(
    primary = Color(0xFFE39DB2),
    onPrimary = Color(0xFF171A21),
    primaryContainer = Color(0xFF4A2A35),
    onPrimaryContainer = Color(0xFFF6D6DF),
    secondary = Color(0xFFD9BE94),
    onSecondary = Color(0xFF2E2415),
    secondaryContainer = Color(0xFF3F3324),
    onSecondaryContainer = Color(0xFFF2E6CF),
    tertiary = Color(0xFFF0907A),
    onTertiary = Color(0xFF4A1507),
    tertiaryContainer = Color(0xFF7A2E1A),
    onTertiaryContainer = Color(0xFFFBD9D0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF171A21),
    onBackground = Color(0xFFF2EFF3),
    surface = Color(0xFF171A21),
    onSurface = Color(0xFFF2EFF3),
    surfaceVariant = Color(0xFF2C3039),
    onSurfaceVariant = Color(0xFFC3BEC8),
    outline = Color(0xFF9B95A2),
    outlineVariant = Color(0xFF4A4650),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFF2EFF3),
    inverseOnSurface = Color(0xFF2C3039),
    inversePrimary = Color(0xFFA8556B),
    surfaceDim = Color(0xFF171A21),
    surfaceBright = Color(0xFF3A3E48),
    surfaceContainerLowest = Color(0xFF101216),
    surfaceContainerLow = Color(0xFF23262F),
    surfaceContainer = Color(0xFF282C35),
    surfaceContainerHigh = Color(0xFF2C3039),
    surfaceContainerHighest = Color(0xFF363A44),
    primaryFixed = Color(0xFFF2DCE2),
    primaryFixedDim = Color(0xFFE6C3CD),
    onPrimaryFixed = Color(0xFF3B1420),
    onPrimaryFixedVariant = Color(0xFF5A2535),
    secondaryFixed = Color(0xFFF3E9D2),
    secondaryFixedDim = Color(0xFFE6D6B3),
    onSecondaryFixed = Color(0xFF241B0A),
    onSecondaryFixedVariant = Color(0xFF4A3C22),
    tertiaryFixed = Color(0xFFF8D9D0),
    tertiaryFixedDim = Color(0xFFF0907A),
    onTertiaryFixed = Color(0xFF4A1507),
    onTertiaryFixedVariant = Color(0xFF7A2E1A),
)

// The pressboard of a family's folder: its cover, and from it the face the light falls on, the face
// turned from it, and its cut edge. Nothing is written on the board: its words sit on white stickers.
// Darker at night, so it still sits on the table.
internal val DayPressboard = Pressboard(cover = Color(0xFF7A3347))
internal val NightPressboard = Pressboard(cover = Color(0xFF6A3446))

// How much white or black goes into the cover for its lit face, its shaded face and its cut edge.
private const val BOARD_LIT = 0.10f
private const val BOARD_SHADED = 0.14f
private const val BOARD_EDGE = 0.32f

/** The colours of a folder's pressboard, all from its [cover]. */
data class Pressboard(val cover: Color) {
    /** The face the light falls on: the top of the front cover and the bright fibres of the grain. */
    val lit: Color get() = lerp(cover, Color.White, BOARD_LIT)
    /** The face turned from the light: the back cover, the foot of the front and the dark fibres. */
    val shaded: Color get() = lerp(cover, Color.Black, BOARD_SHADED)
    /** The cut edge of the board, where the front cover folds. */
    val edge: Color get() = lerp(cover, Color.Black, BOARD_EDGE)
}

/** Whether the theme showing is the night one: the table is ink. */
@Composable
fun isNight() = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** The accent roles a member's colour fills: a button or stamp and the writing on it, a note and the writing on it. */
data class Accent(val primary: Color, val onPrimary: Color, val container: Color, val onContainer: Color)

// How bright a button or a note may be, in relative luminance, and how much of the colour goes into a
// day note. The floors behind them are the ones ColorContrastTest keeps: 4.5:1 for writing (white on a
// day button and the button as a link on the paper; ink on a night button and the button as a link on
// the brightest night surface), and 1.3:1 for a note next to the dossier's cover. By day a note is white
// with a little of the colour in it, so a bright pick makes a note as pale as the mauve one; at night it
// is the colour itself, deep, a step darker than the cover.
private const val DAY_BUTTON_MAX = 0.16f
private const val DAY_NOTE_TINT = 0.22f
private const val DAY_NOTE_INK = 0.04f
private const val NIGHT_BUTTON_MIN = 0.44f
private const val NIGHT_NOTE_MAX = 0.03f
private const val NIGHT_NOTE_INK = 0.72f

/**
 * The accent for a person's [color] (`#rrggbb`, or null for the app's own mauve), by day or at
 * [night]. A picked colour is shaded, never used as it is: darkened until white reads on it by day,
 * lightened until ink reads on it at night, and made pale by day or deep at night for notes. The same colour
 * gives the same accent on every phone, so a family sees one another the same way.
 */
fun accentFor(color: String?, night: Boolean): Accent {
    val scheme = if (night) DarkColors else LightColors
    val picked = pickedColor(color)
        ?: return Accent(scheme.primary, scheme.onPrimary, scheme.primaryContainer, scheme.onPrimaryContainer)
    return if (night) {
        Accent(
            primary = picked.lightenTo(NIGHT_BUTTON_MIN),
            onPrimary = scheme.onPrimary,
            container = picked.darkenTo(NIGHT_NOTE_MAX),
            onContainer = picked.lightenTo(NIGHT_NOTE_INK),
        )
    } else {
        Accent(
            primary = picked.darkenTo(DAY_BUTTON_MAX),
            onPrimary = scheme.onPrimary,
            container = Color.White.mix(picked, DAY_NOTE_TINT),
            onContainer = picked.darkenTo(DAY_NOTE_INK),
        )
    }
}

/** [this] scaled toward black in linear light until its luminance is [target]; as it is when already darker. Hue and saturation stay. */
private fun Color.darkenTo(target: Float): Color {
    val now = luminance()
    if (now <= target) return this
    return Color.Black.mix(this, target / now)
}

/** [this] mixed with white in linear light until its luminance is [target]; as it is when already lighter. The hue stays. */
private fun Color.lightenTo(target: Float): Color {
    val now = luminance()
    if (now >= target) return this
    return mix(Color.White, (target - now) / (1f - now))
}

/** [this] with [amount] (0 to 1) of [other] mixed in, in linear light, as paints mix. */
private fun Color.mix(other: Color, amount: Float): Color {
    val a = convert(ColorSpaces.LinearSrgb)
    val b = other.convert(ColorSpaces.LinearSrgb)
    return Color(
        a.red + (b.red - a.red) * amount,
        a.green + (b.green - a.green) * amount,
        a.blue + (b.blue - a.blue) * amount,
        1f,
        ColorSpaces.LinearSrgb,
    ).convert(ColorSpaces.Srgb)
}

/** [this] written the one way the app stores a person's colour: `#rrggbb`, lower case (HEX_COLOR in core/domain). */
fun Color.toHex(): String = "#%06x".format(toArgb() and 0xFFFFFF)

/** The accent of a person's [color] in the theme that is showing: for their stamp, their divider and the edge of their sheets. */
@Composable
fun memberAccent(color: String?): Accent = accentFor(color, isNight())

/** A stored `#rrggbb`, or null for none or a value from an older build. */
private fun pickedColor(color: String?): Color? = color?.removePrefix("#")?.toLongOrNull(16)?.let { Color(0xFF000000L or it) }

/** The pressboard of the folders in the theme that is showing: the signed-in person's colour, or the wine. Set by VaultAnythingTheme. */
val LocalPressboard = staticCompositionLocalOf { DayPressboard }

/**
 * The pressboard for a person's [color] (`#rrggbb`, or null for the wine), by day or at [night]. The pick
 * is brought to the wine's depth for the cover, so the stickers and the papers' edges read on it as they
 * do on the wine, and it stands apart from the table and the notes the same way; its faces follow.
 */
fun pressboardFor(color: String?, night: Boolean): Pressboard {
    val board = if (night) NightPressboard else DayPressboard
    val picked = pickedColor(color) ?: return board
    return board.copy(cover = picked.atLuminance(board.cover.luminance()))
}

/** [this] darkened or lightened until its luminance is [target]; the hue stays. */
private fun Color.atLuminance(target: Float): Color = darkenTo(target).lightenTo(target)

/** The pressboard of a folder, by day or at night, in the person's colour when they picked one. */
@Composable
fun pressboardColors(): Pressboard = LocalPressboard.current
