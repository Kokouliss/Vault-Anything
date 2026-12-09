package com.kokouliss.vaultanything.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
        LightBubbles.forEach { (fill, _) -> assertTrue(contrast(fill, LightColors.background) >= 3f, "$fill") }
        DarkBubbles.forEach { (fill, _) -> assertTrue(contrast(fill, DarkColors.background) >= 3f, "$fill") }
    }

    @Test
    fun theDossierStandsApartFromTheTableAndTheNotes() {
        // Claude's floors, from the night pass: a closed dossier must not melt into the table, nor look like a note.
        for ((colors, board) in listOf(LightColors to DayPressboard, DarkColors to NightPressboard)) {
            assertTrue(contrast(board.cover, colors.background) >= 1.8f, "cover on the table is ${contrast(board.cover, colors.background)}")
            assertTrue(contrast(board.cover, colors.primaryContainer) >= 1.3f, "cover against a note is ${contrast(board.cover, colors.primaryContainer)}")
            // The label window's words, and the page's, read on their own paper.
            assertTrue(contrast(colors.onSurface, colors.surfaceContainerLowest) >= 4.5f)
        }
    }

    @Test
    fun bubbleTextKeepsAtLeast4_5to1() {
        (LightBubbles + DarkBubbles).forEach { (fill, text) ->
            assertTrue(contrast(text, fill) >= 4.5f, "$text on $fill is ${contrast(text, fill)}")
        }
    }
}
