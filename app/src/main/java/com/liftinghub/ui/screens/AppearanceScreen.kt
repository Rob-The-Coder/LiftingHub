package com.liftinghub.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.liftinghub.R
import com.liftinghub.ui.components.DetailHeader
import com.liftinghub.ui.components.SectionLabel
import com.liftinghub.ui.components.SettingsRow
import com.liftinghub.ui.components.SettingsSwitchRow
import com.liftinghub.ui.components.detailHeaderPageInset
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.theme.AppCorners
import com.liftinghub.ui.theme.AppShapes
import com.liftinghub.ui.theme.DefaultThemeColour
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.PaletteStyleOption
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.theme.ThemeColourPreset
import com.liftinghub.ui.theme.ThemeMode
import com.liftinghub.ui.theme.appColorScheme
import com.liftinghub.ui.theme.generatedColorScheme
import com.liftinghub.ui.theme.parseThemeColour
import com.liftinghub.ui.theme.settingsRowShape
import com.liftinghub.ui.theme.themeColourHex

/**
 * DESIGN §11 and §10.1, the Appearance screen: the detail header, the Theme section, and its
 * Theme mode row, whose trailing edge opens the mode menu, the Material You switch directly under
 * it, the Theme colour card under the switch while Material You is off with its preset swatches
 * and hex field, and the Palette style row closing the group with its menu of the eight styles.
 * The mode, the switch, the seed and the style are hoisted: the screen renders [themeMode],
 * [materialYou], [themeColour] and [paletteStyle] and reports through [onThemeModeChange],
 * [onMaterialYouChange], [onThemeColourChange] and [onPaletteStyleChange], so a new value shows
 * the moment it is passed back.
 */
@Composable
fun AppearanceScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    materialYou: Boolean,
    onMaterialYouChange: (Boolean) -> Unit,
    themeColour: Int,
    onThemeColourChange: (Int) -> Unit,
    paletteStyle: PaletteStyleOption,
    onPaletteStyleChange: (PaletteStyleOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var styleExpanded by remember { mutableStateOf(false) }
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
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                SettingsRow(
                    title = stringResource(R.string.settings_theme_mode),
                    first = true,
                    last = false,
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
                                materialYou = materialYou,
                                themeColour = themeColour,
                                paletteStyle = paletteStyle,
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
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_material_you),
                    description = stringResource(R.string.settings_material_you_detail),
                    first = false,
                    last = false,
                    checked = materialYou,
                    onCheckedChange = onMaterialYouChange,
                )
                if (!materialYou) {
                    ThemeColourCard(
                        themeColour = themeColour,
                        paletteStyle = paletteStyle,
                        onThemeColourChange = onThemeColourChange,
                    )
                }
                SettingsRow(
                    title = stringResource(R.string.settings_palette_style),
                    description = stringResource(R.string.settings_palette_style_detail),
                    first = false,
                    last = true,
                    onClick = { styleExpanded = true },
                    trailing = {
                        // The menu anchors to the row trailing edge it opens from.
                        Box {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(paletteStyle.label),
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
                            PaletteStyleMenu(
                                expanded = styleExpanded,
                                selected = paletteStyle,
                                onDismissRequest = { styleExpanded = false },
                                onSelect = { style ->
                                    haptics.perform(AppHaptic.Tap)
                                    styleExpanded = false
                                    onPaletteStyleChange(style)
                                },
                            )
                        }
                    },
                )
            }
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
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = AppShapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = Metrics.menuTonalElevation,
        shadowElevation = Metrics.pillShadow,
    ) {
        ThemeModeMenuContent(
            selected = selected,
            onSelect = onSelect,
            materialYou = materialYou,
            themeColour = themeColour,
            paletteStyle = paletteStyle,
        )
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
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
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
                materialYou = materialYou,
                themeColour = themeColour,
                paletteStyle = paletteStyle,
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
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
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
                                mode.swatchColour(materialYou, themeColour, paletteStyle),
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

/**
 * The surface each mode paints under [materialYou], [themeColour] and [paletteStyle]: the light
 * and dark schemes for Light and Dark, the page for System, which follows whatever the theme is
 * now.
 */
@Composable
private fun ThemeMode.swatchColour(
    materialYou: Boolean,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
): Color = when (this) {
    ThemeMode.System -> MaterialTheme.colorScheme.surface
    ThemeMode.Light -> appColorScheme(
        dark = false,
        materialYou = materialYou,
        themeColour = themeColour,
        paletteStyle = paletteStyle,
    ).surface
    ThemeMode.Dark -> appColorScheme(
        dark = true,
        materialYou = materialYou,
        themeColour = themeColour,
        paletteStyle = paletteStyle,
    ).surface
}

/** DESIGN §10.1: the menu on its 8dp floating shadow, separating by tier and shape alone. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaletteStyleMenu(
    expanded: Boolean,
    selected: PaletteStyleOption,
    onDismissRequest: () -> Unit,
    onSelect: (PaletteStyleOption) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = AppShapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = Metrics.menuTonalElevation,
        shadowElevation = Metrics.pillShadow,
    ) {
        PaletteStyleMenuContent(
            selected = selected,
            onSelect = onSelect,
        )
    }
}

/**
 * The menu body, so a preview can show the open state without the popup window and the tests can
 * measure the items it composes.
 */
@Composable
internal fun PaletteStyleMenuContent(
    selected: PaletteStyleOption,
    onSelect: (PaletteStyleOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(Spacing.xxs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        PaletteStyleOption.entries.forEach { option ->
            PaletteStyleMenuItem(
                option = option,
                selected = option == selected,
                onClick = { onSelect(option) },
            )
        }
    }
}

/**
 * One style in the menu. The selection is the full-radius `secondaryContainer` fill, the tick
 * and the `selected` state a screen reader announces; every item keeps the tick's leading slot in
 * both states, so the labels sit on one line and the tick starts where Theme mode's does.
 */
@Composable
private fun PaletteStyleMenuItem(
    option: PaletteStyleOption,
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
                modifier = Modifier.width(Metrics.iconSize),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Metrics.iconSize),
                    )
                }
            }
            Spacer(Modifier.width(Spacing.xs))
            Text(
                text = stringResource(option.label),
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

/**
 * DESIGN §2.1, §2.2, the Theme colour card: the Theme group's row while Material You is off,
 * seaming into the switch above and the Palette style row below, on `surfaceContainer` and
 * holding the title and description, the row of six preset swatches and the hex field. Every
 * change reports its ARGB seed up; the swatches and the field follow the hoisted [themeColour]
 * back down, and the swatch pies generate at [paletteStyle].
 */
@Composable
private fun ThemeColourCard(
    themeColour: Int,
    paletteStyle: PaletteStyleOption,
    onThemeColourChange: (Int) -> Unit,
) {
    val haptics = LocalAppHaptics.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var hex by remember(themeColour) { mutableStateOf(themeColourHex(themeColour)) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = settingsRowShape(first = false, last = false),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Metrics.settingsRowHorizontal, vertical = Spacing.sm),
        ) {
            Text(
                text = stringResource(R.string.settings_theme_colour),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.settings_theme_colour_detail),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                ThemeColourPreset.entries.forEach { preset ->
                    ThemeColourSwatch(
                        preset = preset,
                        selected = preset.argb == themeColour,
                        dark = dark,
                        paletteStyle = paletteStyle,
                        onClick = {
                            haptics.perform(AppHaptic.Tap)
                            onThemeColourChange(preset.argb)
                        },
                    )
                }
            }
            Spacer(Modifier.height(Spacing.sm))
            OutlinedTextField(
                value = hex,
                onValueChange = { input ->
                    val filtered = input
                        .filter { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                        .take(6)
                        .uppercase()
                    hex = filtered
                    parseThemeColour(filtered)?.let(onThemeColourChange)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.theme_colour_hex)) },
                prefix = { Text("#") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
            )
        }
    }
}

/**
 * One preset swatch: a 48dp circle painting a pie of the palette its seed generates over that
 * palette's `surfaceContainerHighest`, ringed by selection. It is a radio whose accessible name
 * is the colour's label; the card plays the tap's haptic once on its click.
 */
@Composable
private fun ThemeColourSwatch(
    preset: ThemeColourPreset,
    selected: Boolean,
    dark: Boolean,
    paletteStyle: PaletteStyleOption,
    onClick: () -> Unit,
) {
    val label = stringResource(preset.label)
    val scheme = remember(preset.argb, dark, paletteStyle) {
        generatedColorScheme(preset.argb, dark, paletteStyle)
    }

    Surface(
        modifier = Modifier
            .size(Metrics.themeSwatchSize)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .semantics { contentDescription = label }
            .border(
                width = if (selected) Metrics.themeSwatchRingSelected else Metrics.themeSwatchRing,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = CircleShape,
            ),
        shape = CircleShape,
        color = scheme.surfaceContainerHighest,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    if (selected) Metrics.themeSwatchInsetSelected else Metrics.themeSwatchInset,
                ),
        ) {
            drawArc(scheme.primary, startAngle = 180f, sweepAngle = 180f, useCenter = true)
            drawArc(scheme.secondary, startAngle = 90f, sweepAngle = 90f, useCenter = true)
            drawArc(scheme.tertiary, startAngle = 0f, sweepAngle = 90f, useCenter = true)
        }
    }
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
                materialYou = true,
                onMaterialYouChange = {},
                themeColour = DefaultThemeColour,
                onThemeColourChange = {},
                paletteStyle = PaletteStyleOption.TonalSpot,
                onPaletteStyleChange = {},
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
                materialYou = true,
                onMaterialYouChange = {},
                themeColour = DefaultThemeColour,
                onThemeColourChange = {},
                paletteStyle = PaletteStyleOption.TonalSpot,
                onPaletteStyleChange = {},
                onBack = {},
            )
        }
    }
}

/** The screen with the Material You switch off, so the page paints the generated seed palette. */
@Composable
private fun AppearanceMaterialYouOffPreview(darkTheme: Boolean, themeMode: ThemeMode) {
    LiftingHubTheme(
        darkTheme = darkTheme,
        materialYou = false,
        themeColour = DefaultThemeColour,
        paletteStyle = PaletteStyleOption.Expressive,
    ) {
        PreviewPage {
            AppearanceScreen(
                themeMode = themeMode,
                onThemeModeChange = {},
                materialYou = false,
                onMaterialYouChange = {},
                themeColour = DefaultThemeColour,
                onThemeColourChange = {},
                paletteStyle = PaletteStyleOption.Expressive,
                onPaletteStyleChange = {},
                onBack = {},
            )
        }
    }
}

@Preview(name = "Appearance Material You off light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AppearanceMaterialYouOffLightPreview() {
    AppearanceMaterialYouOffPreview(darkTheme = false, themeMode = ThemeMode.System)
}

@Preview(name = "Appearance Material You off dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AppearanceMaterialYouOffDarkPreview() {
    AppearanceMaterialYouOffPreview(darkTheme = true, themeMode = ThemeMode.Dark)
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

@Preview(name = "Palette style menu light", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun PaletteStyleMenuLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewPage {
            PaletteStyleMenuPreview(selected = PaletteStyleOption.Expressive)
        }
    }
}

@Preview(name = "Palette style menu dark", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun PaletteStyleMenuDarkPreview() {
    LiftingHubTheme(darkTheme = true) {
        PreviewPage {
            PaletteStyleMenuPreview(selected = PaletteStyleOption.Expressive)
        }
    }
}

/** The palette style menu surface, shadow and body, centred on the page. */
@Composable
private fun PaletteStyleMenuPreview(selected: PaletteStyleOption) {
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
            PaletteStyleMenuContent(selected = selected, onSelect = {})
        }
    }
}
