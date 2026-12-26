package com.liftinghub.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.DeferredAnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.DeferredTransitionState
import androidx.compose.animation.core.ExperimentalDeferredTransitionApi
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.approachLayout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.liftinghub.R
import com.liftinghub.data.Exercises
import com.liftinghub.data.Lift
import com.liftinghub.data.Lifts
import com.liftinghub.ui.appVersionName
import com.liftinghub.ui.components.ProfileCardDialog
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.LocalAppHaptics
import com.liftinghub.ui.rememberCreatorAvatar
import com.liftinghub.ui.screens.AppearanceScreen
import com.liftinghub.ui.screens.CompScreen
import com.liftinghub.ui.screens.ExerciseCategoryScreen
import com.liftinghub.ui.screens.InfoScreen
import com.liftinghub.ui.screens.LiftsScreen
import com.liftinghub.ui.screens.PlanScreen
import com.liftinghub.ui.screens.SessionLift
import com.liftinghub.ui.screens.SettingsScreen
import com.liftinghub.ui.screens.TodayScreen
import com.liftinghub.ui.screens.UpdateDetailsScreen
import com.liftinghub.ui.screens.UpdatesScreen
import com.liftinghub.ui.screens.updateStatusDescription
import com.liftinghub.ui.theme.AppMotion
import com.liftinghub.ui.theme.AppSprings
import com.liftinghub.ui.theme.DefaultThemeColour
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.PaletteStyleOption
import com.liftinghub.ui.theme.Spacing
import com.liftinghub.ui.theme.ThemeMode
import com.liftinghub.ui.update.DownloadState
import com.liftinghub.ui.update.FeedResult
import com.liftinghub.ui.update.InstallFailure
import com.liftinghub.ui.update.InstallReport
import com.liftinghub.ui.update.InstallReports
import com.liftinghub.ui.update.Release
import com.liftinghub.ui.update.UpdateState
import com.liftinghub.ui.update.downloadUpdate
import com.liftinghub.ui.update.fetchReleases
import com.liftinghub.ui.update.installUpdate
import com.liftinghub.ui.update.installedBuild
import com.liftinghub.ui.update.isNewer
import com.liftinghub.ui.update.isPrereleaseNewer
import com.liftinghub.ui.update.lastCheckStamp
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** A tab glyph: a Material vector, or a local drawable where the icon set has none. */
private sealed interface TabIcon {
    class Vector(val image: ImageVector) : TabIcon

    class Drawable(@DrawableRes val id: Int) : TabIcon
}

private enum class Destination(
    @StringRes val label: Int,
    @StringRes val title: Int,
    val filledIcon: TabIcon,
    val outlinedIcon: TabIcon,
) {
    Home(
        R.string.nav_home,
        R.string.nav_home,
        TabIcon.Vector(Icons.Filled.Home),
        TabIcon.Vector(Icons.Outlined.Home),
    ),
    Plan(
        R.string.nav_plan,
        R.string.nav_plan,
        TabIcon.Vector(Icons.Filled.DateRange),
        TabIcon.Vector(Icons.Outlined.DateRange),
    ),
    Comp(
        R.string.nav_comp,
        R.string.comp_title,
        TabIcon.Drawable(R.drawable.ic_trophy_filled),
        TabIcon.Drawable(R.drawable.ic_trophy_outlined),
    ),
    Exercises(
        R.string.nav_exercises,
        R.string.nav_exercises,
        TabIcon.Vector(Icons.Filled.List),
        TabIcon.Vector(Icons.Outlined.List),
    ),
}

/**
 * DESIGN §9: what the page area shows. The selected tab, or the route the stack has pushed over
 * it; the same §6.2 cross-fade covers both.
 */
private sealed interface Page {
    data class Tab(val destination: Destination) : Page

    /** Qualified because this case's own name shadows the enum inside its scope. */
    data class Route(val route: com.liftinghub.ui.navigation.Route) : Page
}

/**
 * The profile card's three phases: closed, open, and the exit it plays before it goes. Open and
 * closing both keep the dialog composed, so the card has something to leave from.
 */
internal enum class ProfileCardPhase { Closed, Open, Closing }

/**
 * A dismiss request moves an open card into its exit and leaves every other phase alone, so a
 * second request during that exit cannot dismiss twice.
 */
internal fun ProfileCardPhase.dismissRequested(): ProfileCardPhase =
    if (this == ProfileCardPhase.Open) ProfileCardPhase.Closing else this

/**
 * DESIGN §6.2, §11: the shell page transition's shared scope and its visibility scope, provided
 * to the pages inside [LiftingShell]. Null outside the shell, where previews and the screens'
 * Robolectric renders keep their resting look.
 */
internal val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

internal val LocalAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * DESIGN §11: what the two ends of a shared cover remember while composed — each side's resting
 * corner radius under its key and role, and the page viewport the travelling cover is clipped to.
 */
internal class SharedCoverState {
    val radii = mutableStateMapOf<String, Dp>()
    var viewport: LayoutCoordinates? = null

    /** DESIGN §11: the detail end of the cover is in place, so its page may start travelling. */
    var detailCoverPlaced by mutableStateOf(false)
}

internal val LocalSharedCoverState = staticCompositionLocalOf<SharedCoverState?> { null }

/** DESIGN §11: which end of the category cover's travel a composable is. */
internal enum class CategoryCoverRole { Library, Detail }

/** DESIGN §11: one shared cover per category, the same key from the tile, the row and the detail. */
private fun categoryCoverKey(category: String): String = "category-cover-$category"

/** DESIGN §11: one end of a shared category cover: its shared-element modifier and body shape. */
internal class CategoryCover(
    val modifier: Modifier,
    val shape: Shape,
)

/**
 * DESIGN §11: one end of the category cover shared between the library's tile or row and the
 * detail's giant cover. The cover rides the page transition's bounds on the default spatial spec
 * while its painted corner radius morphs between the two ends' recorded radii; with no shell
 * above, the screen's own rounded surface keeps its resting shape. Inside the shell the body
 * paints unrounded and the animated clip shapes every corner, so the morph reads in both
 * directions rather than the body's resting radius masking the return.
 */
@Composable
internal fun categoryCover(
    category: String,
    role: CategoryCoverRole,
    cornerRadius: Dp,
): CategoryCover {
    val scope = LocalSharedTransitionScope.current
    val visibility = LocalAnimatedVisibilityScope.current
    val state = LocalSharedCoverState.current
    if (scope == null || visibility == null || state == null) {
        return CategoryCover(Modifier, RoundedCornerShape(cornerRadius))
    }
    val key = categoryCoverKey(category)
    val otherRole = if (role == CategoryCoverRole.Library) CategoryCoverRole.Detail else CategoryCoverRole.Library
    val record = "$key/$role"
    // Each side records the radius its cover rests at so the other side's morph knows where it
    // lands. A Grid/List switch briefly composes two library sources for one key; only the
    // composition whose own radius is still on record removes it on dispose.
    DisposableEffect(state, key, role, cornerRadius) {
        state.radii[record] = cornerRadius
        onDispose {
            if (state.radii[record] == cornerRadius) {
                state.radii.remove(record)
            }
        }
    }
    val otherRadius = state.radii["$key/$otherRole"] ?: cornerRadius
    val radius = visibility.transition.animateDp(
        transitionSpec = { AppMotion.defaultSpatialSpec<Dp>() },
        label = "categoryCoverCorner",
    ) { phase ->
        if (phase == EnterExitState.Visible) cornerRadius else otherRadius
    }
    val coverBounds = remember {
        BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }
    }
    val overlayClip = remember(state) { CoverOverlayClip(state) }
    val element = with(scope) {
        Modifier.sharedElement(
            rememberSharedContentState(key),
            visibility,
            boundsTransform = coverBounds,
            clipInOverlayDuringTransition = overlayClip,
        )
    }
    return CategoryCover(
        modifier = Modifier
            .onPlaced {
                overlayClip.element = it
                if (role == CategoryCoverRole.Detail) {
                    state.detailCoverPlaced = true
                }
            }
            .then(element)
            .graphicsLayer {
                shape = RoundedCornerShape(radius.value)
                clip = true
            },
        shape = RectangleShape,
    )
}

/**
 * DESIGN §11: clips the travelling cover to the page viewport and, where its source is partly
 * scrolled out, to the source's visible bounds — the reference's `ScrollContainerOverlayClip`
 * with no carousel mask to account for.
 */
private class CoverOverlayClip(
    private val state: SharedCoverState,
) : SharedTransitionScope.OverlayClip {
    var element: LayoutCoordinates? = null

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path? {
        val viewport = state.viewport?.takeIf { it.isAttached } ?: return null
        val resting = element?.takeIf { it.isAttached } ?: return null
        val full = viewport.localBoundingBoxOf(resting, clipBounds = false)
        val visible = viewport.localBoundingBoxOf(resting)
        val viewportBounds = Rect(
            left = 0f,
            top = 0f,
            right = viewport.size.width.toFloat(),
            bottom = viewport.size.height.toFloat(),
        )
        val clip = coverOverlayBounds(bounds, full, visible).intersect(viewportBounds)
        if (clip.isEmpty) return Path()
        return Path().apply { addRect(clip) }
    }
}

/** DESIGN §11: trims the travelling cover where its source's scroll has hidden part of it. */
private fun coverOverlayBounds(
    bounds: Rect,
    resting: Rect,
    visible: Rect,
): Rect {
    val verticalDistance = maxOf(0f, resting.top - bounds.center.y, bounds.center.y - resting.bottom)
    val horizontalDistance = maxOf(0f, resting.left - bounds.center.x, bounds.center.x - resting.right)
    return Rect(
        bounds.left + maxOf(0f, visible.left - resting.left - maxOf(abs(bounds.left - resting.left), verticalDistance)),
        bounds.top + maxOf(0f, visible.top - resting.top - maxOf(abs(bounds.top - resting.top), horizontalDistance)),
        bounds.right - maxOf(0f, resting.right - visible.right - maxOf(abs(bounds.right - resting.right), verticalDistance)),
        bounds.bottom - maxOf(0f, resting.bottom - visible.bottom - maxOf(abs(bounds.bottom - resting.bottom), horizontalDistance)),
    )
}

/**
 * The phone shell: a static top bar with the page title and an account action on
 * `surfaceContainer`, then the page, and a flat four-tab bar pinned to the bottom with one tab
 * per [Destination]. The page area cross-fades when the selected tab changes; a route pushed on
 * [RouteStackSaver]'s stack covers the tabs, hides both chrome pieces, and back pops one.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalDeferredTransitionApi::class,
)
@Composable
fun LiftingShell(
    themeMode: ThemeMode = ThemeMode.System,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    materialYou: Boolean = true,
    onMaterialYouChange: (Boolean) -> Unit = {},
    themeColour: Int = DefaultThemeColour,
    onThemeColourChange: (Int) -> Unit = {},
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
    onPaletteStyleChange: (PaletteStyleOption) -> Unit = {},
    updateAutoCheck: Boolean = false,
    onUpdateAutoCheckChange: (Boolean) -> Unit = {},
    updateDevBuilds: Boolean = false,
    onUpdateDevBuildsChange: (Boolean) -> Unit = {},
    updateLastCheck: Long = 0L,
    onUpdateLastCheckChange: (Long) -> Unit = {},
) {
    var selectedOrdinal by rememberSaveable { mutableIntStateOf(0) }
    val destination = Destination.entries[selectedOrdinal]
    var profilePhase by rememberSaveable { mutableStateOf(ProfileCardPhase.Closed) }
    // The tab page keeps its own rememberSaveable state across a pushed route and back.
    val tabState = rememberSaveableStateHolder()

    val session = rememberSaveable(saver = SessionSaver) { mutableStateListOf<SessionLift>() }
    val routeStack = rememberSaveable(saver = RouteStackSaver) { mutableStateListOf<Route>() }
    // DESIGN §11: the page transition's shared cover memory, clipped to the page viewport.
    val sharedCoverState = remember { SharedCoverState() }
    // DESIGN §11: the page cross-fade is a deferred transition, so a category push can hold the
    // target page while its shared cover is composed and measured, and start the cover at the
    // tapped tile instead of mid-flight.
    val targetPage = if (routeStack.isEmpty()) Page.Tab(destination) else Page.Route(routeStack.last())
    val pageState = remember { DeferredTransitionState<Page>(targetPage) }
    val pageTransition = rememberTransition(pageState, label = "page")
    LaunchedEffect(targetPage) {
        if (targetPage == pageState.targetState) {
            // A back before the deferred push starts drops the pending page.
            pageState.animateTo(targetPage)
            return@LaunchedEffect
        }
        if (
            targetPage is Page.Route &&
            targetPage.route is Route.ExerciseCategory &&
            pageState.currentState is Page.Tab
        ) {
            sharedCoverState.detailCoverPlaced = false
            pageState.defer(targetPage)
            snapshotFlow { sharedCoverState.detailCoverPlaced }.first { it }
        }
        pageState.animateTo(targetPage)
    }

    // Compose 1.12.1 only re-measures a shared element's approach content when the approach
    // pass runs; with DESIGN §11's fixed page box nothing asks for that pass while the bounds
    // animation plays, so the target cover would otherwise keep its resting 1:1 size under the
    // travelling clip instead of growing into it. Tick the approach pass every frame while the
    // page transition runs so the overlay re-measures to the animated bounds; the lookahead
    // (the target bounds) and the main pass (the drawing) are untouched.
    val coverTravelRunning = pageState.currentState != pageState.targetState
    var coverRemeasureTick by remember { mutableStateOf(0) }
    LaunchedEffect(coverTravelRunning) {
        if (coverTravelRunning) {
            while (true) {
                withFrameNanos { }
                coverRemeasureTick++
            }
        } else {
            coverRemeasureTick = 0
        }
    }

    // `buildConfig` is off, so the version comes from the package manager once: the Info hero's
    // chip, the Updates screen's sentence and the newer-than comparison all read this one name.
    val context = LocalContext.current
    val versionName = remember(context) { appVersionName(context) }
    // The packaged catalogue is static, so the shell's one load feeds the library and the
    // category detail both.
    val exercises = remember(context) { Exercises.load(context) }

    // The update check's memory: the settled state, the last payload it loaded and the moment a
    // check started. Plain remember, so it lives as long as the process and is written nowhere.
    val scope = rememberCoroutineScope()
    var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    // The last answer a check settled on, kept beside the live state so the details page can hold
    // its tiles and its control still while a new check runs over them.
    var settledUpdate by remember { mutableStateOf<UpdateState?>(null) }
    var updateReleases by remember { mutableStateOf<List<Release>>(emptyList()) }
    // The release the check found waiting, so the shell starts the download on the same release
    // the page announces without re-deriving it from the label.
    var pendingRelease by remember { mutableStateOf<Release?>(null) }
    var lastUpdateCheck by remember { mutableLongStateOf(0L) }

    // The download, the install report and the unknown-sources gate live in the shell's own
    // memory the way the check does: plain remember, and the APK cache is the only disk write.
    var downloadState by remember { mutableStateOf<DownloadState>(DownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    val installReport = InstallReports.report
    var canInstall by remember { mutableStateOf(context.packageManager.canRequestPackageInstalls()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstall = context.packageManager.canRequestPackageInstalls()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // One check at a time, and the hour's stamp is written when it starts rather than when it
    // answers, so the switch's "at most once an hour" holds even for an hour whose check failed.
    // The persisted last-successful stamp is a different number: it moves only on a loaded answer.
    fun runUpdateCheck() {
        if (updateState == UpdateState.Checking) return
        updateState = UpdateState.Checking
        lastUpdateCheck = System.currentTimeMillis()
        scope.launch {
            val result = fetchReleases(updateDevBuilds)
            val settled = when (result) {
                is FeedResult.Loaded -> {
                    updateReleases = result.releases
                    val installed = installedBuild(context)
                    val pending = result.releases.firstOrNull { release ->
                        if (release.prerelease) {
                            isPrereleaseNewer(release, installed.sha256, installed.updatedAt)
                        } else {
                            versionName?.let { isNewer(release.version, it) } ?: false
                        }
                    }
                    pendingRelease = pending
                    if (pending == null) {
                        UpdateState.UpToDate
                    } else {
                        UpdateState.Available(
                            label = if (pending.prerelease) {
                                pending.name.ifEmpty { pending.version }
                            } else {
                                pending.version
                            },
                            prerelease = pending.prerelease,
                        )
                    }
                }

                FeedResult.Failed -> UpdateState.Failed
            }
            updateState = settled
            settledUpdate = settled
            lastCheckStamp(result, System.currentTimeMillis())?.let(onUpdateLastCheckChange)
        }
    }

    // One download at a time: a tap while one runs does nothing, and a new attempt clears the
    // previous install report so its failure never shows over the new one.
    fun startDownload() {
        val release = pendingRelease ?: return
        if (downloadJob?.isActive == true) return
        InstallReports.clear()
        downloadState = DownloadState.Running(0L, release.assetSize)
        downloadJob = scope.launch {
            val job = coroutineContext[Job]
            downloadState = downloadUpdate(context, release) { running ->
                // A chunk can land after Cancel already reset the page; only an active attempt
                // may move the progress back onto the screen.
                if (job?.isActive == true) downloadState = running
            }
            if (job?.isActive == true) downloadJob = null
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        downloadState = DownloadState.Idle
    }

    fun startInstall() {
        val ready = downloadState as? DownloadState.Ready ?: return
        InstallReports.clear()
        scope.launch {
            if (!installUpdate(context, ready.file)) {
                InstallReports.record(InstallReport.Failed(InstallFailure.Other))
            }
        }
    }

    // Back pops one route; with an empty stack the shell leaves it to the platform, so the
    // profile dialog keeps its own dismissal.
    BackHandler(enabled = routeStack.isNotEmpty()) {
        routeStack.removeAt(routeStack.lastIndex)
    }

    // DESIGN §9: the bar leaves while a route is open and the page takes its height in the same
    // motion.
    val bottomInset by animateDpAsState(
        targetValue = if (pageState.targetState is Page.Tab) Metrics.navBarHeight + Spacing.xxs else 0.dp,
        animationSpec = AppMotion.defaultSpatialSpec(),
        label = "pageBottomInset",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        // DESIGN §9 + §11: the bar is composed before the page so it leads the semantics order
        // (title and account before the page), and it leaves and returns on the page
        // transition's own fade instead of vanishing in the frame a route changes. It sits
        // behind the page; the page's top inset is transparent, so the bar still paints the top
        // at rest.
        AnimatedVisibility(
            visible = pageState.targetState is Page.Tab,
            enter = fadeIn(animationSpec = AppMotion.fastEffectsSpec<Float>()),
            exit = fadeOut(animationSpec = AppMotion.fastEffectsSpec<Float>()),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            TopBar(
                destination = destination,
                onProfileClick = { profilePhase = ProfileCardPhase.Open },
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                    )
                    .windowInsetsPadding(
                        WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                )
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            // DESIGN §6.2: the page area cross-fades, scale and fade mirrored in and out, with
            // the shared cover travelling above the fade on the page transition's scopes.
            SharedTransitionLayout(
                modifier = Modifier
                    .weight(1f)
                    .onPlaced { sharedCoverState.viewport = it },
            ) {
                val sharedScope = this
                pageTransition.DeferredAnimatedContent(
                    transitionSpec = {
                        fadeIn(animationSpec = AppMotion.fastEffectsSpec<Float>()) +
                            scaleIn(
                                animationSpec = AppMotion.fastSpatialSpec<Float>(),
                                initialScale = PageTransitionScale,
                            ) togetherWith
                            fadeOut(animationSpec = AppMotion.fastEffectsSpec<Float>()) +
                            scaleOut(
                                animationSpec = AppMotion.fastSpatialSpec<Float>(),
                                targetScale = PageTransitionScale,
                            )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .approachLayout(
                            isMeasurementApproachInProgress = { coverTravelRunning },
                            approachMeasure = { measurable, constraints ->
                                val nudge = if (
                                    constraints.hasBoundedWidth &&
                                        constraints.maxWidth > 0
                                ) {
                                    coverRemeasureTick and 1
                                } else {
                                    0
                                }
                                val placeable = measurable.measure(
                                    constraints.copy(
                                        minWidth = 0,
                                        maxWidth = constraints.maxWidth - nudge,
                                    ),
                                )
                                layout(placeable.width, placeable.height) {
                                    placeable.place(0, 0)
                                }
                            },
                        ),
                ) { page ->
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides sharedScope,
                        LocalAnimatedVisibilityScope provides this,
                        LocalSharedCoverState provides sharedCoverState,
                    ) {
                        when (page) {
                            is Page.Tab -> tabState.SaveableStateProvider(page.destination.name) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(
                                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
                                        )
                                        // DESIGN §11: the top bar and nav bar insets sit inside
                                        // the page transition, so its box (and the shared cover's
                                        // origin) stays put while the chrome comes and goes.
                                        .padding(
                                            start = Spacing.screenHorizontal,
                                            top = Metrics.topBarHeight + if (
                                                page.destination == Destination.Exercises
                                            ) {
                                                0.dp
                                            } else {
                                                Spacing.xs
                                            },
                                            end = Spacing.screenHorizontal,
                                            // The spatial spring overshoots its target, so the
                                            // zero end is clamped rather than handed to padding as
                                            // a negative value.
                                            bottom = maxOf(bottomInset, 0.dp),
                                        ),
                                ) {
                                    when (page.destination) {
                                        Destination.Home -> TodayScreen(
                                            session = session,
                                            onRequestAddLift = {
                                                selectedOrdinal = Destination.Exercises.ordinal
                                            },
                                            onLogSet = { lift -> session.logSet(lift) },
                                            modifier = Modifier.fillMaxSize(),
                                        )

                                        Destination.Plan -> PlanScreen(
                                            modifier = Modifier.fillMaxSize(),
                                        )

                                        Destination.Comp -> CompScreen(
                                            modifier = Modifier.fillMaxSize(),
                                        )

                                        Destination.Exercises -> LiftsScreen(
                                            exercises = exercises,
                                            onOpenCategory = { category ->
                                                routeStack.add(Route.ExerciseCategory(category))
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                            }

                            is Page.Route -> when (page.route) {
                                Route.Settings -> {
                                    // The query is the hub's own transient state: it lives as long
                                    // as the page does and is never written anywhere.
                                    var query by remember { mutableStateOf("") }
                                    SettingsScreen(
                                        query = query,
                                        onQueryChange = { query = it },
                                        updateDescription = updateStatusDescription(
                                            updateState,
                                            versionName,
                                        ),
                                        onOpenAppearance = { routeStack.add(Route.Appearance) },
                                        onOpenUpdates = { routeStack.add(Route.Updates) },
                                        onOpenInfo = { routeStack.add(Route.Info) },
                                        onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                Route.Appearance -> AppearanceScreen(
                                    themeMode = themeMode,
                                    onThemeModeChange = onThemeModeChange,
                                    materialYou = materialYou,
                                    onMaterialYouChange = onMaterialYouChange,
                                    themeColour = themeColour,
                                    onThemeColourChange = onThemeColourChange,
                                    paletteStyle = paletteStyle,
                                    onPaletteStyleChange = onPaletteStyleChange,
                                    onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                    modifier = Modifier.fillMaxSize(),
                                )

                                Route.Info -> {
                                    val creatorAvatar = rememberCreatorAvatar()
                                    InfoScreen(
                                        versionName = versionName,
                                        creatorAvatar = creatorAvatar,
                                        onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                Route.Updates -> {
                                    // The screen opens only the check the switch allows, at most once
                                    // the throttle's hour; its stamp is written as the check starts.
                                    LaunchedEffect(Unit) {
                                        val sinceLastCheck =
                                            System.currentTimeMillis() - lastUpdateCheck
                                        if (updateAutoCheck && sinceLastCheck > UpdateCheckIntervalMs) {
                                            runUpdateCheck()
                                        }
                                    }
                                    UpdatesScreen(
                                        state = updateState,
                                        versionName = versionName,
                                        releases = updateReleases,
                                        autoCheck = updateAutoCheck,
                                        onAutoCheckChange = onUpdateAutoCheckChange,
                                        devBuilds = updateDevBuilds,
                                        onDevBuildsChange = onUpdateDevBuildsChange,
                                        onOpenDetails = { routeStack.add(Route.UpdateDetails) },
                                        onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                Route.UpdateDetails -> UpdateDetailsScreen(
                                    state = updateState,
                                    settledState = settledUpdate,
                                    versionName = versionName,
                                    releases = updateReleases,
                                    lastCheck = updateLastCheck,
                                    onCheck = { runUpdateCheck() },
                                    onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                    modifier = Modifier.fillMaxSize(),
                                    download = downloadState,
                                    installReport = installReport,
                                    canInstall = canInstall,
                                    onDownload = { startDownload() },
                                    onCancelDownload = { cancelDownload() },
                                    onInstall = { startInstall() },
                                )

                                is Route.ExerciseCategory -> ExerciseCategoryScreen(
                                    category = page.route.category,
                                    exercises = exercises,
                                    onBack = { routeStack.removeAt(routeStack.lastIndex) },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = pageState.targetState is Page.Tab,
            enter = expandVertically(
                animationSpec = AppMotion.defaultSpatialSpec(),
                expandFrom = Alignment.Bottom,
            ),
            exit = shrinkVertically(
                animationSpec = AppMotion.defaultSpatialSpec(),
                shrinkTowards = Alignment.Bottom,
            ),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            NavBar(
                destination = destination,
                onSelect = { selectedOrdinal = it.ordinal },
            )
        }

        // The card stays composed through its exit and only the dialog's completion closes it.
        if (profilePhase != ProfileCardPhase.Closed) {
            ProfileCardDialog(
                closing = profilePhase == ProfileCardPhase.Closing,
                onDismissRequest = { profilePhase = profilePhase.dismissRequested() },
                onOpenSettings = {
                    routeStack.add(Route.Settings)
                    profilePhase = ProfileCardPhase.Closing
                },
                onDismissed = { profilePhase = ProfileCardPhase.Closed },
            )
        }
    }
}

/**
 * DESIGN §11: the static top bar. The surface runs to the window's top edge and covers the
 * status-bar strip, while the row below it holds the page title at the left and the one account
 * action at the right. No scroll behaviour, no logo, no elevation.
 */
@Composable
private fun TopBar(
    destination: Destination,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .fillMaxWidth()
                .height(Metrics.topBarHeight)
                .padding(horizontal = Spacing.screenHorizontal),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(destination.title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.size(Metrics.touchTarget),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = stringResource(R.string.profile),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(Metrics.iconSize),
                )
            }
        }
    }
}

/** DESIGN §6.2: a page enters and leaves at 0.96 of its size, scaled about its centre. */
private const val PageTransitionScale = 0.96f

/** The switch's "at most once an hour" promise, written as the interval the shell keeps. */
private const val UpdateCheckIntervalMs = 3_600_000L

/**
 * The session survives rotation and process death. Only the lift name and the two counts are
 * stored; the catalog is the source of truth for everything else.
 */
private val SessionSaver = listSaver<MutableList<SessionLift>, Any>(
    save = { list -> list.flatMap { listOf(it.lift.name, it.loggedSets, it.plannedSets) } },
    restore = { flat ->
        mutableStateListOf<SessionLift>().apply {
            flat.chunked(3).forEach { chunk ->
                val lift = Lifts.catalog.firstOrNull { it.name == chunk[0] as String }
                if (lift != null) {
                    add(
                        SessionLift(
                            lift = lift,
                            plannedSets = chunk[2] as Int,
                            loggedSets = chunk[1] as Int,
                        ),
                    )
                }
            }
        }
    },
)

private fun MutableList<SessionLift>.logSet(lift: Lift) {
    val index = indexOfFirst { it.lift.name == lift.name }
    if (index >= 0) {
        val entry = this[index]
        if (entry.loggedSets < entry.plannedSets) {
            this[index] = entry.copy(loggedSets = entry.loggedSets + 1)
        }
    }
}

@Composable
private fun NavBar(
    destination: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    heldTab: Destination? = null,
    heldInteractionSource: MutableInteractionSource? = null,
) {
    // The bar is the page: full width on `surface`, no fill, no shadow and no margins.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(Metrics.navBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Destination.entries.forEach { entry ->
            NavTab(
                entry = entry,
                selected = entry == destination,
                onClick = { onSelect(entry) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                interactionSource = if (entry == heldTab) heldInteractionSource else null,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NavTab(
    entry: Destination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val haptics = LocalAppHaptics.current
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val hovered by source.collectIsHoveredAsState()
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.defaultSpatialSpec<Color>(),
        label = "navIcon",
    )
    // The selection tint rides the capsule's own spec, so the icon, the label and the pill settle
    // together.
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.defaultSpatialSpec<Color>(),
        label = "navLabel",
    )
    // The scheme's spatial spring narrows the capsule toward its centre as it fades, in both
    // directions. Its box is always in the layout, so the selection never shifts icon or label.
    val capsuleProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = AppMotion.defaultSpatialSpec<Float>(),
        label = "navCapsule",
    )
    // Press, focus and hover paint inside the capsule, independent of the capsule's own fill,
    // so an unselected tab answers a finger too. The spring's overshoot is clamped away.
    val pressLayerColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed || focused || hovered) 1f else 0f,
        animationSpec = AppSprings.press,
        label = "navPressLayer",
    )
    // One float swaps the two glyphs: the outgoing one fades and shrinks out in place while the
    // incoming one fades and grows in, so the box never changes size.
    val glyphProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = AppMotion.defaultSpatialSpec<Float>(),
        label = "navGlyph",
    )

    Column(
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = source,
            indication = null,
            role = Role.Tab,
            onClick = {
                // The tap is accepted here, and AppHaptic.Tap is the lightest event: the call has
                // no visible output.
                haptics.perform(AppHaptic.Tap)
                onClick()
            },
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = Metrics.navIconLabelGap,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        Box(
            modifier = Modifier.size(Metrics.navCapsuleWidth, Metrics.navCapsuleHeight),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(
                        width = Metrics.navCapsuleWidth * capsuleProgress,
                        height = Metrics.navCapsuleHeight,
                    )
                    .graphicsLayer {
                        alpha = capsuleProgress
                    }
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color = pressLayerColor.copy(
                            alpha = (pressProgress * Metrics.navPressLayerAlpha).coerceIn(0f, 1f),
                        ),
                        shape = CircleShape,
                    ),
            )
            Box(
                modifier = Modifier.size(Metrics.iconSize),
                contentAlignment = Alignment.Center,
            ) {
                TabGlyph(
                    icon = entry.outlinedIcon,
                    tint = iconColor,
                    modifier = Modifier.graphicsLayer {
                        alpha = 1f - glyphProgress
                        scaleX = 1f - (1f - Metrics.navGlyphSwapScale) * glyphProgress
                        scaleY = 1f - (1f - Metrics.navGlyphSwapScale) * glyphProgress
                    },
                )
                TabGlyph(
                    icon = entry.filledIcon,
                    tint = iconColor,
                    modifier = Modifier.graphicsLayer {
                        alpha = glyphProgress
                        scaleX = Metrics.navGlyphSwapScale +
                            (1f - Metrics.navGlyphSwapScale) * glyphProgress
                        scaleY = Metrics.navGlyphSwapScale +
                            (1f - Metrics.navGlyphSwapScale) * glyphProgress
                    },
                )
            }
        }
        Text(
            text = stringResource(entry.label),
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TabGlyph(icon: TabIcon, tint: Color, modifier: Modifier = Modifier) {
    when (icon) {
        is TabIcon.Vector -> Icon(
            imageVector = icon.image,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(Metrics.iconSize),
        )

        is TabIcon.Drawable -> Icon(
            painter = painterResource(icon.id),
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(Metrics.iconSize),
        )
    }
}

/**
 * The shell's full-size surface, for previews. The preview renderer leaves initial focus on
 * the first focusable node and paints its state layer, so this takes that focus and the bar
 * renders in its own colours.
 */
@Composable
private fun PreviewSurface(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .focusable(),
        content = content,
    )
}

@Composable
private fun BarPreview(destination: Destination) {
    PreviewSurface {
        NavBar(
            destination = destination,
            onSelect = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun HeldBarPreview(destination: Destination, held: Destination) {
    val heldInteractionSource = remember { MutableInteractionSource() }
    LaunchedEffect(heldInteractionSource) {
        // The source has no replay: wait a frame so the tab's collector is listening before
        // the press is emitted.
        withFrameNanos { }
        heldInteractionSource.emit(PressInteraction.Press(Offset.Zero))
    }
    PreviewSurface {
        NavBar(
            destination = destination,
            onSelect = {},
            modifier = Modifier.align(Alignment.BottomCenter),
            heldTab = held,
            heldInteractionSource = heldInteractionSource,
        )
    }
}

@Composable
private fun TopBarPreview(destination: Destination) {
    PreviewSurface {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(destination = destination, onProfileClick = {})
        }
    }
}

@Preview(name = "Nav bar light, Home", showBackground = true)
@Composable
private fun NavBarLightHomePreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Home)
    }
}

@Preview(name = "Nav bar light, Plan", showBackground = true)
@Composable
private fun NavBarLightPlanPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Plan)
    }
}

@Preview(name = "Nav bar light, Comp", showBackground = true)
@Composable
private fun NavBarLightCompPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Comp)
    }
}

@Preview(name = "Nav bar light, Exercises", showBackground = true)
@Composable
private fun NavBarLightExercisesPreview() {
    LiftingHubTheme(darkTheme = false) {
        BarPreview(destination = Destination.Exercises)
    }
}

@Preview(name = "Nav bar dark, Home", showBackground = true)
@Composable
private fun NavBarDarkHomePreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Home)
    }
}

@Preview(name = "Nav bar dark, Plan", showBackground = true)
@Composable
private fun NavBarDarkPlanPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Plan)
    }
}

@Preview(name = "Nav bar dark, Comp", showBackground = true)
@Composable
private fun NavBarDarkCompPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Comp)
    }
}

@Preview(name = "Nav bar dark, Exercises", showBackground = true)
@Composable
private fun NavBarDarkExercisesPreview() {
    LiftingHubTheme(darkTheme = true) {
        BarPreview(destination = Destination.Exercises)
    }
}

@Preview(name = "Nav bar light, Plan pressed", showBackground = true)
@Composable
private fun NavBarLightPlanPressedPreview() {
    LiftingHubTheme(darkTheme = false) {
        HeldBarPreview(destination = Destination.Home, held = Destination.Plan)
    }
}

@Preview(name = "Nav bar dark, Plan pressed", showBackground = true)
@Composable
private fun NavBarDarkPlanPressedPreview() {
    LiftingHubTheme(darkTheme = true) {
        HeldBarPreview(destination = Destination.Plan, held = Destination.Plan)
    }
}

@Preview(name = "Shell light", showBackground = true)
@Composable
private fun ShellLightPreview() {
    LiftingHubTheme(darkTheme = false) {
        PreviewSurface {
            LiftingShell()
        }
    }
}

@Preview(name = "Top bar light, Home", showBackground = true)
@Composable
private fun TopBarLightHomePreview() {
    LiftingHubTheme(darkTheme = false) {
        TopBarPreview(destination = Destination.Home)
    }
}

@Preview(name = "Top bar dark, Home", showBackground = true)
@Composable
private fun TopBarDarkHomePreview() {
    LiftingHubTheme(darkTheme = true) {
        TopBarPreview(destination = Destination.Home)
    }
}

@Preview(name = "Top bar light, Comp", showBackground = true)
@Composable
private fun TopBarLightCompPreview() {
    LiftingHubTheme(darkTheme = false) {
        TopBarPreview(destination = Destination.Comp)
    }
}
