// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.ListView
import io.github.suqi8.coui.kmp.icon.extended.Months
import io.github.suqi8.coui.kmp.icon.extended.Search
import io.github.suqi8.coui.kmp.icon.extended.Tune
import io.github.suqi8.coui.kmp.theme.COUITheme

internal val DiscoverGenres = listOf(
    "short_play" to "短剧",
    "comic_series" to "漫剧",
    "ai_series" to "AI 剧",
)

/**
 * 前三名徽标色：COUI 主题的红 / 橙 / 黄（深浅色由 COUI 主题自己给），其余名次用次要文字色。
 * 上游原来是手写的金银铜十六进制色值。
 */
@Composable
internal fun editorialRankMedalColor(rank: Int): Color {
    val colors = COUITheme.colorScheme
    return when (rank) {
        1 -> colors.red
        2 -> colors.orange
        3 -> colors.yellow
        else -> colors.labelSecondary
    }
}

/**
 * 上游三种发现页共用的编辑头（类型切换 + 搜索、日历/榜单入口卡、快捷标签 + 筛选）。
 * fork 的发现页各自用 COUI 顶栏实现了这些入口，目前没有调用者；保留并改成 COUI 组件，
 * 便于以后跟上游同步：类型和快捷标签是 COUI [Chip]，搜索是 COUI [Button]，入口卡是可点 COUI [Card]。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DiscoverSharedHeader(
    state: HongguoUiState,
    model: HongguoViewModel,
    searchTag: String,
    calendarTag: String,
    rankTag: String,
    genreTagPrefix: String,
    filterTag: String,
    stacked: Boolean = false,
    onOpenFilters: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val appliedCount = state.browseApplied.options.values.count { it.isNotBlank() }
    val quickGroup = state.filterGroups.firstOrNull { it.key == "theme" }
        ?: state.filterGroups.firstOrNull { it.key == "sort" }
        ?: state.filterGroups.firstOrNull()
    val quickSelected = quickGroup?.let { state.browseApplied.options[it.key].orEmpty() }.orEmpty()

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Row 1: 类型 Chip + 搜索按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DiscoverGenres.forEach { (genre, label) ->
                EditorialTagChip(
                    label = label,
                    selected = state.browseDraft.genre == genre,
                    tag = "$genreTagPrefix$genre",
                ) { model.changeGenre(genre) }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { model.selectTab(AppTab.SEARCH) },
                modifier = Modifier.testTag(searchTag),
                minWidth = 0.dp,
                minHeight = 36.dp,
                insideMargin = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                materialBackdrop = false,
            ) {
                Icon(COUIIcons.Search, contentDescription = "搜索", tint = colors.labelSecondary, modifier = Modifier.size(16.dp))
                Text(
                    "搜索",
                    modifier = Modifier.padding(start = 5.dp),
                    color = colors.labelSecondary,
                    style = COUITheme.textStyles.buttonM,
                    maxLines = 1,
                )
            }
        }

        // Row 2: 新剧日历 + 热门榜单入口卡
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DiscoverQuickEntryCard(
                title = "上新日历",
                subtitle = "今日新剧 · 预约排期",
                icon = COUIIcons.Months,
                tag = calendarTag,
                onClick = model::openNewDramaCalendar,
            )
            DiscoverQuickEntryCard(
                title = "热门榜单",
                subtitle = "热播 · 漫剧 · 演员榜",
                icon = COUIIcons.ListView,
                tag = rankTag,
                onClick = model::openRank,
            )
        }

        // Row 3: 快捷标签 + 筛选
        val filterButton: @Composable () -> Unit = {
            Chip(
                selected = appliedCount > 0,
                onClick = onOpenFilters,
                label = if (appliedCount > 0) "筛选 · $appliedCount" else "筛选",
                modifier = Modifier.testTag(filterTag),
                icon = { Icon(COUIIcons.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
        }

        val quickChips: @Composable () -> Unit = {
            if (quickGroup != null) {
                EditorialTagChip(
                    label = "全部",
                    selected = quickSelected.isBlank(),
                    tag = "discover_quick_${quickGroup.key}_all",
                ) {
                    model.selectFilter(quickGroup.key, "")
                    model.applyBrowse()
                }
                quickGroup.options.filter { it.id.isNotBlank() }.take(12).forEach { option ->
                    val on = quickSelected == option.id
                    EditorialTagChip(
                        label = option.label,
                        selected = on,
                        tag = "discover_quick_${quickGroup.key}_${option.id}",
                    ) {
                        model.selectFilter(quickGroup.key, if (on) "" else option.id)
                        model.applyBrowse()
                    }
                }
            }
        }

        if (stacked) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filterButton()
                quickChips()
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    quickChips()
                }
                filterButton()
            }
        }
    }
}

/** 入口卡：可点的 COUI [Card]（COUI 按压着色），图标用主题色。原来是手写的暖色渐变块。 */
@Composable
private fun RowScope.DiscoverQuickEntryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    Card(
        modifier = Modifier.weight(1f).semantics { this.role = Role.Button }.testTag(tag),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    Text(
                        text = title,
                        color = colors.labelPrimary,
                        style = COUITheme.textStyles.bodyM,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = subtitle,
                    color = colors.labelSecondary,
                    style = COUITheme.textStyles.bodyXS,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                COUIIcons.ChevronForward,
                contentDescription = null,
                tint = colors.labelTertiary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/** 可选标签：COUI [Chip]（选中态 = COUI 选中色），并补上 selected 语义以保持原测试/读屏行为。 */
@Composable
internal fun EditorialTagChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Chip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = Modifier
            .semantics { this.selected = selected }
            .testTag(tag),
    )
}

/**
 * 编辑海报格：fork 统一的 [Cover]（COUI 超椭圆圆角 + container4 占位），封面上的底部渐隐和集数
 * 属于画在照片上的叠加层（C 类，保留，颜色固定为照片上的黑/白），左上角徽标是 COUI [TagView]，
 * 标题用 COUI 字体与 labelPrimary。
 */
@Composable
internal fun EditorialPosterTile(
    card: DramaCard,
    tag: String,
    modifier: Modifier = Modifier,
    topBadge: String? = null,
    topBadgeColor: Color = COUITheme.colorScheme.primary,
    bottomCaption: String? = null,
    maxTitleLines: Int = 2,
    onClick: () -> Unit,
) {
    val caption = bottomCaption ?: if (card.episodeCount > 0) "全 ${card.episodeCount} 集" else null
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Cover(card.cover, Modifier.fillMaxWidth().aspectRatio(DramaPosterRatio), ContentScale.Crop) {
            // 封面底部渐隐，保证叠在照片上的集数可读。
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(PosterScrim),
            )
            if (!topBadge.isNullOrBlank()) {
                EditorialBadge(topBadge, topBadgeColor, Modifier.align(Alignment.TopStart).padding(6.dp))
            }
            if (!caption.isNullOrBlank()) {
                Text(
                    text = caption,
                    color = Color.White.copy(alpha = 0.94f),
                    style = COUITheme.textStyles.bodyXS,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 7.dp, vertical = 6.dp),
                )
            }
        }
        Text(
            text = card.title,
            color = COUITheme.colorScheme.labelPrimary,
            style = COUITheme.textStyles.bodyS,
            fontWeight = FontWeight.Medium,
            maxLines = maxTitleLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 照片上的黑色渐隐（与主题无关：压在海报上）。 */
private val PosterScrim = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)))

/** 海报/日历用的小徽标：COUI [TagView]，底色默认主题主色，文字用 COUI labelOnColor。 */
@Composable
internal fun EditorialBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = COUITheme.colorScheme.labelOnColor,
) {
    TagView(
        text = text,
        modifier = modifier,
        shape = EditorialBadgeShape,
        colors = TagViewDefaults.tagViewColors(containerColor = color, contentColor = contentColor),
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
    )
}

private val EditorialBadgeShape = RoundedCornerShape(6.dp)
