package com.hongguo.android

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.couiVerticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hongguo.android.ui.coui.rememberPageBackdrop
import com.hongguo.android.ui.coui.rememberPopupMaterialBlur
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.TopAppBarGlow
import io.github.suqi8.coui.kmp.blur.ViewBlurStyle
import io.github.suqi8.coui.kmp.blur.couiViewBlur
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController
import java.util.Locale

internal data class ReleaseNoteSection(
    val title: String?,
    val items: List<String>,
)

/** Parses Markdown changelog headings (### 新增 / ### 优化 / ### 修复) into structured display groups. */
internal fun parseUpdateNotes(raw: String): List<ReleaseNoteSection> {
    if (raw.isBlank()) return emptyList()
    val sections = mutableListOf<ReleaseNoteSection>()
    var currentTitle: String? = null
    val currentItems = mutableListOf<String>()

    fun flush() {
        if (currentItems.isNotEmpty()) {
            sections += ReleaseNoteSection(currentTitle, currentItems.toList())
            currentItems.clear()
        }
    }

    raw.lineSequence().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return@forEach
        if (trimmed.startsWith("#")) {
            flush()
            currentTitle = trimmed.trimStart('#').trim().ifEmpty { null }
        } else {
            val cleaned = trimmed
                .removePrefix("- ")
                .removePrefix("* ")
                .removePrefix("• ")
                .trim()
            if (cleaned.isNotEmpty()) currentItems += cleaned
        }
    }
    flush()
    return sections
}

/** A background transfer can ask for installation even when the update page is closed. */
@Composable
internal fun UpdateInstallLifecycle(state: UpdateUiState, model: UpdateViewModel, activity: Activity, deferred: Boolean = false) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, model, activity, deferred) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && !deferred) model.onResume(activity)
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && !deferred) model.onResume(activity)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state.pendingAutoInstall, state.downloadedFile, deferred) {
        if (!deferred && state.pendingAutoInstall && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            model.deliverPendingAutoInstall(activity)
        }
    }
}

// The updater artwork is deliberately dark in both themes. These colors belong to that artwork,
// its glass tint and its blue download capsule; the rest of the app keeps its usual COUI palette.
private val UpdateNight = Color(0xFF101023)
private val UpdatePanelTint = Color(0xFF161523)
private val UpdateButtonBlue = Color(0xFF0B77DF)
private val UpdatePanelShape = RoundedCornerShape(28.dp)
private val UpdatePanelBlur = ViewBlurStyle(
    blurRadiusPx = 30f,
    layer1 = UpdatePanelTint.copy(alpha = .53f), mode1 = BlendMode.SrcOver,
    layer2 = Color.Transparent, mode2 = BlendMode.SrcOver,
)
private val UpdateWidth = 540.dp

@Composable
internal fun UpdatePage(
    state: UpdateUiState,
    model: UpdateViewModel,
    activity: Activity,
    snackbarHostState: SnackbarHostState? = null,
    active: Boolean = true,
) {
    val theme = remember { ThemeController(colorSchemeMode = ColorSchemeMode.Dark) }
    COUITheme(theme) {
        UpdatePageContent(state, model, activity, snackbarHostState, active, model::dismiss)
    }
}

@Composable
private fun UpdatePageContent(
    state: UpdateUiState,
    model: UpdateViewModel,
    activity: Activity,
    snackbarHostState: SnackbarHostState?,
    active: Boolean,
    onDismiss: () -> Unit,
) {
    val readOnlyRelease = state.publishedRelease?.takeUnless { state.canInstallOfficialUpdates }
    val displayedRelease = state.update ?: readOnlyRelease
    val sections = remember(displayedRelease?.notes) { parseUpdateNotes(displayedRelease?.notes.orEmpty()) }
    val showPanel = displayedRelease != null || state.error != null
    val scroll = rememberScrollState()
    val scrolled by remember(scroll) { derivedStateOf { scroll.value > 0 } }
    var headerHeight by remember { mutableStateOf(0) }
    var footerHeight by remember { mutableStateOf(0) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showRoutes by rememberSaveable { mutableStateOf(false) }
    val artwork = rememberPageBackdrop()
    val page = rememberPageBackdrop()
    val popupMaterial = rememberPopupMaterialBlur(page)
    val showFooter = !state.checking && (state.error != null || state.update != null || state.downloading)
    val topInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
    val horizontalInsets = topInsets.union(bottomInsets).only(WindowInsetsSides.Horizontal)
    val density = LocalDensity.current

    fun closeMenu() {
        showMenu = false
        showRoutes = false
    }
    BackHandler(enabled = active) { if (showMenu) closeMenu() else onDismiss() }
    Scaffold(
        modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }.testTag("update_page"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = UpdateNight,
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it) } },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val headerSpace = with(density) { headerHeight.toDp() }.takeIf { it > 0.dp }
                ?: (topInsets.asPaddingValues().calculateTopPadding() + 54.dp)
            val heroHeight = (maxHeight * .429f - headerSpace - 8.dp).coerceIn(142.dp, 340.dp)
            val blurHeightLimit = with(density) { maxHeight.roundToPx() }
            val heroCenterShift = (heroHeight * .09f).coerceAtMost(26.dp)
            val bottomSpace = if (showFooter) with(density) { footerHeight.toDp() }.coerceAtLeast(84.dp)
                else bottomInsets.asPaddingValues().calculateBottomPadding()

            // The page backdrop records from the first frame, not only once the page is
            // scrolled or the menu opens: the toolbar glow and the menu's popup blur both
            // sample it, and a layer that starts recording late shows an empty first frame.
            Box(Modifier.fillMaxSize().then(if (page != null) Modifier.layerBackdrop(page) else Modifier)) {
                Image(
                    painterResource(R.drawable.update_aurora), contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize().then(if (artwork != null && showPanel) Modifier.layerBackdrop(artwork) else Modifier),
                )
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxSize().windowInsetsPadding(horizontalInsets)
                        // The nested-scroll variant also receives drags when the page fits entirely.
                        .couiVerticalScroll(scroll)
                        .padding(top = headerSpace, bottom = bottomSpace + 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.widthIn(max = UpdateWidth).fillMaxWidth().height(heroHeight)
                            .padding(bottom = heroCenterShift * 2),
                        contentAlignment = Alignment.Center,
                    ) { UpdateHero() }
                    if (!showPanel) UpdateCurrentVersion(state)
                    AnimatedVisibility(
                        visible = showPanel,
                        enter = fadeIn(tween(200)) + expandVertically(tween(260)),
                        exit = fadeOut(tween(100)),
                    ) {
                        UpdateInfoPanel(state, displayedRelease, sections, model, artwork, blurHeightLimit)
                    }
                }
            }

            val shade by animateFloatAsState(if (scrolled) 1f else 0f, label = "update toolbar")
            // With a page backdrop the toolbar wears the COUI progressive glow: the blur
            // ramps with the scroll offset (fully revealed after 30.dp) instead of snapping
            // to a fixed sampled blur the moment the page moves. Without a backdrop (blur
            // unavailable) it falls back to the animated night shade, as before.
            Box(Modifier.fillMaxWidth()
                .then(if (page == null) Modifier.background(UpdateNight.copy(alpha = .94f * shade)) else Modifier)
                .onSizeChanged { headerHeight = it.height }) {
                if (page != null) {
                    TopAppBarGlow(
                        backdrop = page,
                        scrollOffsetPx = scroll.value.toFloat(),
                        isDark = true,
                        baseColor = UpdateNight,
                        enabled = true,
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.Center).widthIn(max = UpdateWidth).fillMaxWidth()
                        .windowInsetsPadding(topInsets.only(WindowInsetsSides.Top)).windowInsetsPadding(horizontalInsets)
                        .heightIn(min = 54.dp).padding(horizontal = 14.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiBackButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("coui_back"),
                        tint = Color.White,
                        description = stringResource(R.string.update_back),
                    )
                    Text(
                        stringResource(R.string.update_title), modifier = Modifier.weight(1f)
                            .padding(horizontal = 7.dp).semantics { heading() },
                        style = COUITheme.textStyles.bodyL.copy(fontSize = 20.sp),
                        fontWeight = FontWeight.SemiBold, color = Color.White,
                    )
                    Box {
                        UpdateToolbarButton(
                            Modifier.testTag("update_more"), { if (showMenu) closeMenu() else showMenu = true },
                            stringResource(R.string.update_more),
                        )
                        CompositionLocalProvider(LocalPopupMaterialBlur provides popupMaterial) {
                            UpdateMenu(state, model, showMenu, showRoutes, { showRoutes = true }, ::closeMenu)
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = showFooter,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(tween(210)), exit = fadeOut(tween(100)),
            ) {
                UpdateActions(
                    state, model, activity,
                    Modifier.onSizeChanged { footerHeight = it.height }
                        .windowInsetsPadding(bottomInsets.only(WindowInsetsSides.Bottom))
                        .windowInsetsPadding(horizontalInsets),
                )
            }
        }
    }
}

@Composable
private fun UpdateToolbarButton(modifier: Modifier, onClick: () -> Unit, description: String) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp), material = false) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .13f))
                .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = .06f), Color.White.copy(alpha = .16f))), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.update_more_vertical), description, Modifier.size(24.dp), tint = Color.White)
        }
    }
}

/**
 * The hero number is the app's own base version, derived from the same version name the
 * page shows as 当前版本： "0.8.7-COUI-ui-preview.7" -> "0.8.7". It must never again be a
 * design-system version number borrowed from the ColorOS system update page.
 */
internal fun updateHeroVersion(versionName: String = BuildConfig.VERSION_NAME): String =
    versionName.takeWhile { it.isDigit() || it == '.' }.trimEnd('.').ifEmpty { versionName }

@Composable
private fun UpdateHero() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = updateHeroVersion(),
            style = COUITheme.textStyles.headlineL.copy(fontSize = 64.sp, lineHeight = 72.sp),
            fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.testTag("update_hero"),
        )
        Text(
            stringResource(R.string.update_hero_app),
            style = COUITheme.textStyles.description.copy(fontSize = 12.sp, lineHeight = 16.sp), color = Color.White,
        )
    }
}

@Composable
private fun UpdateCurrentVersion(state: UpdateUiState) {
    Column(
        Modifier.widthIn(max = UpdateWidth).padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.update_current_version, BuildConfig.VERSION_NAME),
            modifier = Modifier.testTag("update_version"), color = Color.White, textAlign = TextAlign.Center,
            style = COUITheme.textStyles.bodyS,
        )
        if (state.checking) CircularProgressIndicator(size = 20.dp)
        Text(
            if (state.checking) stringResource(R.string.update_checking) else state.status.ifBlank { stringResource(R.string.update_not_checked) },
            style = COUITheme.textStyles.description, color = Color.White.copy(alpha = .9f), textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun UpdateInfoPanel(
    state: UpdateUiState,
    release: AppUpdate?,
    sections: List<ReleaseNoteSection>,
    model: UpdateViewModel,
    artwork: LayerBackdrop?,
    blurHeightLimit: Int,
) {
    var panelHeight by remember { mutableStateOf(0) }
    // A long changelog must not allocate a blur layer taller than the window.
    val panel = if (artwork != null && panelHeight in 1..blurHeightLimit) {
        Modifier.couiViewBlur(artwork, UpdatePanelBlur, UpdatePanelShape)
    } else {
        Modifier.background(UpdatePanelTint.copy(alpha = .72f), UpdatePanelShape)
    }
    val styles = COUITheme.textStyles
    var notesExpanded by rememberSaveable(release?.versionCode) { mutableStateOf(true) }
    Column(
        Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = 18.dp)
            .onSizeChanged { panelHeight = it.height }.clip(UpdatePanelShape).then(panel).border(1.dp, Color.White.copy(alpha = .11f), UpdatePanelShape)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Text(stringResource(if (state.canInstallOfficialUpdates || release == null) R.string.update_software_version else R.string.update_published_version),
            style = styles.bodyL.copy(fontSize = 20.sp), color = Color.White,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        val size = release?.sizeBytes?.takeIf { it > 0 }?.let(::updateSize)
        Text(
            listOfNotNull(release?.versionName ?: BuildConfig.VERSION_NAME, size).joinToString(" | "),
            modifier = Modifier.padding(top = 4.dp).testTag("update_version"),
            style = styles.bodyS.copy(fontSize = 16.sp), color = Color.White.copy(alpha = .9f),
        )
        if (!state.canInstallOfficialUpdates && release != null) {
            Text(stringResource(R.string.update_published_preview_notice, BuildConfig.VERSION_NAME),
                modifier = Modifier.padding(top = 8.dp), style = styles.description,
                color = Color.White.copy(alpha = .78f))
        }
        if (state.installPermissionRequired || state.downloadedFile != null || state.error != null) {
            Spacer(Modifier.height(14.dp))
            when {
                state.installPermissionRequired -> Text(stringResource(R.string.update_permission_hint), style = styles.bodyS, color = Color.White)
                state.error != null -> UpdateError(state, model)
                else -> Text(state.status, style = styles.bodyS, color = Color.White)
            }
        }
        if (release != null && sections.isNotEmpty()) {
            val notesState = stringResource(if (notesExpanded) R.string.update_expanded else R.string.update_collapsed)
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .12f)))
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.update_notes), style = styles.bodyL.copy(fontSize = 20.sp),
                    color = Color.White, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(
                    onClick = { notesExpanded = !notesExpanded }, modifier = Modifier.size(40.dp)
                        .semantics { stateDescription = notesState }.testTag("update_notes_toggle"), material = false,
                ) {
                    Box(Modifier.size(34.dp).background(Color.White.copy(alpha = .08f), CircleShape), contentAlignment = Alignment.Center) {
                        UpdateChevron(if (notesExpanded) stringResource(R.string.update_collapse_notes) else stringResource(R.string.update_expand_notes), notesExpanded)
                    }
                }
            }
            AnimatedVisibility(
                visible = notesExpanded,
                enter = expandVertically(tween(260)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(230)) + fadeOut(tween(110)),
            ) { UpdateReleaseNotes(sections) }
        }
    }
}

@Composable
private fun UpdateChevron(label: String, expanded: Boolean) {
    val rotation by animateFloatAsState(if (expanded) 0f else 180f, tween(240), label = "release notes chevron")
    Icon(
        painterResource(R.drawable.update_chevron), contentDescription = label, tint = Color.White,
        modifier = Modifier.size(18.dp).rotate(rotation),
    )
}

@Composable
private fun UpdateReleaseNotes(sections: List<ReleaseNoteSection>) {
    val styles = COUITheme.textStyles
    Column(Modifier.fillMaxWidth().padding(top = 22.dp).testTag("update_notes"), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        sections.forEach { section ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                section.title?.let {
                    Text(it, style = styles.bodyS.copy(fontSize = 16.sp), color = Color.White, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() })
                }
                section.items.forEach { note ->
                    Row(Modifier.padding(start = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("•", color = Color.White.copy(alpha = .86f), style = styles.bodyS)
                        Text(note, color = Color.White.copy(alpha = .86f), style = styles.bodyS.copy(fontSize = 15.sp, lineHeight = 23.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateMenu(
    state: UpdateUiState,
    model: UpdateViewModel,
    show: Boolean,
    routes: Boolean,
    onOpenRoutes: () -> Unit,
    onClose: () -> Unit,
) {
    OverlayListPopup(
        show = show, alignment = PopupPositionProvider.Align.End, onDismissRequest = onClose,
        popupModifier = Modifier.widthIn(max = 260.dp), minWidth = 176.dp, renderInRootScaffold = false,
    ) {
        ListPopupColumn {
            if (routes) {
                Column(Modifier.selectableGroup()) {
                    UpdateSource.entries.forEach { source ->
                        val selected = state.source == source
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(selected, enabled = !state.downloading, role = Role.RadioButton) {
                                    model.selectSource(source)
                                    onClose()
                                }.testTag("update_source_${source.name.lowercase(Locale.ROOT)}")
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(source.label, Modifier.weight(1f), style = COUITheme.textStyles.bodyS)
                            if (selected) Icon(COUIIcons.Ok, null, Modifier.size(18.dp), tint = COUITheme.colorScheme.primary)
                        }
                    }
                }
            } else {
                if (!state.downloading) {
                    UpdateMenuItem(stringResource(R.string.update_routes), "update_route_toggle", onOpenRoutes)
                    if (!state.checking) UpdateMenuItem(stringResource(R.string.update_check), "update_check_again") {
                        onClose()
                        model.checkForUpdates()
                    }
                    if (!state.checking && state.update != null && state.downloadedFile == null) {
                        UpdateMenuItem(stringResource(R.string.update_background), "update_download_background") {
                            onClose()
                            model.downloadUpdateInBackground()
                        }
                    }
                } else {
                    UpdateMenuItem(stringResource(R.string.update_background), "update_menu_background") { onClose(); model.minimizeToBackground() }
                    UpdateMenuItem(stringResource(R.string.update_cancel), "update_menu_cancel") { onClose(); model.cancelDownload() }
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.update_automatic), Modifier.weight(1f), style = COUITheme.textStyles.bodyS)
                    Switch(state.automaticChecksEnabled, model::setAutomaticChecksEnabled, Modifier.testTag("settings_auto_update"))
                }
            }
        }
    }
}

@Composable
private fun UpdateMenuItem(label: String, tag: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth().testTag(tag)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
            Text(label, style = COUITheme.textStyles.bodyS)
        }
    }
}

@Composable
private fun UpdateError(state: UpdateUiState, model: UpdateViewModel) {
    val styles = COUITheme.textStyles
    val message = state.error ?: return
    var showDetails by rememberSaveable(message) { mutableStateOf(false) }
    val fallback = if (state.source == UpdateSource.PROXY_PRIMARY) UpdateSource.PROXY_BACKUP else UpdateSource.PROXY_PRIMARY
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(state.status.ifBlank { stringResource(R.string.update_failed) }, style = styles.bodyS, color = Color.White)
        if (showDetails) Text(message, style = styles.bodyS, color = Color.White.copy(alpha = .85f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UpdateButton(stringResource(R.string.update_fallback, fallback.label), "update_switch_route", Modifier.weight(1f), primary = false) {
                model.selectSource(fallback)
                if (state.update != null) model.downloadUpdate()
            }
            UpdateButton(stringResource(if (showDetails) R.string.update_hide_details else R.string.update_view_details),
                "update_error_details", Modifier.weight(1f), primary = false) { showDetails = !showDetails }
        }
    }
}

@Composable
private fun UpdateActions(state: UpdateUiState, model: UpdateViewModel, activity: Activity, modifier: Modifier) {
    Box(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .91f))))
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = 35.dp)
                .padding(top = 20.dp, bottom = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                state.downloading -> UpdateDownloadActions(state, model)
                state.installPermissionRequired -> UpdateButton(stringResource(R.string.update_allow_install), "update_permission") { model.openInstaller(activity) }
                state.downloadedFile != null -> UpdateButton(stringResource(R.string.update_install), "update_install") { model.openInstaller(activity) }
                state.error != null -> UpdateButton(stringResource(if (state.update != null) R.string.update_redownload else R.string.update_retry), "update_retry") {
                    if (state.update != null) model.downloadUpdate() else model.checkForUpdates()
                }
                state.update != null -> UpdateButton(stringResource(R.string.update_download_install), "update_download") {
                    model.downloadUpdate()
                }
            }
        }
    }
}

@Composable
private fun UpdateDownloadActions(state: UpdateUiState, model: UpdateViewModel) {
    val styles = COUITheme.textStyles
    val progress = state.downloadProgress?.coerceIn(0f, 1f)
    val size = state.update?.sizeBytes?.takeIf { it > 0 }
    val progressLabel = if (progress == null) stringResource(R.string.update_downloading)
        else stringResource(R.string.update_downloading_percent, (progress * 100).toInt())
    val sizeLabel = if (size != null && progress != null) "${updateSize((size * progress).toLong())} / ${updateSize(size)}" else null
    Text(listOfNotNull(progressLabel, sizeLabel).joinToString(" · "), style = styles.bodyS, color = Color.White, textAlign = TextAlign.Center)
    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().testTag("update_progress"))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        UpdateButton(stringResource(R.string.update_background), "update_background", Modifier.weight(1f), onClick = model::minimizeToBackground)
        UpdateButton(stringResource(R.string.update_cancel), "update_cancel", Modifier.weight(1f), primary = false, onClick = model::cancelDownload)
    }
}

@Composable
private fun UpdateButton(label: String, tag: String, modifier: Modifier = Modifier, primary: Boolean = true, onClick: () -> Unit) {
    val fill = if (primary) Modifier.background(
        Brush.verticalGradient(listOf(Color(0xFF147EE6), UpdateButtonBlue, Color(0xFF238FEC))), CircleShape,
    ).border(1.dp, Color.White.copy(alpha = .24f), CircleShape) else Modifier
    Button(
        onClick = onClick,
        cornerRadius = 28.dp,
        minHeight = 48.dp,
        material = ButtonMaterial.None,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColorsPrimary(
            color = if (primary) Color.Transparent else Color.White.copy(alpha = .15f), contentColor = Color.White,
        ),
        modifier = modifier.fillMaxWidth().then(fill).testTag(tag),
    ) {
        Text(label, style = COUITheme.textStyles.bodyM.copy(fontSize = if (primary) 17.sp else 14.sp),
            color = Color.White, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

private fun updateSize(size: Long): String = when {
    size >= 1024L * 1024 * 1024 -> String.format(Locale.ROOT, "%.2f GB", size / (1024.0 * 1024 * 1024))
    size >= 1024L * 1024 -> String.format(Locale.ROOT, "%.1f MB", size / (1024.0 * 1024))
    else -> "${size / 1024} KB"
}
