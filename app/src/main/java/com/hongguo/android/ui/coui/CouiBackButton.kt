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
) {
    if (!visible) {
        Spacer(Modifier.size(48.dp))
        return
    }
    // Bare icon, no COUI material panel (material = false, the IconButton's flat
    // mode): at this 48dp slot the panel's radius stays the library's 20dp, so the
    // panel renders as a squircle, and its dodge/luminosity filters over a flat
    // near-white page blow out into an opaque white shape. The COUI example app's
    // BackNavigationIcon reads as a bare arrow for the same reason this stays off:
    // its panel only stays glassy over rich artwork. Callers that need a disc over
    // artwork pass it as iconBackground instead (e.g. the detail hero).
    IconButton(onClick = onClick, modifier = modifier.size(48.dp), material = false) {
        Box(
            modifier = Modifier.size(36.dp).background(iconBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(COUIIcons.Back, description, modifier = Modifier.size(20.dp), tint = tint)
        }
    }
}
