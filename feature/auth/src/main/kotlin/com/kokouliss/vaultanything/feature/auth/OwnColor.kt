package com.kokouliss.vaultanything.feature.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.PersonStamp
import com.kokouliss.vaultanything.core.ui.theme.VaultAnythingTheme
import com.kokouliss.vaultanything.core.ui.theme.toHex
import ds.tokens.DsSpace
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** A hue and a strength on the wheel, as the colour the app stores: the full-bright colour. */
private fun hex(hue: Float, saturation: Float): String = Color.hsv(hue, saturation, 1f).toHex()

/** The wheel's hue (0 to 360) and strength (0 to 1) of a stored colour; null is the app's own, which is not on the wheel. */
private fun wheelPosition(color: String?): Pair<Float, Float>? {
    val argb = color?.removePrefix("#")?.toIntOrNull(16) ?: return null
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb or 0xFF000000.toInt(), hsv)
    return hsv[0] to hsv[1]
}

/**
 * Picks the person's own colour: any hue around the wheel, from white in the middle to full at the
 * edge. The dialog shows itself in the pick, so what the buttons and the stamp will look like is
 * seen before saving. [onSave] gets `#rrggbb`, or null for the app's own colour.
 */
@Composable
internal fun OwnColorDialog(current: String?, name: String, onSave: (String?) -> Unit, onDismiss: () -> Unit) {
    var position by rememberSaveable { mutableStateOf(wheelPosition(current)) }
    val picked = position?.let { (hue, saturation) -> hex(hue, saturation) }
    VaultAnythingTheme(color = picked) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.feature_auth_color)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(DsSpace.space16)) {
                    ColorWheel(
                        position = position,
                        onPick = { hue, saturation -> position = hue to saturation },
                        modifier = Modifier.fillMaxWidth().widthIn(max = DsSpace.sizePreviewMax).align(Alignment.CenterHorizontally),
                    )
                    // The family's view of it: the stamp and a note, in the pick, with the words that say where it shows.
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(Modifier.padding(DsSpace.space12), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpace.space12)) {
                            PersonStamp(name, picked, "", size = DsSpace.sizeControlMd)
                            Text(stringResource(R.string.feature_auth_color_hint), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (position != null) {
                        TextButton(onClick = { position = null }) { Text(stringResource(R.string.feature_auth_color_app)) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { onSave(picked) }) { Text(stringResource(CoreR.string.core_ui_save)) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_cancel)) } },
        )
    }
}

/**
 * The colour wheel: every hue around, white in the middle, full colour at the edge, and a ring on the
 * pick. A tap or a drag picks. For a screen reader it is a slider of the hue, at the strength it has.
 */
@Composable
private fun ColorWheel(position: Pair<Float, Float>?, onPick: (hue: Float, saturation: Float) -> Unit, modifier: Modifier = Modifier) {
    val ring = MaterialTheme.colorScheme.onSurface
    val description = stringResource(R.string.feature_auth_color_wheel)
    val hue = position?.first ?: 0f
    val saturation = position?.second ?: 1f
    Canvas(
        modifier
            .aspectRatio(1f)
            .pointerInput(Unit) {
                val pick = { point: Offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val dx = point.x - center.x
                    val dy = point.y - center.y
                    // The sweep starts at three o'clock and runs clockwise, as atan2 does with y down.
                    val angle = (Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 360f) % 360f
                    onPick(angle, (hypot(dx, dy) / (minOf(size.width, size.height) / 2f)).coerceIn(0f, 1f))
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    pick(down.position)
                    drag(down.id) {
                        pick(it.position)
                        it.consume()
                    }
                }
            }
            .semantics {
                contentDescription = description
                stateDescription = position?.let { "${hue.toInt()}°" } ?: ""
                progressBarRangeInfo = ProgressBarRangeInfo(hue, 0f..360f)
                setProgress { value ->
                    onPick(value.coerceIn(0f, 360f), saturation)
                    true
                }
            },
    ) {
        val radius = size.minDimension / 2f
        drawCircle(Brush.sweepGradient((0..12).map { Color.hsv(it * 30f % 360f, 1f, 1f) }, center), radius, center)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), center, radius), radius, center)
        if (position != null) {
            val angle = Math.toRadians(hue.toDouble())
            val reach = saturation * radius
            val point = center + Offset((cos(angle) * reach).toFloat(), (sin(angle) * reach).toFloat())
            drawCircle(Color.White, DsSpace.space12.toPx(), point, style = Stroke(DsSpace.borderWidth2.toPx()))
            drawCircle(ring, DsSpace.space12.toPx() + DsSpace.borderWidth2.toPx(), point, style = Stroke(DsSpace.borderWidth1.toPx()))
        }
    }
}

@Preview(locale = "el")
@PreviewLightDark
@Composable
private fun OwnColorDialogPreview() {
    VaultAnythingTheme {
        OwnColorDialog(current = Color.hsv(85f, 0.6f, 1f).toHex(), name = "Panos", onSave = {}, onDismiss = {})
    }
}
