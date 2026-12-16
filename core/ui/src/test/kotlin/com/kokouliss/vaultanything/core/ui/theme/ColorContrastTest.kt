package com.kokouliss.vaultanything.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.test.assertTrue
import org.junit.Test

/** The palette is chosen by hand, so this keeps a later change of one colour readable. */
class ColorContrastTest {

    /** The WCAG contrast ratio, from 1 (the same colour) to 21 (black on white). */
    private fun contrast(a: Color, b: Color): Float {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05f) / (dark + 0.05f)
    }

    @Test
    fun textAndIconsKeepAtLeast4_5to1() {
        for (colors in listOf(LightColors, DarkColors)) {
            val pairs = with(colors) {
                listOf(
                    onPrimary to primary,
                    onPrimaryContainer to primaryContainer,
                    onSecondaryContainer to secondaryContainer,
                    onTertiaryContainer to tertiaryContainer,
                    onErrorContainer to errorContainer,
                    inverseOnSurface to inverseSurface,
                    onSurface to surface,
                    onSurface to surfaceContainerLow,
                    onSurface to surfaceContainerHighest,
                    onSurface to surfaceBright,
                    onSurfaceVariant to surfaceBright,
                    primary to surfaceBright,
                    onSurfaceVariant to surface,
                    onSurfaceVariant to surfaceContainerLow,
                    onSurfaceVariant to surfaceContainerHighest,
                    primary to surface,
                    primary to surfaceContainerLow,
                    error to surface,
                    // Writing on a folder, and the quieter line under a title.
                    onSurface to surfaceVariant,
                    onSurfaceVariant to surfaceVariant,
                    onSurface to secondaryContainer,
                    // Writing on a document's sheet, and on the page of the dossier.
                    onSurface to surfaceContainerLowest,
                    onSurfaceVariant to surfaceContainerLowest,
                    primary to surfaceContainerLowest,
                )
            }
            pairs.forEach { (text, paper) ->
                assertTrue(contrast(text, paper) >= 4.5f, "$text on $paper is ${contrast(text, paper)}")
            }
        }
    }

    @Test
    fun outlinesAndBubblesKeepAtLeast3to1() {
        for (colors in listOf(LightColors, DarkColors)) {
            assertTrue(contrast(colors.outline, colors.surface) >= 3f)
            // Chip borders take the outline, and chips sit on white cards and sheets as well as on paper.
            assertTrue(contrast(colors.outline, colors.surfaceContainerLow) >= 3f)
            // The star and the lock of a document are drawn on its folder.
            assertTrue(contrast(colors.primary, colors.surfaceVariant) >= 3f)
            assertTrue(contrast(colors.onSurfaceVariant, colors.surfaceVariant) >= 3f)
        }
        // The binder's rings stand out from the page they go through.
        for (colors in listOf(LightColors, DarkColors)) assertTrue(contrast(colors.outline, colors.surfaceContainerLow) >= 3f)
    }

    // What a person may pick on the wheel (every hue at full strength, and paler), plus the corners the
    // wheel cannot reach but a stored value could: black, white and greys.
    private val picks = (0 until 360 step 15).flatMap { hue -> listOf(1f, 0.6f, 0.2f).map { Color.hsv(hue.toFloat(), it, 1f) } } +
        listOf(Color.Black, Color.White, Color(0xFF808080), Color(0xFF202020), Color(0xFFE0E0E0), Color(0xFFA8556B))

    @Test
    fun anyPickedColourReadsAsTheAccentByDayAndAtNight() {
        for ((colors, night) in listOf(LightColors to false, DarkColors to true)) {
            for (pick in picks) {
                val accent = accentFor(pick.toHex(), night)
                val where = "${pick.toHex()} ${if (night) "at night" else "by day"}"
                // The same pairs the fixed palette keeps, above: writing on a button and on a note, the
                // accent as a link or an icon on every paper it sits on.
                assertTrue(contrast(accent.onPrimary, accent.primary) >= 4.5f, "$where: writing on the button is ${contrast(accent.onPrimary, accent.primary)}")
                assertTrue(contrast(accent.onContainer, accent.container) >= 4.5f, "$where: writing on a note is ${contrast(accent.onContainer, accent.container)}")
                for (paper in listOf(colors.surface, colors.surfaceContainerLow, colors.surfaceBright, colors.surfaceContainerLowest)) {
                    assertTrue(contrast(accent.primary, paper) >= 4.5f, "$where: the accent on $paper is ${contrast(accent.primary, paper)}")
                }
                assertTrue(contrast(accent.primary, colors.surfaceVariant) >= 3f, "$where: the accent on a folder is ${contrast(accent.primary, colors.surfaceVariant)}")
                val board = pressboardFor(pick.toHex(), night)
                assertTrue(contrast(board.cover, accent.container) >= 1.3f, "$where: a note against the cover is ${contrast(board.cover, accent.container)}")
                assertTrue(contrast(board.cover, colors.background) >= 1.8f, "$where: the cover on the table is ${contrast(board.cover, colors.background)}")
                // The back cover and the foot of the front, a shade darker, still stand off the table.
                assertTrue(contrast(board.shaded, colors.background) >= 1.3f, "$where: the back cover on the table is ${contrast(board.shaded, colors.background)}")
            }
        }
    }

    @Test
    fun noColourIsTheAppsOwnAccent() {
        for ((colors, night) in listOf(LightColors to false, DarkColors to true)) {
            val accent = accentFor(null, night)
            assertTrue(accent == Accent(colors.primary, colors.onPrimary, colors.primaryContainer, colors.onPrimaryContainer), "$accent")
        }
        // A broken value, say from an older build, falls back the same way.
        assertTrue(accentFor("green", false) == accentFor(null, false))
    }

    @Test
    fun aPickedColourGivesAFolderAsDeepAsTheWine() {
        for (night in listOf(false, true)) {
            val wine = pressboardFor(null, night)
            assertTrue(wine == (if (night) NightPressboard else DayPressboard) && pressboardFor("green", night) == wine)
            for (pick in picks) {
                val board = pressboardFor(pick.toHex(), night)
                assertTrue(abs(board.cover.luminance() - wine.cover.luminance()) < 0.002f, "${pick.toHex()}: cover ${board.cover.luminance()}")
                // The faces follow the cover: lit above it, shaded and the edge below, in that order.
                assertTrue(board.lit.luminance() > board.cover.luminance() && board.cover.luminance() > board.shaded.luminance() && board.shaded.luminance() > board.edge.luminance(), "${pick.toHex()}: faces")
            }
        }
    }

    @Test
    fun theFolderStandsApartFromTheTableAndTheNotes() {
        // Claude's floors, from the night pass: a closed folder must not melt into the table, nor look like a note.
        for ((colors, board) in listOf(LightColors to DayPressboard, DarkColors to NightPressboard)) {
            assertTrue(contrast(board.cover, colors.background) >= 1.8f, "cover on the table is ${contrast(board.cover, colors.background)}")
            assertTrue(contrast(board.cover, colors.primaryContainer) >= 1.3f, "cover against a note is ${contrast(board.cover, colors.primaryContainer)}")
            // The stickers' words, and the page's, read on their own paper.
            assertTrue(contrast(colors.onSurface, colors.surfaceContainerLowest) >= 4.5f)
        }
    }

}
