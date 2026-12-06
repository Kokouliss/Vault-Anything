package com.kokouliss.vaultanything.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kokouliss.vaultanything.core.ui.theme.kraftColors

// The three details of the document box, drawn once here so every screen gets the same ones: the
// cardboard with the shadow of its lid, the elastic strap over a corner, and the tab of a folder.

/** The cardboard of a box, cut to [shape], with the shadow of its lid's edge along the bottom. */
fun Modifier.kraft(fill: Color, edge: Color, shape: Shape): Modifier = clip(shape).background(fill).drawBehind {
    val lid = 4.dp.toPx()
    drawRect(edge, Offset(0f, size.height - lid), Size(size.width, lid))
}

/**
 * The elastic strap that holds a box or a folder shut, seen over its top right corner. Drawn over
 * the content, so it lies on the lid. [reach] is how far down the side it comes.
 */
fun Modifier.strap(color: Color, reach: Dp = 44.dp): Modifier = drawWithContent {
    drawContent()
    val r = reach.toPx()
    val band = Path().apply {
        moveTo(size.width - r * 0.55f, 0f)
        lineTo(size.width - r * 1.25f, r * 0.4f)
        lineTo(size.width, r)
    }
    drawPath(band, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The corners of a folder: square where its tab joins, when it has one. */
@Composable
private fun folderShape(tabbed: Boolean): Shape {
    val corner = 6.dp
    return if (tabbed) RoundedCornerShape(0.dp, corner, corner, corner) else RoundedCornerShape(corner)
}

/**
 * A manila folder: a card the colour of a folder, with [tab] sticking up from its top left corner
 * and a strap over the other corner while [strapped]. Decorative apart from the tab's words.
 */
@Composable
fun FolderCard(
    modifier: Modifier = Modifier,
    tab: String? = null,
    strapped: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val folder = MaterialTheme.colorScheme.surfaceVariant
    val strap = MaterialTheme.colorScheme.primary
    Column(modifier) {
        if (tab != null) {
            Text(
                tab.uppercase(),
                Modifier
                    .background(folder, RoundedCornerShape(6.dp, 6.dp, 0.dp, 0.dp))
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        val card = Modifier.fillMaxWidth().then(if (strapped) Modifier.strap(strap) else Modifier)
        val colors = CardDefaults.cardColors(containerColor = folder)
        val shape = folderShape(tab != null)
        if (onClick != null) {
            val touch = remember { MutableInteractionSource() }
            Card(onClick, card.pressScale(touch).semantics { role = Role.Button }, shape = shape, colors = colors, interactionSource = touch, content = content)
        } else {
            Card(card, shape = shape, colors = colors, content = content)
        }
    }
}

/**
 * The tab of one folder in the box, for choosing which to open: the open one stands taller and in
 * white, the others in folder colour. [selected] is also said in the words' weight, not only the colour.
 */
@Composable
fun FolderTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, leading: @Composable (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .height(if (selected) 36.dp else 32.dp)
            .clip(RoundedCornerShape(8.dp, 8.dp, 0.dp, 0.dp))
            .background(if (selected) colors.surfaceContainerLowest else colors.surfaceVariant)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            leading?.invoke()
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = colors.onSurface,
                maxLines = 1,
            )
        }
    }
}

/** The lid of a box with [content] laid on it: a search strip, say. The strap is over its corner. */
@Composable
fun BoxLid(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val (fill, edge) = kraftColors()
    Column(
        modifier
            .fillMaxWidth()
            .kraft(fill, edge, RoundedCornerShape(4.dp, 4.dp, 0.dp, 0.dp))
            .strap(MaterialTheme.colorScheme.primary, reach = 56.dp)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
        content = content,
    )
}
