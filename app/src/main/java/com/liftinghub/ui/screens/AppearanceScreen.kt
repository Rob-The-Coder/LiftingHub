package com.liftinghub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SettingsRow
import com.liftinghub.ui.components.detailHeaderPageInset
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.AppCorners
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.theme.ThemeMode
import com.liftinghub.ui.theme.appColorScheme

/**
 * DESIGN §11 and §10.1, the Appearance screen: the detail header, the Theme section, and its one
 * row, whose trailing edge opens the mode menu. The mode is hoisted: the screen renders
 * [themeMode] and reports through [onThemeModeChange], so a new value shows the moment it is
 * passed back.
 */
@Composable
fun AppearanceScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = LocalAppHaptics.current

    val scrollState = rememberScrollState()
    // The bar is the screen's first child, so a screen reader reaches Back and the title before
    // the page. The page takes the height the bar leaves and hands the bar's shrink back as its
    // own top inset, so its rows still track the finger once per dp scrolled, and the bar is
    // never painted or tapped over.
    val pageInset = detailHeaderPageInset(scrollState)
    Column(modifier = modifier.fillMaxSize()) {
        DetailHeader(
            title = stringResource(R.string.appearance_title),
            scrollState = scrollState,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(top = Metrics.appearanceTitleGap + pageInset),
        ) {
            SectionLabel(stringResource(R.string.settings_theme))
            Spacer(Modifier.height(Metrics.settingsHeaderGap))
            SettingsRow(
                title = stringResource(R.string.settings_theme_mode),
                first = true,
                last = true,
                onClick = { expanded = true },
                trailing = {
                    // The menu anchors to the row trailing edge it opens from.
                    Box {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(themeMode.label),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(Spacing.xs))
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(Metrics.iconSize),
                            )
                        }
                        ThemeModeMenu(
                            expanded = expanded,
                            selected = themeMode,
                            onDismissRequest = { expanded = false },
                            onSelect = { mode ->
                                haptics.perform(AppHaptic.Tap)
                                expanded = false
                                onThemeModeChange(mode)
                            },
                        )
                    }
                },
            )
        }
    }
}

/** DESIGN §10.1: the menu on its 8dp floating shadow, separating by tier and shape alone. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeMenu(
    expanded: Boolean,
    selected: ThemeMode,
    onDismissRequest: () -> Unit,
    onSelect: (ThemeMode) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = AppShapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = Metrics.menuTonalElevation,
        shadowElevation = Metrics.pillShadow,
    ) {
        ThemeModeMenuContent(selected = selected, onSelect = onSelect)
    }
}

/**
 * The menu body, so a preview can show the open state without the popup window and the tests can
 * measure the items it composes.
 */
@Composable
internal fun ThemeModeMenuContent(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(Spacing.xxs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        ThemeMode.entries.forEach { mode ->
            ThemeModeMenuItem(
                mode = mode,
                selected = mode == selected,
                onClick = { onSelect(mode) },
            )
        }
    }
}

/**
 * One mode in the menu. The selection is the full-radius `secondaryContainer` fill, the tick and
 * the `selected` state a screen reader announces; every other item carries a swatch of the
 * surface that mode paints. The slot is swatch-wide in both states, so the labels stay on one
 * line.
 */
@Composable
private fun ThemeModeMenuItem(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(Metrics.menuItemHeight)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(Metrics.menuSwatchWidth),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(Metrics.menuSwatchWidth, Metrics.menuSwatchHeight)
                            .background(
                                mode.swatchColour(),
                                RoundedCornerShape(AppCorners.swatch),
                            ),
                    )
                }
            }
            Spacer(Modifier.width(Spacing.xs))
            Text(
                text = stringResource(mode.label),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

/** The surface each mode paints: the light and dark schemes for Light and Dark, the page for
 * System, which follows whatever the theme is now. */
@Composable
private fun ThemeMode.swatchColour(): Color = when (this) {
    ThemeMode.System -> MaterialTheme.colorScheme.surface
    ThemeMode.Light -> appColorScheme(dark = false).surface
    ThemeMode.Dark -> appColorScheme(dark = true).surface
}

/** The screen on the scheme surface, so the preview is judged on the real page. */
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

@Preview(name = "Appearance system", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AppearanceScreenSystemPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            AppearanceScreen(
                themeMode = ThemeMode.System,
                onThemeModeChange = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Appearance dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AppearanceScreenDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            AppearanceScreen(
                themeMode = ThemeMode.Dark,
                onThemeModeChange = {},
                onBack = {},
            )
        }
    }
}

/**
 * The expanded menu. The preview renderer places a drop-down popup window at the viewport corner
 * and clips it, so the state is drawn from the menu body on the menu surface instead; the items,
 * the tick and the swatches are the ones the popup composes.
 */
@Preview(name = "Theme mode menu light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ThemeModeMenuLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            MenuPreview(selected = ThemeMode.System)
        }
    }
}

@Preview(name = "Theme mode menu dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ThemeModeMenuDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            MenuPreview(selected = ThemeMode.Dark)
        }
    }
}

/** The menu surface, shadow and body, centred on the page. */
@Composable
private fun MenuPreview(selected: ThemeMode) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.width(IntrinsicSize.Max),
            shape = AppShapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = Metrics.menuTonalElevation,
            shadowElevation = Metrics.pillShadow,
        ) {
            ThemeModeMenuContent(selected = selected, onSelect = {})
        }
    }
}

