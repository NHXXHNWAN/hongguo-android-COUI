// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.sp
import com.hongguo.android.comments.EpisodeComment
import com.hongguo.android.comments.EpisodeCommentPage
import com.hongguo.android.comments.EpisodeCommentProtocol
import com.hongguo.android.comments.EpisodeCommentSendUnconfirmedException
import com.hongguo.android.comments.SeriesReviewFormat
import com.hongguo.android.danmaku.DanmakuEmoji
import com.hongguo.android.danmaku.DanmakuEmojiPack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.suqi8.coui.kmp.anim.couiSpring
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.LoadingButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldDefaults
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

/*
 * COUI 第二十一轮：本集评论抽屉改用 COUI 组件与主题色。
 *
 * 抽屉只出现在播放器（竖屏 / 横屏）和沉浸暗场里，这两处都在 HongguoTheme(dark = true) 之下，
 * 所以颜色全部取 COUI 主题槽：底色用 COUI 底部面板的 surface（BottomSheetDefaults.backgroundColor
 * 同值），文字 labelPrimary / labelSecondary，强调 primary。原来写死的暖色系（#211D20 渐变、
 * #F3AD97 等）不再保留。
 */

/** 抽屉与其下方导航栏垫片的底色：COUI 底部面板底色（surface），调用方 EpisodePlayerScreen 的垫片同色衔接。 */
internal val EpisodeCommentsFooterColor: Color
    @Composable get() = COUITheme.colorScheme.surface

/** COUI 面板拖动条（coui_panel_drag_view：36×4dp、2dp 圆角、dragHandle 色）。 */
private val DrawerHandleWidth = 36.dp
private val DrawerHandleHeight = 4.dp

/** 抽屉松手回弹：COUI 主弹簧 couiSpring(0.3, 0)（临界阻尼，与 round20 主弹簧同族）。 */
private val DrawerSettleSpring = couiSpring<Float>(0.3f, 0f)

internal fun episodeCommentsDrawerHeight(availableHeight: Dp): Dp =
    minOf(maxOf(availableHeight * .62f, 220.dp), maxOf(availableHeight - 40.dp, 0.dp))

@Composable
internal fun EpisodeCommentsDrawer(
    seriesId: String,
    episodeId: String,
    episodeNumber: Int,
    accountKey: String?,
    onLogin: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    loadPage: suspend (String?) -> EpisodeCommentPage,
    sendComment: suspend (String) -> EpisodeComment?,
) {
    val thread = remember(seriesId, episodeId, accountKey) { EpisodeCommentsThread() }
    val activeThread by rememberUpdatedState(thread)
    val scope = rememberCoroutineScope()
    val emojiReady = rememberEpisodeEmojiPackReady()
    var draft by rememberSaveable(seriesId, episodeId) { mutableStateOf("") }
    var sending by remember(seriesId, episodeId) { mutableStateOf(false) }
    var sendStatus by remember(seriesId, episodeId) { mutableStateOf<SendStatus?>(null) }
    val trimmed = draft.trim()
    val length = trimmed.codePointCount(0, trimmed.length)
    val canSend = accountKey != null && !sending && length in 1..EpisodeCommentProtocol.MAX_TEXT_LENGTH

    BackHandler(enabled = sending) { /* Keep the pending result visible. */ }
    val readVersion = thread.readVersion
    LaunchedEffect(thread, readVersion) { thread.load(readVersion, loadPage) }

    fun send() {
        if (!canSend || sending) return
        val submitted = draft
        sending = true
        sendStatus = null
        scope.launch {
            try {
                // Leaving the drawer cancels reads. A write that has started still receives at most one attempt.
                val posted = withContext(NonCancellable) { sendComment(trimmed) }
                if (activeThread === thread) thread.record(posted)
                if (draft == submitted) draft = ""
                sendStatus = SendStatus("已发送", failed = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: EpisodeCommentSendUnconfirmedException) {
                sendStatus = SendStatus("发送结果未确认，草稿已保留。请先刷新确认是否已发布，再决定是否重发。", failed = true)
            } catch (e: Exception) {
                sendStatus = SendStatus(e.message ?: "暂时无法发表评论，请稍后重试。", failed = true)
            } finally {
                sending = false
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val compact = maxHeight < 220.dp
        EpisodeDrawerFrame(
            episodeLabel = "第 $episodeNumber 集",
            canClose = !sending,
            onRefresh = if (thread.loading) null else thread::refresh,
            onDismiss = onDismiss,
        ) {
            EpisodeCommentsList(thread, emojiReady, Modifier.weight(1f))
            EpisodeCommentComposer(
                draft = draft,
                onDraft = {
                    if (it != draft) {
                        draft = it
                        sendStatus = null
                    }
                },
                length = length,
                signedIn = accountKey != null,
                sending = sending,
                sendStatus = sendStatus,
                canSend = canSend,
                compact = compact,
                onLogin = onLogin,
                onSend = ::send,
            )
        }
    }
}

@Composable
internal fun EpisodeCommentsDrawerPlaceholder(
    message: String,
    loading: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EpisodeDrawerFrame("试播", canClose = true, onRefresh = if (loading) null else onRetry,
        onDismiss = onDismiss, modifier = modifier) {
        Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            if (loading) DrawerLoading(message) else DrawerFailure(message, onRetry)
        }
    }
}

@Composable
private fun EpisodeDrawerFrame(
    episodeLabel: String,
    canClose: Boolean,
    onRefresh: (() -> Unit)?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val flingVelocity = with(density) { 650.dp.toPx() }
    val dismissDistance = with(density) { 64.dp.toPx() }
    val minimumFlingDistance = with(density) { 20.dp.toPx() }
    val dragState = rememberDraggableState { delta -> dragOffset = (dragOffset + delta).coerceAtLeast(0f) }
    Column(
        modifier.fillMaxSize()
            .offset { IntOffset(0, dragOffset.roundToInt()) }
            .clip(RoundedCornerShape(topStart = PlayerPanelRadius, topEnd = PlayerPanelRadius))
            .background(EpisodeCommentsFooterColor)
            .testTag("episodeComments.drawer"),
    ) {
        Column(
            Modifier.fillMaxWidth().testTag("episodeComments.header").draggable(
                dragState, Orientation.Vertical, enabled = canClose,
                onDragStopped = { velocity ->
                    if (dragOffset >= dismissDistance || (dragOffset >= minimumFlingDistance && velocity >= flingVelocity)) {
                        onDismiss()
                    } else {
                        animate(dragOffset, 0f, animationSpec = DrawerSettleSpring) { value, _ -> dragOffset = value }
                    }
                },
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // COUI 面板拖动条规格（库里的 DragHandleArea 是 private，这里按同尺寸同色槽画）。
            Box(Modifier.padding(top = 8.dp).width(DrawerHandleWidth).height(DrawerHandleHeight)
                .background(COUITheme.colorScheme.dragHandle, CircleShape))
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text("本集评论", style = COUITheme.textStyles.headlineXS, color = COUITheme.colorScheme.labelPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    // 集数标签：COUI 主题半透明底 + 主题色字（containerThemeHalftone / primaryText 槽）。
                    Text(episodeLabel, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.primaryText,
                        fontWeight = FontWeight.Medium, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp, end = 4.dp)
                            .background(COUITheme.colorScheme.containerThemeHalftone, CircleShape)
                            .padding(horizontal = 7.dp, vertical = 3.dp))
                }
                DrawerIconButton(COUIIcons.Refresh, "刷新评论", onRefresh != null, { onRefresh?.invoke() })
                DrawerIconButton(COUIIcons.Close, "关闭本集评论", canClose, onDismiss, Modifier.testTag("episodeComments.done"))
            }
        }
        content()
    }
}

@Composable
private fun DrawerIconButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // COUI 第二十三轮：圆底不再在按钮里自己画（原来 IconButton 里套一个 30dp container8 圆），
    // 改用 COUI IconButton 自带的底色参数 backgroundColor，尺寸/圆角/图标全走库默认
    // （IconButtonDefaults 40dp、圆角 20dp 正圆、24dp 图标）。不开玻璃材质：视频上没有背景层可采样。
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { contentDescription = label },
        material = false,
        backgroundColor = COUITheme.colorScheme.container8,
    ) {
        Icon(icon, contentDescription = null,
            tint = if (enabled) COUITheme.colorScheme.labelSecondary else COUITheme.colorScheme.disabledNeutral)
    }
}

private enum class ReadMode { Refresh, More }

private const val MAX_EMPTY_COMMENT_PAGES = 2

private class EpisodeCommentsThread {
    var rows by mutableStateOf<List<EpisodeComment>>(emptyList()); private set
    var loading by mutableStateOf(true); private set
    var nextCursor by mutableStateOf<String?>(null); private set
    var error by mutableStateOf<String?>(null); private set
    var readVersion by mutableIntStateOf(0); private set
    private var readMode = ReadMode.Refresh
    private var sentRows = emptyList<EpisodeComment>()
    private val cursors = mutableSetOf<String>()

    fun refresh() = request(ReadMode.Refresh)
    fun prefetch(cursor: String) {
        if (error == null && nextCursor == cursor) request(ReadMode.More)
    }
    fun retry() = request(readMode)

    private fun request(mode: ReadMode, replace: Boolean = false) {
        if (loading && !replace) return
        readMode = mode
        loading = true
        error = null
        readVersion += 1
    }

    suspend fun load(version: Int, fetch: suspend (String?) -> EpisodeCommentPage) {
        try {
            repeat(MAX_EMPTY_COMMENT_PAGES) {
                val replacing = readMode == ReadMode.Refresh
                val cursor = if (replacing) null else nextCursor
                val page = fetch(cursor)
                currentCoroutineContext().ensureActive()
                if (version != readVersion) return
                if (replacing) cursors.clear()
                if (cursor != null) cursors.add(cursor)
                nextCursor = page.nextCursor?.takeIf { it.isNotBlank() && it !in cursors }
                val previous = if (replacing) sentRows else rows
                rows = (previous + page.comments).distinctBy(EpisodeComment::id)
                if (rows.size > previous.size || nextCursor == null) return
                // A retry after a failed continuation can resume from this cursor.
                readMode = ReadMode.More
            }
            nextCursor = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (version == readVersion) error = e.message ?: "暂时无法读取评论，请稍后重试。"
        } finally {
            if (version == readVersion) loading = false
        }
    }

    fun record(comment: EpisodeComment?) {
        if (comment == null) {
            request(ReadMode.Refresh, replace = true)
        } else {
            sentRows = (listOf(comment) + sentRows).distinctBy(EpisodeComment::id)
            rows = (listOf(comment) + rows).distinctBy(EpisodeComment::id)
        }
    }
}

private data class SendStatus(val message: String, val failed: Boolean)

@Composable
private fun EpisodeCommentsList(thread: EpisodeCommentsThread, emojiReady: Boolean, modifier: Modifier) {
    val listState = key(thread) { rememberLazyListState() }
    LaunchedEffect(thread, listState) {
        snapshotFlow {
            if (thread.loading || thread.error != null) return@snapshotFlow null
            thread.nextCursor?.takeIf {
                val rows = thread.rows
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull { item ->
                    rows.getOrNull(item.index)?.id == item.key
                }
                lastVisible != null && (lastVisible.index + 1L) * 5 >= rows.size * 4L
            }
        }.collect { cursor ->
            if (cursor != null) thread.prefetch(cursor)
        }
    }
    LazyColumn(
        modifier.fillMaxWidth().testTag("episodeComments.list"),
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        items(thread.rows, key = EpisodeComment::id) { EpisodeCommentRow(it, emojiReady) }
        val error = thread.error
        if (error != null || thread.loading || thread.rows.isEmpty()) {
            // Keep the list anchored to comments when a page moves the footer.
            item(key = "thread-footer-${thread.rows.size}") {
                Box(Modifier.fillMaxWidth().heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                    when {
                        error != null -> DrawerFailure(error, thread::retry)
                        thread.loading -> DrawerLoading("正在读取评论")
                        else -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(COUIIcons.Messages, contentDescription = null, tint = COUITheme.colorScheme.labelSecondary,
                                modifier = Modifier.size(16.dp))
                            Text("本集暂无评论", style = COUITheme.textStyles.bodyS, color = COUITheme.colorScheme.labelSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerLoading(message: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // COUI 加载圈（LoadingView 样式，16dp）。
        CircularProgressIndicator(size = 16.dp, strokeWidth = 2.dp)
        Text(message, style = COUITheme.textStyles.bodyS, color = COUITheme.colorScheme.labelSecondary)
    }
}

@Composable
private fun DrawerFailure(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, style = COUITheme.textStyles.bodyS, color = COUITheme.colorScheme.labelSecondary, textAlign = TextAlign.Center)
        // COUI 无底色文字按钮（主题色），48dp 点击高度与 Material TextButton 一致。
        TextButton(
            text = "重新加载",
            onClick = onRetry,
            minWidth = 0.dp,
            minHeight = 48.dp,
            colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primary),
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            textStyle = COUITheme.textStyles.bodyM,
            material = ButtonMaterial.None,
            materialBackdrop = false,
        )
    }
}

@Composable
private fun EpisodeCommentRow(comment: EpisodeComment, emojiReady: Boolean) {
    val name = comment.author.ifBlank { "红果用户" }
    val initial = name.substring(0, name.offsetByCodePoints(0, 1))
    Row(Modifier.fillMaxWidth().testTag("episodeComments.row.${comment.id}"), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(COUITheme.colorScheme.container8).clearAndSetSemantics {},
            contentAlignment = Alignment.Center) {
            Text(initial, style = COUITheme.textStyles.bodyS, color = COUITheme.colorScheme.primaryText, fontWeight = FontWeight.SemiBold)
            AccountAvatarImage(comment.avatarUrl)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, style = COUITheme.textStyles.bodyM, color = COUITheme.colorScheme.labelPrimary, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            EpisodeCommentText(comment.text, emojiReady)
            val metadata = listOfNotNull(
                comment.createdAtMillis?.let { SeriesReviewFormat.time(it / 1000L) }?.takeIf { it.isNotBlank() },
                comment.likes.takeIf { it > 0 }?.let { "$it 赞" },
            ).joinToString(" · ")
            if (metadata.isNotEmpty()) Text(metadata, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.labelTertiary)
        }
    }
}

@Composable
private fun EpisodeCommentText(text: String, emojiReady: Boolean) {
    val annotated = remember(text, emojiReady) {
        val icons = mutableMapOf<String, InlineTextContent>()
        val rich = buildAnnotatedString {
            val segments = DanmakuEmoji.tokenize(text) { if (emojiReady) DanmakuEmojiPack.imageName(it) else null }
            for (segment in segments) {
                when (segment) {
                    is DanmakuEmoji.Segment.Text -> append(segment.text)
                    is DanmakuEmoji.Segment.Icon -> {
                        val fallback = DanmakuEmoji.display("[${segment.code}]")
                        val id = "${segment.imageName}:${segment.code}"
                        appendInlineContent(id, fallback)
                        icons[id] = InlineTextContent(Placeholder(17.sp, 17.sp, PlaceholderVerticalAlign.TextCenter)) {
                            EpisodeInlineEmoji(segment.imageName, fallback)
                        }
                    }
                }
            }
        }
        rich to icons
    }
    Text(annotated.first, inlineContent = annotated.second, style = COUITheme.textStyles.bodyM,
        color = COUITheme.colorScheme.labelPrimary, lineHeight = 20.sp)
}

@Composable
private fun EpisodeInlineEmoji(imageName: String, fallback: String) {
    val bitmap by produceState<ImageBitmap?>(null, imageName) {
        value = withContext(Dispatchers.IO) { DanmakuEmojiPack.bitmap(imageName)?.asImageBitmap() }
    }
    val image = bitmap
    if (image == null) {
        Text(fallback, style = COUITheme.textStyles.bodyM, color = COUITheme.colorScheme.labelPrimary, maxLines = 1)
    } else {
        Image(image, contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun rememberEpisodeEmojiPackReady(): Boolean {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var ready by remember { mutableStateOf(DanmakuEmojiPack.store.isReady) }
    DisposableEffect(context) {
        val onUpdate: () -> Unit = { scope.launch { ready = DanmakuEmojiPack.store.isReady } }
        DanmakuEmojiPack.addListener(onUpdate)
        ready = DanmakuEmojiPack.store.isReady
        DanmakuEmojiPack.prepareIfNeeded(context)
        onDispose { DanmakuEmojiPack.removeListener(onUpdate) }
    }
    return ready
}

@Composable
private fun EpisodeCommentComposer(
    draft: String,
    onDraft: (String) -> Unit,
    length: Int,
    signedIn: Boolean,
    sending: Boolean,
    sendStatus: SendStatus?,
    canSend: Boolean,
    compact: Boolean,
    onLogin: () -> Unit,
    onSend: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(EpisodeCommentsFooterColor)) {
        HorizontalDivider(color = COUITheme.colorScheme.divider)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (sendStatus != null) {
                Text(sendStatus.message, style = COUITheme.textStyles.bodyXS,
                    color = if (sendStatus.failed) COUITheme.colorScheme.error else COUITheme.colorScheme.labelSecondary,
                    modifier = Modifier.testTag("episodeComments.sendStatus"))
            }
            if (signedIn) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        // COUI 线框输入框（Rectangle）。占位文字走 COUI label-as-placeholder；不设 maxCount，
                        // 因为 COUI 的 maxCount 会截断输入，而原逻辑允许超长后再删（超长时发送置灰、计数变红）。
                        TextField(
                            value = draft,
                            onValueChange = onDraft,
                            modifier = Modifier.fillMaxWidth().testTag("episodeComments.input")
                                .semantics { contentDescription = "写下本集评论" },
                            backgroundMode = TextFieldMode.Rectangle,
                            insideMargin = DpSize(12.dp, 10.dp),
                            minHeight = 44.dp,
                            cornerRadius = 12.dp,
                            label = "写下本集评论",
                            textStyle = COUITheme.textStyles.bodyM.copy(color = COUITheme.colorScheme.labelPrimary),
                            colors = TextFieldDefaults.textFieldColors(labelColor = COUITheme.colorScheme.labelTertiary),
                            maxLines = if (compact) 1 else 3,
                        )
                        if (draft.isNotEmpty()) {
                            val limit = EpisodeCommentProtocol.MAX_TEXT_LENGTH
                            Text("$length/$limit", style = COUITheme.textStyles.bodyXS,
                                color = if (length > limit) COUITheme.colorScheme.error else COUITheme.colorScheme.labelTertiary,
                                modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                    // COUI LoadingButton：主色胶囊，发送中显示 COUI 三点加载并吞掉重复点击。
                    LoadingButton(
                        text = "发送",
                        onClick = onSend,
                        modifier = Modifier.testTag("episodeComments.send")
                            .then(if (sending) Modifier.semantics { contentDescription = "正在发送" } else Modifier),
                        isLoading = sending,
                        enabled = canSend || sending,
                        minWidth = 58.dp,
                        minHeight = 44.dp,
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        insideMargin = PaddingValues(horizontal = 12.dp),
                        textStyle = COUITheme.textStyles.bodyM.copy(fontWeight = FontWeight.SemiBold),
                        material = ButtonMaterial.None,
                        materialBackdrop = false,
                    )
                }
            } else {
                // 登录入口：COUI 卡片 + ArrowPreference（主题色图标与标题、COUI 箭头）。
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 12.dp,
                    colors = CardDefaults.defaultColors(color = COUITheme.colorScheme.container8),
                ) {
                    ArrowPreference(
                        title = "登录后发表评论",
                        modifier = Modifier.testTag("episodeComments.login"),
                        titleColor = BasicComponentDefaults.titleColor(color = COUITheme.colorScheme.primary),
                        startAction = {
                            Icon(COUIIcons.Contacts, contentDescription = null, tint = COUITheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp))
                        },
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        onClick = onLogin,
                    )
                }
            }
        }
    }
}
