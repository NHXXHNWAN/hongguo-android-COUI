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
    // The COUI 17 top-bar button material, on by default — the construction the
    // COUI example app's BackNavigationIcon runs: the IconButton's two filter
    // layers (light: #66333333 COLOR_DODGE + #99F5F5F5 LUMINOSITY) blend with
    // the canvas beneath the button, so content scrolling under a transparent
    // bar moves inside the glass, and the edge light, touch spotlight and
    // drag-follow touch motion answer the finger. Neither the button nor the
    // icon carries an explicit size: both run the library defaults
    // (IconButtonDefaults 40dp min size with its 20dp corner radius — exactly
    // half, so the panel is a true circle — and the 24dp default icon), the
    // same bare construction the example app uses, so this button matches
    // every other top-bar IconButton in the app. Callers whose arrow sits on
    // their own deliberate scrim disc over artwork (iconBackground) or on
    // non-bar chrome pass material = false: the panel's filters would draw
    // under that disc and leave a bright halo ring around it.
    material: Boolean = true,
) {
    if (!visible) {
        Spacer(Modifier.size(40.dp))
        return
    }
    IconButton(onClick = onClick, modifier = modifier, material = material) {
        Box(
            modifier = Modifier.size(36.dp).background(iconBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(COUIIcons.Back, description, tint = tint)
        }
    }
}
