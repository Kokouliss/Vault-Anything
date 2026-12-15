package com.kokouliss.vaultanything.core.ui.theme

import androidx.annotation.FontRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kokouliss.vaultanything.core.ui.R
import ds.tokens.DsSpace

/** One cut of a variable font file per weight the app writes in. [opticalSize] picks the drawing made for that size of letter. */
@OptIn(ExperimentalTextApi::class)
private fun family(@FontRes font: Int, opticalSize: Float? = null) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        val axes = listOfNotNull(FontVariation.weight(weight.weight), opticalSize?.let { FontVariation.Setting("opsz", it) })
        Font(font, weight, variationSettings = FontVariation.Settings(*axes.toTypedArray()))
    },
)

// The two faces of every AnyKind app travel with it, so a heading looks the same on every phone, and
// both have Greek. Literata is a book face, for headings; its large cut is drawn for big letters.
private val Headings = family(R.font.core_ui_literata, opticalSize = 28f)
private val SmallHeadings = family(R.font.core_ui_literata)
private val Writing = family(R.font.core_ui_inter)

// Inter is drawn with its own room between letters; Material's extra spacing is for Roboto.
private fun TextStyle.written() = copy(fontFamily = Writing, letterSpacing = 0.sp)

private val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = Headings),
        displayMedium = displayMedium.copy(fontFamily = Headings),
        displaySmall = displaySmall.copy(fontFamily = Headings),
        headlineLarge = headlineLarge.copy(fontFamily = Headings),
        headlineMedium = headlineMedium.copy(fontFamily = Headings),
        headlineSmall = headlineSmall.copy(fontFamily = Headings),
        titleLarge = titleLarge.copy(fontFamily = Headings),
        titleMedium = titleMedium.copy(fontFamily = SmallHeadings),
        titleSmall = titleSmall.copy(fontFamily = SmallHeadings),
        bodyLarge = bodyLarge.written(),
        bodyMedium = bodyMedium.written(),
        bodySmall = bodySmall.written(),
        labelLarge = labelLarge.written(),
        labelMedium = labelMedium.written(),
        labelSmall = labelSmall.written(),
    )
}

// The corners of cardboard and card: a box and a tab are nearly square, a folder a little rounder,
// and only the buttons and the sheets are soft.
private val AppShapes = Shapes(
    small = RoundedCornerShape(DsSpace.radiusControl),
    medium = RoundedCornerShape(DsSpace.radiusContainer),
    large = RoundedCornerShape(DsSpace.radiusOverlay),
    extraLarge = RoundedCornerShape(DsSpace.radius20),
)

/**
 * The document box look, with the accent and the dossiers in the signed-in person's [color] (`#rrggbb`;
 * null is the app's mauve and the wine). Always these colours: the wallpaper colours of Android 12 would
 * replace the box's own.
 */
@Composable
fun VaultAnythingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    color: String? = null,
    content: @Composable () -> Unit,
) {
    val base = if (darkTheme) DarkColors else LightColors
    val accent = accentFor(color, darkTheme)
    CompositionLocalProvider(LocalPressboard provides pressboardFor(color, darkTheme)) {
        MaterialTheme(
            colorScheme = base.copy(
                primary = accent.primary,
                onPrimary = accent.onPrimary,
                primaryContainer = accent.container,
                onPrimaryContainer = accent.onContainer,
                inversePrimary = accentFor(color, !darkTheme).primary,
            ),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

/** Figures of one width, for prices and totals that change while you look: the digits stay in place. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
