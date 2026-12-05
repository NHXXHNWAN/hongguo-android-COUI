package com.hongguo.android.ui.coui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior

// Foundation skips its overscroll effect when neither direction can scroll. COUI's nested
// scroll modifier handles those short pages, passing deltas to collapsing bars and sheets first.
@Composable
private fun Modifier.shortContentBounce(hasScrollRange: Boolean): Modifier =
    if (hasScrollRange) this else overScrollVertical().couiScrollEndHaptic()

@Composable
internal fun Modifier.couiVerticalScroll(state: ScrollState): Modifier {
    val hasScrollRange by remember(state) { derivedStateOf { state.maxValue > 0 } }
    return shortContentBounce(hasScrollRange).verticalScroll(
        state = state,
        overscrollEffect = rememberOverscrollEffect().takeIf { hasScrollRange },
        flingBehavior = rememberCOUIFlingBehavior(),
    )
}

@Composable
internal fun CouiLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: LazyListScope.() -> Unit,
) {
    val hasScrollRange by remember(state) { derivedStateOf { state.canScrollForward || state.canScrollBackward } }
    LazyColumn(
        modifier = modifier.shortContentBounce(hasScrollRange),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        overscrollEffect = rememberOverscrollEffect().takeIf { hasScrollRange },
        flingBehavior = rememberCOUIFlingBehavior(),
        content = content,
    )
}

@Composable
internal fun CouiLazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: LazyGridScope.() -> Unit,
) {
    val hasScrollRange by remember(state) { derivedStateOf { state.canScrollForward || state.canScrollBackward } }
    LazyVerticalGrid(
        columns = columns,
        modifier = modifier.shortContentBounce(hasScrollRange),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        horizontalArrangement = horizontalArrangement,
        overscrollEffect = rememberOverscrollEffect().takeIf { hasScrollRange },
        flingBehavior = rememberCOUIFlingBehavior(),
        content = content,
    )
}
