package com.kokouliss.vaultanything.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.ui.theme.Motion
import com.kokouliss.vaultanything.core.ui.theme.rememberReducedMotion
import ds.tokens.DsSpace
import kotlinx.coroutines.delay

/**
 * A small pen drawing from the dossier's world, for a page with nothing on it yet. Drawn on a square
 * of 96: [ink] is the pen, [accent] the strokes in the mauve of the app.
 */
enum class Doodle(internal val ink: String, internal val accent: String) {
    /** A closed dossier: its cover, its spine, a label window, and the elastic bands over its corners. */
    Dossier(
        "M20 16H78V82H20ZM30 16V82M40 32H68V48H40Z",
        "M62 16L78 32M62 82L78 66",
    ),
    /** A tabbed folder with a sheet inside. */
    Folder(
        "M14 78V30H38L44 36H82V78ZM24 36V22H58L64 28V36",
        "M32 58H64M32 68H52",
    ),
    /** The padlock of a PIN. */
    Padlock(PADLOCK_BODY + PADLOCK_SHACKLE, PADLOCK_KEYHOLE),
}

private const val DOODLE_SIZE = 96f

private const val PADLOCK_BODY = "M26 46H70V80H26Z"
private const val PADLOCK_SHACKLE = "M34 46V32A14 14 0 0 1 62 32V46"
private const val PADLOCK_KEYHOLE = "M48 58V70"

/** How far the shackle rises out of the body, and how far it then turns on its long leg, in the doodle's units and degrees. */
private const val SHACKLE_LIFT = 10f
private const val SHACKLE_TURN = -25f

/** Longer than any one stroke of a doodle, in the units of its square. */
private const val LONGEST_STROKE = 400f

/** Decoration: the title under it says what the page is. */
@Composable
fun DoodleImage(doodle: Doodle, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val (inkPath, accentPath) = remember(doodle) {
        PathParser().parsePathString(doodle.ink).toPath() to PathParser().parsePathString(doodle.accent).toPath()
    }
    // The pen draws it once, when the page opens. With animations off on the phone it is there at once.
    val drawn = remember(doodle) { Animatable(0f) }
    val still = rememberReducedMotion()
    LaunchedEffect(doodle) { if (still) drawn.snapTo(1f) else drawn.animateTo(1f, tween(Motion.REVEAL)) }
    Canvas(modifier.size(DOODLE_SIZE.dp)) {
        scale(size.minDimension / DOODLE_SIZE, pivot = Offset.Zero) {
            // A dash as long as the longest stroke, slid along: every stroke shows as far as the pen has got.
            val unfinished = PathEffect.dashPathEffect(floatArrayOf(LONGEST_STROKE, LONGEST_STROKE), LONGEST_STROKE * (1f - drawn.value))
            val pen = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = unfinished.takeIf { drawn.value < 1f })
            drawPath(inkPath, ink, style = pen)
            drawPath(accentPath, accent, style = pen)
        }
    }
}

/**
 * The padlock of the PIN dialog. When [open] turns true the shackle rises and turns aside, then
 * [onOpened] is called. With animations off on the phone it is drawn open at once and held for
 * a moment, so the open lock is still seen. Decoration: the dialog's words say what happens.
 */
@Composable
fun UnlockingPadlock(open: Boolean, onOpened: () -> Unit, modifier: Modifier = Modifier) {
    val opened = remember { Animatable(0f) }
    val still = rememberReducedMotion()
    val done by rememberUpdatedState(onOpened)
    LaunchedEffect(open) {
        if (!open) return@LaunchedEffect
        if (still) {
            opened.snapTo(1f)
            delay(Motion.REVEAL.toLong())
        } else {
            opened.animateTo(1f, tween(Motion.REVEAL, easing = Motion.Enter))
        }
        done()
    }
    PadlockDrawing(opened.value, modifier)
}

/** The padlock, [opened] from 0 (shut) to 1 (open): the shackle rises in the first half and turns on its long, left leg in the second. */
@Composable
fun PadlockDrawing(opened: Float, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val parser = remember { PathParser() }
    val (body, shackle, keyhole) = remember {
        listOf(PADLOCK_BODY, PADLOCK_SHACKLE, PADLOCK_KEYHOLE).map { parser.parsePathString(it).toPath().also { parser.clear() } }
    }
    Canvas(modifier.size(DsSpace.sizeIconHero)) {
        scale(size.minDimension / DOODLE_SIZE, pivot = Offset.Zero) {
            val pen = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val lift = SHACKLE_LIFT * (opened * 2f).coerceAtMost(1f)
            val turn = SHACKLE_TURN * (opened * 2f - 1f).coerceIn(0f, 1f)
            translate(top = -lift) {
                rotate(turn, pivot = Offset(34f, 46f)) { drawPath(shackle, ink, style = pen) }
            }
            drawPath(body, ink, style = pen)
            drawPath(keyhole, accent, style = pen)
        }
    }
}
