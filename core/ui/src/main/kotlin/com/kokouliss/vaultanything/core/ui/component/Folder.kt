package com.kokouliss.vaultanything.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.kokouliss.vaultanything.core.ui.theme.Pressboard
import com.kokouliss.vaultanything.core.ui.theme.isNight
import com.kokouliss.vaultanything.core.ui.theme.pressboardColors
import ds.tokens.DsSpace
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// The details of a family's folder, drawn once here so every screen gets the same ones: the pressboard
// with its grain and shadow, the closed folder with its tab, the stickers, the coloured dividers, the
// sheets, and the elastic band that marks a locked one.

/** A shadow is a few layers of the scrim, each a little wider and as faint as the last. */
private const val SHADOW_LAYERS = 5
private const val SHADOW_ALPHA = 0.05f

/** The grain of the board: how many fibres fall on each square dp, how far they tilt from level, and how plainly they show. */
private const val GRAIN_PER_DP2 = 0.008f
private const val GRAIN_TILT = 0.7f
private const val GRAIN_ALPHA = 0.6f

/** How dark the line of shadow is that a sheet throws on the one below it. */
private const val SHEET_SHADOW_ALPHA = 0.18f

/**
 * An elastic band over the top right corner of whatever it is drawn on: the sign of a PIN on a locked
 * sheet and its preview. Drawn over the content. [reach] is how far down the side it comes.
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

/** A soft shadow under a thing lying on the table, [drop] below it and [spread] out from its [corner]ed edges. */
@Composable
fun Modifier.softShadow(corner: Dp, drop: Dp, spread: Dp): Modifier {
    val scrim = MaterialTheme.colorScheme.scrim
    return drawBehind {
        repeat(SHADOW_LAYERS) { i ->
            val g = spread.toPx() * (i + 1) / SHADOW_LAYERS
            drawRoundRect(scrim, Offset(-g, drop.toPx() - g), Size(size.width + 2 * g, size.height + 2 * g), CornerRadius(corner.toPx() + g), alpha = SHADOW_ALPHA)
        }
    }
}

/** The grain of a pressboard: faint fibres in the board's lit and shaded tones, the same ones every time for a [seed]. */
fun Modifier.grain(board: Pressboard, seed: Int): Modifier = drawBehind {
    val rnd = Random(seed)
    val shortest = DsSpace.space2.toPx()
    val longest = DsSpace.space12.toPx()
    val count = (size.width * size.height / (density * density) * GRAIN_PER_DP2).toInt()
    repeat(count) {
        val from = Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height)
        val length = shortest + rnd.nextFloat() * (longest - shortest)
        val tilt = (rnd.nextFloat() - 0.5f) * GRAIN_TILT
        val tone = if (rnd.nextBoolean()) board.lit else board.shaded
        drawLine(tone, from, from + Offset(length * cos(tilt), length * sin(tilt)), Stroke.HairlineWidth, alpha = GRAIN_ALPHA)
    }
}

/** The face of a pressboard cover: lit along its top, turning from the light at its foot, with its grain. */
fun Modifier.pressboard(board: Pressboard, seed: Int): Modifier =
    background(Brush.verticalGradient(listOf(board.lit, board.cover, board.shaded))).grain(board, seed)

/** A white sticker on the board, for the words a folder carries: the board itself carries none. */
@Composable
fun Sticker(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(DsSpace.radiusDetail))
            .padding(horizontal = DsSpace.spaceInsetSm, vertical = DsSpace.space2),
        content = content,
    )
}

/**
 * A family's folder, closed, as it lies on the table: the back cover in shadow with the tab cut in its
 * top edge, the edges of the papers inside standing above the front cover, and the front cover lower,
 * lit along its top and folded at its foot. [tab] is the sticker on the tab (whose folder it is) and
 * [label] the one at the foot of the front cover (what is inside). The whole folder is one button.
 */
@Composable
fun FileFolder(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Picks which fibres this board gets, so two folders are not twins. */
    seed: Int = 0,
    tab: @Composable () -> Unit,
    label: @Composable () -> Unit,
) {
    val board = pressboardColors()
    val colors = MaterialTheme.colorScheme
    // At night the papers' edges are grey, as paper is in the dark; the stickers stay the app's windows.
    val sheet = if (isNight()) colors.outline else colors.surfaceContainerLowest
    val line = colors.outlineVariant
    val scrim = colors.scrim
    val touch = remember { MutableInteractionSource() }
    val tabHeight = DsSpace.sizeTabOpen
    Box(
        modifier
            .fillMaxWidth()
            .height(tabHeight + DsSpace.sizeFolderLift + DsSpace.sizeFolderFront)
            .pressScale(touch)
            .clickable(touch, LocalIndication.current, role = Role.Button, onClick = onClick),
    ) {
        // The back cover, turned from the light, with the tab in its top edge: at most two thirds wide.
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(tabHeight)) {
                Spacer(Modifier.width(DsSpace.space20))
                Box(
                    Modifier
                        .weight(2f, fill = false)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(DsSpace.radiusContainer, DsSpace.radiusContainer, DsSpace.radius0, DsSpace.radius0))
                        .background(board.shaded)
                        .grain(board, seed + 1)
                        .padding(horizontal = DsSpace.spaceInsetSm, vertical = DsSpace.space4),
                    contentAlignment = Alignment.Center,
                ) { tab() }
                Spacer(Modifier.weight(1f))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .softShadow(DsSpace.radius4, drop = DsSpace.space2, spread = DsSpace.space6)
                    .clip(RoundedCornerShape(DsSpace.radius0, DsSpace.radius4, DsSpace.radius4, DsSpace.radius4))
                    .background(board.shaded)
                    .grain(board, seed + 2),
            )
        }
        // The papers inside, three deep: the one at the back stands highest, and each throws a line of shadow on the one behind it.
        Canvas(Modifier.fillMaxSize().padding(top = tabHeight + DsSpace.space4, start = DsSpace.spaceInsetSm, end = DsSpace.spaceInsetMd, bottom = DsSpace.spaceInsetSm)) {
            val shadow = DsSpace.borderWidth2.toPx()
            for (i in 0..2) {
                val dx = (DsSpace.space2 + DsSpace.space4 * i).toPx()
                val dy = (DsSpace.space2 + DsSpace.space6 * i).toPx()
                val paper = Size(size.width - 2 * dx, size.height - dy)
                drawRect(scrim, Offset(dx, dy - shadow), Size(paper.width, shadow + DsSpace.borderWidth1.toPx()), alpha = SHEET_SHADOW_ALPHA)
                drawRect(sheet, Offset(dx, dy), paper)
                drawRect(line, Offset(dx, dy), paper, style = Stroke(DsSpace.borderWidth1.toPx()))
            }
        }
        // The front cover, lower than the back, lit along its top edge and folded at its foot.
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = tabHeight + DsSpace.sizeFolderLift)
                .softShadow(DsSpace.radius4, drop = DsSpace.space0, spread = DsSpace.space6)
                .clip(RoundedCornerShape(DsSpace.radius4))
                .pressboard(board, seed),
        ) {
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(DsSpace.borderWidth1).background(board.lit))
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(DsSpace.borderWidth4).background(board.edge))
            Box(Modifier.align(Alignment.BottomStart).padding(start = DsSpace.spaceInsetLg, bottom = DsSpace.spaceInsetLg)) { label() }
        }
    }
}

/**
 * A sheet in the folder: a white card with a thin edge, a strip of its owner's colour down its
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
 * The divider of one person in the folder, in their colours ([fill] with [ink] on it), for choosing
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
