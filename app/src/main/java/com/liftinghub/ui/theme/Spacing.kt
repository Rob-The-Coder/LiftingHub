package com.liftinghub.ui.theme

import androidx.compose.ui.unit.dp

/**
 * DESIGN §5. These are the only spacing numbers in the app; screens read them, never raw dp.
 */
object Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 16.dp
    val md = 24.dp
    val lg = 32.dp
    val xl = 48.dp

    /** Screen horizontal padding, 16dp. */
    val screenHorizontal = sm

    /** Section gap, 24dp narrow / 32dp wide. */
    val sectionGap = md

    /** Section gap on wide layouts. */
    val sectionGapWide = lg
}

/**
 * DESIGN §5, §7, §9, §10. Fixed metrics. A component that needs a size takes it from here.
 */
object Metrics {
    // List row (DESIGN §10.1)
    val rowHeight = 64.dp
    val rowThumbnail = 48.dp
    val rowGap = 12.dp

    /** The one radius under the 16dp floor: a thumbnail must not read as a button. */
    val thumbnailRadius = 12.dp

    /** Gap between rows in a list. */
    val listGap = 12.dp

    /** Gap between grid columns (DESIGN §5: 6 / 12). */
    val gridGap = 6.dp

    // Grid tile (DESIGN §10.2)
    val tileWidth = 128.dp
    val tileRadius = 24.dp
    val tileCaptionGap = 6.dp

    /** Room under the caption so descenders never clip. */
    val tileSafeBottom = 8.dp

    // Library (DESIGN §5, §10.1, §10.2, §11)
    /** The library chip shelf's top inset: 1dp below the app bar. */
    val libraryShelfTopInset = 1.dp

    /** The library chip shelf's side inset inside the 16dp page margin. */
    val libraryShelfSideInset = 2.dp

    /** A library grid tile's inset inside its cell target, on every side. */
    val libraryGridCellInset = 4.dp

    /** The gap between library list rows, 8dp (DESIGN §5, §11). */
    val libraryListGap = 8.dp

    /** The gap between library grid rows, 12dp (DESIGN §5: 6 / 12). */
    val libraryGridRowGap = 12.dp

    /** The gap between the library's controls in their 56dp row, 12dp (DESIGN §11). */
    val libraryControlsGap = 12.dp

    /** The library's 40dp view segments, matching the 40dp split sort halves and search circle (DESIGN §10.1, §11). */
    val libraryControlHeight = 40.dp

    /** The library view segments' press-width limit: how far the pressed segment widens against its neighbour (DESIGN §10.1). */
    val libraryPressWidth = 12.dp

    // Controls
    val controlHeight = 48.dp
    val iconSize = 24.dp
    val denseIconSize = 20.dp
    val touchTarget = 40.dp

    /** Hairline-free seam between connected buttons. */
    val connectedSeam = 2.dp

    /** Square inner corner where two connected buttons meet. */
    val connectedInnerRadius = 0.dp

    // Navigation shell (DESIGN §9)
    val navBarHeight = 72.dp

    /** The static top bar's content height, below the status-bar strip (DESIGN §11). */
    val topBarHeight = 64.dp

    val navCapsuleWidth = 58.dp
    val navCapsuleHeight = 35.dp
    val navIconLabelGap = Spacing.xxs

    /** The tab's press state layer, painted inside the capsule: M3's pressed opacity. */
    val navPressLayerAlpha = 0.12f

    /** The glyph's scale at the far end of the outlined↔filled swap: the outgoing glyph shrinks to it, the incoming one grows from it. */
    val navGlyphSwapScale = 0.8f

    // Detail header (DESIGN §11)
    /** The header's content height below the status-bar strip at rest: the 64dp row and the title's 44dp box. */
    val detailHeaderExpandedHeight = 108.dp

    /** The collapsed title's start inset: the 16dp margin plus the 40dp back target beside it. */
    val detailTitleCollapsedStart = 56.dp

    /** The collapsed title's top below the header's content top: its 28dp box centred in the 64dp bar. */
    val detailTitleCollapsedTop = 18.dp

    // Sheet (DESIGN §10.5)
    val sheetTopRadius = 32.dp

    /** The sheet separates by tier and shape, so it carries no tonal elevation. */
    val sheetTonalElevation = 0.dp

    // Profile sheet (DESIGN §2.2, §10)
    /** The identity medallion: the sheet's one saturated accent region. */
    val profileBadgeSize = 64.dp

    /** The person glyph centred in the medallion. */
    val profileBadgeGlyph = 32.dp

    /** A row card's minimum height, so a short label still reads as a target. */
    val profileRowMinHeight = 72.dp

    /** A row card's horizontal inset, between the card edge and its glyph. */
    val profileRowHorizontal = 20.dp

    /** The gap between the profile card's two footer lines. */
    val profileFooterGap = 2.dp

    /** A settings row's minimum height, so a short label still reads as a target. */
    val settingsRowMinHeight = 72.dp

    /** The in-settings search field's height, so the pill reads as one target. */
    val searchFieldHeight = 56.dp

    /** The box a settings row keeps for its leading glyph. */
    val settingsRowIconBox = 32.dp

    /** A settings row's horizontal inset, between the card edge and its glyph. */
    val settingsRowHorizontal = 16.dp

    /** The gap between a section label and its first row. */
    val settingsHeaderGap = 12.dp

    // Person row (DESIGN §11)
    /** A person row's minimum height, so a short name still reads as a target. */
    val personRowMinHeight = 84.dp

    /** The circular avatar slot a person row carries, where a settings row keeps a 32dp icon box. */
    val personAvatarSize = 60.dp

    /** A person row's vertical inset, so its 60dp avatar sits inside the 84dp card. */
    val personRowVertical = 12.dp

    /** The menu swatch's width: a small tile of the surface that mode paints. */
    val menuSwatchWidth = 72.dp

    /** The menu swatch's height. */
    val menuSwatchHeight = 32.dp

    /**
     * The menu item's height. The reference's open menu paints its selected capsule 117px tall in
     * the 1080px capture at 2.625, so every item is pinned here and the pitch stays even.
     */
    val menuItemHeight = 44.dp

    /** The menu separates by tier and shape, so it carries no tonal elevation. */
    val menuTonalElevation = 0.dp

    /**
     * The category detail's sort split button leading half, its one remaining reader
     * (`ExerciseCategoryScreen.kt`). The library's sort half now wraps its label instead.
     */
    val sortSplitLeadingWidth = 136.dp

    // Info screen
    /** The hero's placeholder mark, one 112dp square the real mark can replace. */
    val infoMarkSize = 112.dp

    /** The hero card's padding on all four sides, measured on the reference. */
    val heroCardPadding = 28.dp

    /**
     * The gap between the page title's box and the hero card. The reference paints that title in a
     * large app bar that keeps about 20dp under it before its content pads 16dp more; measured off
     * the capture, its card's top edge sits 120px below the title's last ink at 2.625, which is
     * 97px of box-to-box space. Our header ends flush at the title, so the screen carries all 37dp.
     */
    val heroCardTop = 37.dp

    /** The gap between the app name and the chips: the reference paints it 31.5px at 2.625. */
    val heroNameGap = 12.dp

    /** The gap between the hero's chips: the reference paints them 10.5px apart at 2.625. */
    val heroChipGap = 4.dp

    /** An Info hero chip's height, so a pill rests on the same line as its neighbour. */
    val infoChipHeight = 32.dp

    /** The link card's pinned height, the reference's 86dp (225.75px at 2.625). */
    val infoLinkHeight = 86.dp

    // Appearance screen
    /**
     * The gap between the page title's box and the Theme section label. Measured off the capture
     * at 2.625, the reference paints the label's ink 96px under the title's ink; our header ends
     * flush at the title and the label's box opens a few px above its ink, so the screen carries
     * 33dp to land the label where the reference has it.
     */
    val appearanceTitleGap = 33.dp

    /** The Theme colour preset swatch's diameter. */
    val themeSwatchSize = 48.dp

    /** The ring around the selected Theme colour swatch. */
    val themeSwatchRingSelected = 3.dp

    /** The ring around an unselected Theme colour swatch. */
    val themeSwatchRing = 1.dp

    /** The inset between a selected swatch's ring and its palette pie. */
    val themeSwatchInsetSelected = 6.dp

    /** The inset between an unselected swatch's ring and its palette pie. */
    val themeSwatchInset = 4.dp

    // Updates screen
    /**
     * The gap between the page title's box and the status card, measured per screen as Appearance's
     * 33dp and Info's 37dp are: the reference keeps about 28dp between the title and the card, and
     * our header ends flush at the title, so the screen carries all of it.
     */
    val updatesCardTop = 28.dp

    /**
     * The update details page's pinned action: 56dp, so the page's one control outweighs the 48dp
     * peer actions elsewhere instead of matching a row's rhythm.
     */
    val updateActionHeight = 56.dp

    // Progress (DESIGN §10.4)
    val progressThickness = 6.dp
    val progressThicknessMin = 2.dp
    val progressThicknessMax = 10.dp
    val progressThumbMin = 8.dp

    // The two shadows that exist (DESIGN §7). The flat nav bar casts none.
    val pillShadow = 8.dp
    val dialogShadow = 24.dp

    /** The platform dialog's dim behind a floating card, as measured on the reference. */
    val dialogScrimAlpha = 0.6f

    // Entrance motion (DESIGN §6.2, §10.1)
    /** A floating card's scale at the start of its own entrance and at the end of its exit. */
    val dialogEnterScale = 0.95f

    /** How far below rest a staggered group starts its rise. */
    val entranceRise = 24.dp

    /** A staggered group's scale at the start, before it settles at 1. */
    val entranceScale = 0.96f

    /** The pause between two groups of an entrance stagger, 70ms. */
    val entranceStaggerMs = 70L

    /** The identity medallion's scale at the start of its twist. */
    val profileBadgeEntranceScale = 0.6f

    /** The identity medallion's rotation at the start of its twist, anticlockwise. */
    val profileBadgeEntranceRotation = -45f
}
