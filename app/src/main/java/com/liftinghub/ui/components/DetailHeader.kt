package com.liftinghub.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import com.liftinghub.R
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §11, the detail header. A full-bleed surface that reaches the status-bar strip, holding
 * the 40dp back target in its [Metrics.topBarHeight] row and the page title. It follows
 * [scrollState] exactly, with no animation: over the
 * [Metrics.detailHeaderExpandedHeight] - [Metrics.topBarHeight] distance the surface shrinks to the
 * bar, tints from `surface` to `surfaceContainer`, and the title lerps from display scale on its
 * 44dp box at the 16dp margin to `titleLarge`'s 28dp box beside the back target. At rest the
 * header is 108dp below the status bar; fully collapsed it is the 64dp bar the target already
 * lives in.
 *
 * The caller hoists one [ScrollState], hands it to the page's scrolling column and to this
 * header, and keeps the header first in the screen: painting and the accessibility order both
 * follow that, so a screen reader reaches the back target and the title before the page. The page
 * takes what is left below the bar and hands the bar's shrink back as its own top inset
 * ([detailHeaderPageInset]), which is what keeps its rows moving once per dp scrolled.
 */
@Composable
fun DetailHeader(
    title: String,
    scrollState: ScrollState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // One float for the whole collapse: the surface, its fill and its title all read it, so the
    // header tracks the finger instead of chasing it with a spec.
    val fraction = detailHeaderCollapse(scrollState)
    val titleStyle = lerp(
        MaterialTheme.typography.displaySmall,
        MaterialTheme.typography.titleLarge,
        fraction,
    )
    Surface(
        color = lerp(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceContainer,
            fraction,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        lerp(
                            Metrics.detailHeaderExpandedHeight,
                            Metrics.topBarHeight,
                            fraction,
                        ),
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Metrics.topBarHeight)
                        .padding(horizontal = Spacing.screenHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(Metrics.touchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(Metrics.iconSize),
                        )
                    }
                }
                Text(
                    text = title,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(
                            start = lerp(
                                Spacing.screenHorizontal,
                                Metrics.detailTitleCollapsedStart,
                                fraction,
                            ),
                            top = lerp(
                                Metrics.topBarHeight,
                                Metrics.detailTitleCollapsedTop,
                                fraction,
                            ),
                            end = Spacing.screenHorizontal,
                        )
                        // The box is the style's own line box, so the two ends land on the 44dp
                        // and 28dp the type scale names even where a stack trims the leading.
                        .height(with(density) { titleStyle.lineHeight.toDp() }),
                )
            }
        }
    }
}

/**
 * The bar's collapse as one float: 0 at rest, 1 once the page has scrolled the
 * [Metrics.detailHeaderExpandedHeight] - [Metrics.topBarHeight] distance. The bar reads it, and so
 * does the page's own top inset below, so the two stay in step.
 */
@Composable
internal fun detailHeaderCollapse(scrollState: ScrollState): Float {
    val collapseDistancePx = with(LocalDensity.current) {
        (Metrics.detailHeaderExpandedHeight - Metrics.topBarHeight).toPx()
    }
    return (scrollState.value / collapseDistancePx).coerceIn(0f, 1f)
}

/**
 * The extra top inset a page under [DetailHeader] carries. The bar is the page's sibling, so the
 * page's viewport opens under it and the content can never paint or take a tap over the bar; the
 * bar's height leaves that viewport as the page scrolls, so the page hands the same distance back
 * to its content and the rows still track the finger once per dp.
 */
@Composable
internal fun detailHeaderPageInset(scrollState: ScrollState): Dp =
    (Metrics.detailHeaderExpandedHeight - Metrics.topBarHeight) * detailHeaderCollapse(scrollState)

/** The header on the page surface, so the rest fill and the collapsed tint are judged on the real page. */
@Composable
private fun PreviewPage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        content()
    }
}

/** A page already scrolled past the collapse distance, at the preview's own density. */
@Composable
private fun collapsedScrollState(): ScrollState {
    val density = LocalDensity.current
    return rememberScrollState(
        initial = with(density) {
            (
                Metrics.detailHeaderExpandedHeight -
                    Metrics.topBarHeight +
                    Spacing.xs
                ).roundToPx()
        },
    )
}

@Preview(name = "Detail header rest light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailHeaderRestLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            DetailHeader(
                title = stringResource(R.string.info_title),
                scrollState = rememberScrollState(),
                onBack = {},
            )
        }
    }
}

@Preview(name = "Detail header rest dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailHeaderRestDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            DetailHeader(
                title = stringResource(R.string.info_title),
                scrollState = rememberScrollState(),
                onBack = {},
            )
        }
    }
}

@Preview(name = "Detail header collapsed light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailHeaderCollapsedLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            DetailHeader(
                title = stringResource(R.string.info_title),
                scrollState = collapsedScrollState(),
                onBack = {},
            )
        }
    }
}

@Preview(name = "Detail header collapsed dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailHeaderCollapsedDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            DetailHeader(
                title = stringResource(R.string.info_title),
                scrollState = collapsedScrollState(),
                onBack = {},
            )
        }
    }
}
