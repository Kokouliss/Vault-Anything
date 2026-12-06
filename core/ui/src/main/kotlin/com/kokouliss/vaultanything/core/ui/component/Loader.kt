package com.kokouliss.vaultanything.core.ui.component

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.res.vectorResource
import com.kokouliss.vaultanything.core.ui.R
import com.kokouliss.vaultanything.core.ui.theme.Motion
import com.kokouliss.vaultanything.core.ui.theme.rememberEndlessMillis
import com.kokouliss.vaultanything.core.ui.theme.rememberReducedMotion

// One loop, in parts of 1: the six pieces slide into their notches one after the other, rest in
// place, then fade together.
private const val STEP = 0.09f
private const val ARRIVE = 0.22f
private const val LEAVE_AT = 0.82f
private const val LEAVE = 0.12f

/** How far outside its notch a piece starts, in units of the logo's 100-unit box: just past the tile's edge. */
private const val FROM_OUTSIDE = 22f

/** The pieces of the logo, in the order they are drawn. */
internal const val PIECES = 6

/** A moment of the loop with everything in place: what a phone with animations off shows. */
internal const val LOADER_AT_REST = 0.75f

/** How far piece [index] has come at [t] of the loop: 0 not yet there, 1 in its notch. */
internal fun arrival(t: Float, index: Int): Float = ((t - index * STEP) / ARRIVE).coerceIn(0f, 1f)

/** How far the pieces have faded at the end of the loop. */
internal fun leaving(t: Float): Float = ((t - LEAVE_AT) / LEAVE).coerceIn(0f, 1f)

/**
 * The app logo on its tile while something loads. Its door never moves; the six pieces of the family
 * slide in from outside, one after the other clockwise from the top, lock into their notches with a
 * little give, and fade to come again. One loop is [Motion.LOADER_LOOP]. Decoration: the caller says
 * "Loading".
 */
@Composable
fun AppLoader(modifier: Modifier = Modifier) {
    val logo = ImageVector.vectorResource(R.drawable.core_ui_logo_vault)
    // The art of the logo itself, so nothing is drawn a second time: the door, then the six pieces.
    val group = logo.root.first() as VectorGroup
    val parts = remember(logo) {
        group.map { it as VectorPath }.map { PathParser().addPathNodes(it.pathData).toPath() to checkNotNull(it.fill) }
    }
    val still = rememberReducedMotion()
    val millis = rememberEndlessMillis(moving = !still)
    Canvas(modifier.clip(LogoTileShape).background(LogoTile)) {
        val t = if (still) LOADER_AT_REST else millis.longValue % Motion.LOADER_LOOP / Motion.LOADER_LOOP.toFloat()
        withTransform({
            scale(size.width / logo.viewportWidth, size.height / logo.viewportHeight, Offset.Zero)
            translate(group.translationX, group.translationY)
            scale(group.scaleX, group.scaleY, Offset.Zero)
        }) {
            val (door, white) = parts.first()
            drawPath(door, white)
            val middle = Offset(logo.viewportWidth / 2f, logo.viewportHeight / 2f)
            val alpha = 1f - leaving(t)
            parts.drop(1).forEachIndexed { index, (piece, fill) ->
                val fromMiddle = piece.getBounds().center - middle
                val outward = fromMiddle / fromMiddle.getDistance() * FROM_OUTSIDE
                // Past 1 for a moment: the piece goes a little too deep, then settles in its notch.
                val away = 1f - EaseOutBack.transform(arrival(t, index))
                translate(outward.x * away, outward.y * away) { drawPath(piece, fill, alpha = alpha) }
            }
        }
    }
}
