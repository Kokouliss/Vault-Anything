package com.kokouliss.vaultanything.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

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

// Fill and text colour of a person's stamp: the six colours of the AnyKind pieces, teal and ochre
// a shade darker than on the logo so that the writing on them reads. Strong on paper, lighter with
// dark text at night.
internal val LightBubbles = listOf(
    Color(0xFF1F6F82) to Color.White,
    Color(0xFFB4472E) to Color.White,
    Color(0xFFAD7D22) to Color(0xFF171A21),
    Color(0xFFA8556B) to Color.White,
    Color(0xFF7E5BA0) to Color.White,
    Color(0xFF5E7A33) to Color.White,
)
private val NightInk = Color(0xFF171A21)
internal val DarkBubbles = listOf(0xFF6FC4D6, 0xFFF08F78, 0xFFE6B559, 0xFFCC99A7, 0xFFB39DC8, 0xFFB9D293)
    .map { Color(it) to NightInk }

// The pressboard of a dossier, its spine, and the black elastic bands that hold it shut. Nothing is
// written on the pressboard: the label is a white window. Darker at night, so it still sits on the table.
internal val DayPressboard = Pressboard(cover = Color(0xFF7A3347), spine = Color(0xFF5A2535), elastic = Color(0xFF171A21))
internal val NightPressboard = Pressboard(cover = Color(0xFF6A3446), spine = Color(0xFF48222F), elastic = Color(0xFF0B0C10))

/** The colours of a dossier's pressboard cover. */
data class Pressboard(val cover: Color, val spine: Color, val elastic: Color)

@Composable
private fun isNight() = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** The fill and the text colour of a stamp. The same [seed] always gives the same pair. */
@Composable
fun bubbleColors(seed: Int): Pair<Color, Color> {
    val bubbles = if (isNight()) DarkBubbles else LightBubbles
    return bubbles[seed.mod(bubbles.size)]
}

/** The pressboard of a dossier, by day or at night. */
@Composable
fun pressboardColors(): Pressboard = if (isNight()) NightPressboard else DayPressboard
