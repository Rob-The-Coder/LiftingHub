package com.liftinghub.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.liftinghub.ui.theme.AppCorners
import com.liftinghub.ui.theme.AppShapes
import androidx.compose.ui.graphics.vector.ImageVector
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/** One peer action on the object the group belongs to. */
data class PeerAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val emphasized: Boolean = false,
)

/**
 * DESIGN §10.3, the connected button group. Peer actions on one object share a set of shapes
 * with 2dp seams and no hairlines, 48dp tall, icon 20dp with an 8dp gap. Never navigation,
 * never a destructive action beside the primary one.
 *
 * material3 1.5.0 exposes the connected leading and trailing shapes but no middle `Shape`, so
 * the three seams are derived here from the theme's own 20dp radius. The radius is still the
 * token's; only the seam corners are square, which is what makes the group read as one control.
 */
@Composable
fun ConnectedActionGroup(
    actions: List<PeerAction>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Metrics.connectedSeam),
    ) {
        actions.forEachIndexed { index, action ->
            Button(
                onClick = action.onClick,
                shape = connectedShape(index, actions.lastIndex),
                modifier = Modifier.height(Metrics.controlHeight),
                colors = if (action.emphasized) {
                    ButtonDefaults.buttonColors()
                } else {
                    ButtonDefaults.filledTonalButtonColors()
                },
            ) {
                action.icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(Metrics.denseIconSize),
                    )
                    Spacer(Modifier.width(Spacing.xs))
                }
                Text(action.label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun connectedShape(index: Int, lastIndex: Int): Shape {
    val corner = AppCorners.small
    val seam = Metrics.connectedInnerRadius

    return when {
        lastIndex == 0 -> AppShapes.small
        index == 0 -> RoundedCornerShape(
            topStart = corner,
            topEnd = seam,
            bottomEnd = seam,
            bottomStart = corner,
        )
        index == lastIndex -> RoundedCornerShape(
            topStart = seam,
            topEnd = corner,
            bottomEnd = corner,
            bottomStart = seam,
        )
        else -> RoundedCornerShape(seam)
    }
}
