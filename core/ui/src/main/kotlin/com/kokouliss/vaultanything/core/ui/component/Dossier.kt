package com.kokouliss.vaultanything.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import ds.tokens.DsSpace

// The details of a family's dossier, drawn once here so every screen gets the same ones: the
// elastic bands that hold it shut, the binder's rings, the coloured dividers, and the sheets.

/**
 * An elastic band over the top right corner of whatever it is drawn on, a dossier or a locked sheet.
 * Drawn over the content. [reach] is how far down the side it comes.
 */
fun Modifier.strap(color: Color, reach: Dp = DsSpace.sizeStrapReach): Modifier = drawWithContent {
    drawContent()
    val r = reach.toPx()
    val band = Path().apply {
        moveTo(size.width - r * 0.55f, 0f)
        lineTo(size.width - r * 1.25f, r * 0.4f)
        lineTo(size.width, r)
    }
    drawPath(band, color, style = Stroke(DsSpace.sizeStrapStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The two elastic bands of a closed dossier, one over each right-hand corner. */
fun Modifier.elastics(color: Color, reach: Dp = DsSpace.sizeStrapReach): Modifier = drawWithContent {
    drawContent()
    val r = reach.toPx()
    val width = DsSpace.space6.toPx()
    drawLine(color, Offset(size.width - r, 0f), Offset(size.width, r), width, StrokeCap.Butt)
    drawLine(color, Offset(size.width - r, size.height), Offset(size.width, size.height - r), width, StrokeCap.Butt)
}

/**
 * The binder's three rings over the left edge of a page, each through a hole punched in it. Drawn
 * over the content, which keeps clear of the first [DsSpace.space40]. Decoration.
 */
fun Modifier.rings(metal: Color, hole: Color): Modifier = drawWithContent {
    drawContent()
    val ring = Size(DsSpace.space32.toPx(), DsSpace.space16.toPx())
    val stroke = DsSpace.borderWidth4.toPx()
    listOf(0.12f, 0.5f, 0.88f).forEach { at ->
        val y = size.height * at
        drawCircle(hole, DsSpace.space4.toPx(), Offset(DsSpace.space20.toPx(), y))
        drawRoundRect(metal, Offset(-DsSpace.space8.toPx(), y - ring.height / 2), ring, CornerRadius(ring.height / 2), style = Stroke(stroke))
    }
}

/**
 * A sheet in the dossier: a white card with a thin edge, a strip of its owner's colour down its
 * right side when [owner] is given, and a band over its corner while [strapped]. Whose it is is
 * also written on it; the strip only helps the eye.
 */
@Composable
fun SheetCard(
    modifier: Modifier = Modifier,
    owner: Color? = null,
    strapped: Boolean = false,
    onClick: (() -> Unit)? = null,
    /** Held down: picks the sheet out, where a page offers that. */
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    val border = BorderStroke(DsSpace.borderWidth1, MaterialTheme.colorScheme.outlineVariant)
    val shape = RoundedCornerShape(DsSpace.radius2)
    val card = modifier.fillMaxWidth().then(if (strapped) Modifier.strap(MaterialTheme.colorScheme.primary) else Modifier)
    val sheet: @Composable ColumnScope.() -> Unit = {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Column(Modifier.weight(1f), content = content)
            if (owner != null) Box(Modifier.width(DsSpace.space6).fillMaxHeight().background(owner))
        }
    }
    if (onClick != null && onLongClick != null) {
        val touch = remember { MutableInteractionSource() }
        val held = card.pressScale(touch).combinedClickable(interactionSource = touch, indication = LocalIndication.current, role = Role.Button, onLongClick = onLongClick, onClick = onClick)
        Card(held, shape = shape, colors = colors, border = border, content = sheet)
    } else if (onClick != null) {
        val touch = remember { MutableInteractionSource() }
        Card(onClick, card.pressScale(touch).semantics { role = Role.Button }, shape = shape, colors = colors, border = border, interactionSource = touch, content = sheet)
    } else {
        Card(card, shape = shape, colors = colors, border = border, content = sheet)
    }
}

/**
 * The divider of one person in the dossier, in their colours ([fill] with [ink] on it), for choosing
 * whose pages to open. The open one stands taller in the page's colour; [selected] is also said in
 * the words' weight, not only the colour.
 */
@Composable
fun DividerTab(
    label: String,
    fill: Color,
    ink: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .height(if (selected) DsSpace.sizeTabOpen else DsSpace.sizeControlSm)
            .clip(RoundedCornerShape(DsSpace.radius8, DsSpace.radius8, DsSpace.radius0, DsSpace.radius0))
            .background(if (selected) colors.surfaceContainerLow else fill)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = DsSpace.spaceInsetTab),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) leading?.invoke()
            Text(
                label,
                Modifier.padding(start = if (selected && leading != null) DsSpace.space6 else DsSpace.space0),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.onSurface else ink,
                maxLines = 1,
            )
        }
    }
}
