package com.hongguo.android

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import com.hongguo.account.AccountState
import com.hongguo.account.AccountViewModel
import com.hongguo.account.ReservationResult
import com.hongguo.android.ui.coui.panelBlur
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog

/**
 * phase9 在这里用的是项目自己的 `CouiConfirmDialog`（OverlayDialog +
 * DialogButtonBar，见反编译 `CouiDialogsKt.java`）；MainActivity 根部已是
 * COUI Scaffold（`io.github.suqi8.coui.kmp.basic.Scaffold`），各 tab 页 /
 * 详情页 / 设置页都在它的 content 里渲染，所以这里直接用 COUI 的
 * `OverlayDialog`（根 Scaffold 的弹窗宿主）+ `panelBlur` 的 dialog 材质模糊，
 * 与组3（LibraryScreen、RelatedWorksSection）一致；按钮排布与 phase9 一致：
 * 取消放 negative，确认放 positive 且 recommended。
 *
 * 注意：`DialogButtonBarAction` 没有 modifier 槽位，原来挂在确认按钮上的
 * testTag（reservation_result_dismiss / account_logout_confirm /
 * account_remove_favorite_confirm）无法保留，见组内汇报。
 */

/** Owned by the app shell so scrolling or leaving a detail page cannot hide the result. */
@Composable
internal fun ReservationResultDialog(result: ReservationResult?, onDismiss: (ReservationResult) -> Unit) {
    result?.let { notice ->
        val blur = panelBlur(MaterialBlurDefaults::dialog)
        OverlayDialog(
            show = true,
            modifier = Modifier.testTag("reservation_result"),
            title = "预约结果",
            backgroundModifier = blur?.backgroundModifier ?: Modifier,
            backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
            materialStroke = blur != null,
            onDismissRequest = { onDismiss(notice) },
            customContent = {
                Text(
                    "《${notice.title}》\n\n${notice.message}",
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .testTag("reservation_result_message"),
                    style = COUITheme.textStyles.bodyM,
                )
            },
        ) {
            DialogButtonBar(
                negative = null,
                positive = DialogButtonBarAction(
                    text = "知道了",
                    recommended = true,
                    onClick = { onDismiss(notice) },
                ),
            )
        }
    }
}

/** 上游 #89 取消预约：按钮与确认弹窗按本 fork 的 COUI 写法（无底色 TextButton + OverlayDialog）。 */
@Composable
internal fun CancelReservationButton(card: DramaCard, account: AccountState, accountModel: AccountViewModel) {
    val owner = accountModel.ownerKey
    val busy = card.id.removePrefix("reservation:") in account.reservationBusyIds
    var confirming by remember(card.id, owner) { mutableStateOf(false) }
    TextButton(
        text = if (busy) "处理中…" else "取消预约",
        onClick = { confirming = true },
        enabled = owner != null && !busy,
        modifier = Modifier.testTag("reservation_cancel_${card.id}"),
        minWidth = 0.dp,
        minHeight = 36.dp,
        colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primaryText),
        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        textStyle = COUITheme.textStyles.bodyXS,
        materialBackdrop = false,
    )
    if (confirming) {
        CancelReservationDialog(card.title, onDismiss = { confirming = false }) {
            confirming = false
            accountModel.cancelReservation(card, expectedOwner = owner)
        }
    }
}

@Composable
internal fun CancelReservationDialog(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    OverlayDialog(
        show = true,
        title = "取消预约？",
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismiss,
        customContent = {
            Text(
                "将在红果账号中取消《$title》的预约。",
                modifier = Modifier.padding(horizontal = 24.dp),
                style = COUITheme.textStyles.bodyM,
            )
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = "保留预约", onClick = onDismiss),
            positive = null,
            neutral = DialogButtonBarAction(text = "取消预约", onClick = onConfirm),
        )
    }
}

/** Explicit confirmations are tied to a specific account operation, never a whole list. */
@Composable
internal fun AccountConfirmationDialogs(
    logoutRequested: Boolean,
    onDismissLogout: () -> Unit,
    onLogout: () -> Unit,
    removeTarget: LibraryEntry?,
    onDismissRemove: () -> Unit,
    onRemove: (LibraryEntry) -> Unit,
    accountLabel: String? = null,
    localReset: Boolean = false,
) {
    if (logoutRequested) {
        val blur = panelBlur(MaterialBlurDefaults::dialog)
        OverlayDialog(
            show = true,
            title = if (localReset) "清除本机保存的登录态？" else "退出红果账号？",
            backgroundModifier = blur?.backgroundModifier ?: Modifier,
            backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
            materialStroke = blur != null,
            onDismissRequest = onDismissLogout,
            customContent = {
                Text(
                    if (localReset) "将清除这台设备保存的红果登录信息，之后需要重新登录。未登录时的记录保留。"
                    else "将退出${accountLabel ?: "本机保存的红果账号"}并停止账号同步，未登录时的记录保留。",
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = COUITheme.textStyles.bodyM,
                )
            },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(text = "取消", onClick = onDismissLogout),
                positive = null,
                // COUI 第二十轮（B9）：退出 / 清除登录态是破坏性操作，放 COUI neutral 槽（错误红色）。
                neutral = DialogButtonBarAction(
                    text = if (localReset) "清除登录态" else "退出账号",
                    onClick = onLogout,
                ),
            )
        }
    }
    removeTarget?.let { entry ->
        val blur = panelBlur(MaterialBlurDefaults::dialog)
        OverlayDialog(
            show = true,
            title = "取消收藏？",
            backgroundModifier = blur?.backgroundModifier ?: Modifier,
            backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
            materialStroke = blur != null,
            onDismissRequest = onDismissRemove,
            customContent = {
                Text(
                    "将取消收藏《${entry.card.title}》。",
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = COUITheme.textStyles.bodyM,
                )
            },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(text = "保留", onClick = onDismissRemove),
                positive = null,
                // COUI 第二十轮（B9）：取消收藏是破坏性操作，放 COUI neutral 槽（错误红色）。
                neutral = DialogButtonBarAction(
                    text = "取消收藏",
                    onClick = { onRemove(entry) },
                ),
            )
        }
    }
}
