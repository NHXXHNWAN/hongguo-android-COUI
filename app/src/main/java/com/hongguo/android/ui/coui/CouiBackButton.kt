package com.hongguo.android.ui.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hongguo.android.LocalPageActive
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.theme.COUITheme

/** Keep the navigation slot stable while only the active page draws and handles Back. */
@Composable
internal fun CouiBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = COUITheme.colorScheme.labelPrimary,
    description: String = "返回",
    iconBackground: Color = Color.Transparent,
    visible: Boolean = LocalPageActive.current,
    // The COUI 17 top-bar button material (the IconButton default, and what the COUI
    // example app's BackNavigationIcon runs with). Off by default here because most
    // callers layer their own disc behind the arrow (e.g. the detail hero); bars that
    // want the library treatment — the update page's — opt in.
    material: Boolean = false,
) {
    if (!visible) {
        Spacer(Modifier.size(48.dp))
        return
    }
    IconButton(onClick = onClick, modifier = modifier.size(48.dp), material = material) {
        Box(
            modifier = Modifier.size(36.dp).background(iconBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(COUIIcons.Back, description, modifier = Modifier.size(20.dp), tint = tint)
        }
    }
}
