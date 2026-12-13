package com.hongguo.android

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import com.hongguo.android.ui.AnimatedLoadingSwap
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.hongguo.android.ui.coui.panelBlur
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.ExpandableGroupArrow
import io.github.suqi8.coui.kmp.basic.cardListPositionOf
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.hongguo.account.AccountState
import com.hongguo.account.AccountViewModel
import com.hongguo.account.PhoneStep
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.SegmentButton
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldDefaults
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class LoginMethod(val label: String) {
    PHONE("手机验证码"),
    QR("扫码登录"),
}

private val MainlandMobile = Regex("1[3-9][0-9]{9}")

internal data class PhoneRegion(val code: String, val name: String)

internal val PhoneRegions = listOf(
    PhoneRegion("86", "中国大陆"),
    PhoneRegion("852", "中国香港"),
    PhoneRegion("853", "中国澳门"),
    PhoneRegion("886", "中国台湾"),
    PhoneRegion("1", "美国 / 加拿大"),
    PhoneRegion("81", "日本"),
    PhoneRegion("82", "韩国"),
    PhoneRegion("65", "新加坡"),
    PhoneRegion("60", "马来西亚"),
    PhoneRegion("44", "英国"),
    PhoneRegion("61", "澳大利亚"),
    PhoneRegion("49", "德国"),
)

/** Digits of a typed or autofilled number; a pasted +86 prefix is dropped rather than truncating the number. */
internal fun mainlandPhoneDigits(raw: String): String = mainlandPhoneInput(TextFieldValue(raw)).text

internal fun mainlandPhoneInput(value: TextFieldValue): TextFieldValue =
    digitInput(value, maxLength = 11, countryCode = "86")

private fun digitInput(value: TextFieldValue, maxLength: Int, countryCode: String = ""): TextFieldValue {
    val digits = value.text.filter(Char::isDigit)
    val prefixLength = if (digits.length > maxLength && digits.startsWith(countryCode)) countryCode.length else 0
    val normalized = digits.drop(prefixLength).take(maxLength)
    if (normalized == value.text) return value

    fun remap(offset: Int): Int =
        (value.text.take(offset).count(Char::isDigit) - prefixLength).coerceIn(0, normalized.length)

    return TextFieldValue(normalized, selection = TextRange(remap(value.selection.start), remap(value.selection.end)))
}

/** Keeps the cursor where the user typed, like [mainlandPhoneInput], for any region. */
internal fun regionalPhoneInput(value: TextFieldValue, countryCode: String): TextFieldValue {
    if (countryCode == "86") return mainlandPhoneInput(value)
    val normalized = regionalPhoneDigits(value.text, countryCode)
    if (normalized == value.text) return value
    return TextFieldValue(normalized, selection = TextRange(normalized.length))
}

internal fun regionalPhoneDigits(raw: String, countryCode: String): String {
    if (countryCode == "86") return mainlandPhoneDigits(raw)
    val digits = raw.filter(Char::isDigit)
    return (if (raw.trimStart().startsWith("+") && digits.length > countryCode.length && digits.startsWith(countryCode)) {
        digits.drop(countryCode.length)
    } else digits).take(15)
}

internal fun isValidRegionalPhone(digits: String, countryCode: String): Boolean =
    if (countryCode == "86") MainlandMobile.matches(digits) else digits.length in 5..15 && digits.all(Char::isDigit)

internal fun formattedPhoneForSend(digits: String, countryCode: String): String =
    if (countryCode == "86") digits else "+$countryCode $digits"

/** Shows `13800138000` as `138 0013 8000`; the field's value stays digits only. */
internal object MainlandPhoneTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val shown = buildString {
            digits.forEachIndexed { index, digit ->
                if (index == 3 || index == 7) append(' ')
                append(digit)
            }
        }
        return TransformedText(AnnotatedString(shown), object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset + (if (offset > 3) 1 else 0) + (if (offset > 7) 1 else 0)
            override fun transformedToOriginal(offset: Int) = offset - (if (offset > 3) 1 else 0) - (if (offset > 8) 1 else 0)
        })
    }
}

@Composable
internal fun AccountLoginMethods(
    state: AccountState,
    model: AccountViewModel,
    phoneDraft: TextFieldValue,
    onPhoneChange: (TextFieldValue) -> Unit,
) {
    var method by rememberSaveable { mutableStateOf(LoginMethod.PHONE) }
    Card(
        insideMargin = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val methodHaptics = rememberAppHaptics()
            LoginMethodPicker(method) { next ->
                if (method != next) {
                    methodHaptics(AppHaptic.Tap)
                    model.cancelLogin()
                    method = next
                }
            }
            // 面板内内容切换，照 COUI 官方示例的原地互换模式（第十六轮）：
            // FloatingToolbarDemo 在组件内互换内容用的是 EnterTransition.None +
            // ExitTransition.None + SizeTransform——内容瞬时替换、只有尺寸动，
            // 任一时刻只有一份内容存在，alpha 永不共存，物理上叠不出双影。
            // 第十三轮的淡化、第十五轮的时序错开淡化都在此翻过车。与示例的唯一
            // 差别是 clip = true（示例为 false，是为保住悬浮工具栏按钮的阴影；
            // 这里是卡片内的文字表单，裁剪保证高度弹簧期间内容不出卡片）。
            // 两个表单各自再包一层单根 Column：两表单都直接发出多个根节点，
            // 而 AnimatedContent 会把内容根节点叠放在同一原点而不是纵向排布——
            // 不包时手机号输入框与「获取验证码」按钮（及扫码提示与「取消登录」）
            // 在静止态就落在同一位置互相重叠，这才是第十五轮录屏里「叠字」的
            // 真根源，与淡化时序无关。包装层用本卡片自己的 16dp 节奏恢复纵排。
            AnimatedContent(
                targetState = method,
                transitionSpec = {
                    (EnterTransition.None togetherWith ExitTransition.None) using
                        SizeTransform(clip = true) { _, _ -> AppMotion.springSpec() }
                },
                label = "loginMethodSwap",
            ) { current ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (current) {
                        LoginMethod.PHONE -> PhoneLoginForm(state, model, phoneDraft, onPhoneChange)
                        LoginMethod.QR -> QrLoginForm(state, model)
                    }
                }
            }
        }
    }
}

/**
 * COUI 第二十轮（B1）：登录方式切换改用 COUI [SegmentButton]（ColorOS 分段按钮，自带滑块拖动、
 * 按压形变与触感）。COUI SegmentButton 只收文字，原胶囊里的 16dp 图标随之去掉；窄屏 / 大字体
 * 不再改竖排，而是按 COUI 的 `calculateChildrenWidths` 在给定宽度里分配两段宽度。
 */
@Composable
private fun LoginMethodPicker(method: LoginMethod, onSelect: (LoginMethod) -> Unit) {
    val labels = remember { LoginMethod.entries.map { it.label } }
    SegmentButton(
        items = labels,
        selectedIndex = method.ordinal,
        onSelectedIndexChange = { onSelect(LoginMethod.entries[it]) },
        modifier = Modifier.fillMaxWidth().testTag("account_method_picker"),
        // 选择在 onSelect 里已打一次 AppHaptic.Tap，关掉库的拖动 tick 免得一次切换震两下。
        hapticFeedbackEnabled = false,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.PhoneLoginForm(
    state: AccountState,
    model: AccountViewModel,
    phoneDraft: TextFieldValue,
    onPhoneChange: (TextFieldValue) -> Unit,
) {
    val phone = phoneDraft.text
    // 上游 0.9.x：支持选择国家/地区区号（默认 +86）。
    var countryCode by rememberSaveable { mutableStateOf("86") }
    var showRegionPicker by remember { mutableStateOf(false) }
    // The one-time code is scoped to this form and stays outside saved instance state.
    var code by remember { mutableStateOf(TextFieldValue()) }
    // Keeps the code step on screen while a resend or verification is in flight.
    var resending by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    LaunchedEffect(state.busy) { if (!state.busy) { resending = false; submitted = false } }
    val valid = isValidRegionalPhone(phone, countryCode)
    val codeStep = state.phoneStep == PhoneStep.CODE_SENT || (state.busy && (resending || submitted))
    val canSend = !state.busy && valid && state.phoneRemainingSeconds <= 0
    val sendValue = { formattedPhoneForSend(phone, countryCode) }
    val verify = {
        if (!state.busy && code.text.length >= 4) {
            submitted = true
            model.verifySms(code.text)
            code = TextFieldValue()
        }
    }
    // COUI TextField 没有原字段的容器色参数：Rectangle 模式自带
    // 描边容器，只定制描边色（聚焦用品牌色、平时用分隔线色）。
    val fieldColors = TextFieldDefaults.textFieldColors(
        borderColor = COUITheme.colorScheme.primaryText,
        unfocusedBorderColor = COUITheme.colorScheme.divider,
    )

    if (!codeStep) {
        TextField(
            value = phoneDraft,
            onValueChange = { onPhoneChange(regionalPhoneInput(it, countryCode)) },
            label = "手机号",
            backgroundMode = TextFieldMode.Rectangle,
            cornerRadius = 14.dp,
            colors = fieldColors,
            visualTransformation = if (countryCode == "86") MainlandPhoneTransformation else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (canSend) model.sendSms(sendValue()) }),
            isError = (countryCode == "86" && phone.length == 11 && !valid) || (countryCode != "86" && phone.isNotEmpty() && phone.length < 5),
            // COUI TextField 没有 prefix / supportingText 槽位：前缀用 leadingIcon
            // 画，错误提示放在字段下方单独一行。
            // 前缀槽给真实内边距（第十五轮）：原来是裸文本「+86  」紧贴字段
            // 左缘，「+」正落在 14dp 圆角的弧线上，录屏里看着像被裁掉一截。
            // 起始 10dp 让字形离开圆角，尾部 6dp 顶替原来的尾随空格。
            // 区号前缀可点：打开 COUI 区号选择弹窗（上游新增的海外手机号登录）。
            leadingIcon = {
                Row(
                    modifier = Modifier
                        .padding(start = 6.dp, end = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !state.busy, onClickLabel = "选择国家或地区区号") { showRegionPicker = true }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag("account_phone_region"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        "+$countryCode",
                        color = COUITheme.colorScheme.labelSecondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    ExpandableGroupArrow(
                        expanded = showRegionPicker,
                        size = 16.dp,
                        color = COUITheme.colorScheme.labelSecondary,
                    )
                }
            },
            singleLine = true,
            trailingIcon = if (phone.isEmpty() || state.busy) null else ({
                IconButton(onClick = { onPhoneChange(TextFieldValue()) }, modifier = Modifier.testTag("account_phone_clear"), material = false) {
                    Icon(COUIIcons.Close, "清空手机号", Modifier.size(18.dp), tint = COUITheme.colorScheme.labelSecondary)
                }
            }),
            enabled = !state.busy,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentType = ContentType.PhoneNumberNational }
                .testTag("account_phone"),
        )
        val phoneError = when {
            countryCode == "86" && phone.length == 11 && !valid -> "请输入有效的中国大陆手机号"
            countryCode != "86" && phone.isNotEmpty() && phone.length < 5 -> "请输入 5—15 位手机号"
            else -> null
        }
        if (phoneError != null) {
            Text(
                phoneError,
                color = COUITheme.colorScheme.error,
                style = COUITheme.textStyles.bodyXS,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Button(
            onClick = { model.sendSms(sendValue()) },
            enabled = canSend,
            minHeight = 50.dp,
            colors = ButtonDefaults.buttonColorsPrimary(
                color = COUITheme.colorScheme.primary,
                contentColor = COUITheme.colorScheme.onPrimary,
                disabledColor = COUITheme.colorScheme.primary.copy(alpha = 0.36f),
                disabledContentColor = COUITheme.colorScheme.onPrimary.copy(alpha = 0.9f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_sms_send"),
        ) {
            Text(
                text = when {
                    state.busy -> "正在发送…"
                    state.phoneRemainingSeconds > 0 -> "${state.phoneRemainingSeconds} 秒后可重新获取"
                    else -> "获取验证码"
                },
                style = COUITheme.textStyles.bodyL,
                fontWeight = FontWeight.Bold,
            )
        }
        if (showRegionPicker) {
            PhoneRegionPickerDialog(
                selectedCode = countryCode,
                onSelect = { next ->
                    countryCode = next
                    onPhoneChange(TextFieldValue(regionalPhoneDigits(phone, next)))
                    showRegionPicker = false
                },
                onDismiss = { showRegionPicker = false },
            )
        }
    } else {
        val focus = remember { FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            val fallbackMasked = if (countryCode == "86") {
                phone.take(3) + "****" + phone.takeLast(4)
            } else {
                "+$countryCode ${phone.take(2)}****${phone.takeLast(2)}"
            }
            val masked = state.phoneMasked.ifEmpty { fallbackMasked }
            Text("验证码已发送至 $masked", color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyS)
            TextButton(
                text = "更换手机号",
                onClick = { model.cancelLogin(); code = TextFieldValue() },
                colors = ButtonDefaults.textButtonColorsTransparent(textColor = COUITheme.colorScheme.primaryText),
                modifier = Modifier.heightIn(min = 48.dp).testTag("account_sms_cancel"),
            )
        }
        TextField(
            value = code,
            onValueChange = { code = digitInput(it, maxLength = 8) },
            label = "短信验证码",
            backgroundMode = TextFieldMode.Rectangle,
            cornerRadius = 14.dp,
            colors = fieldColors,
            // 验证码用等宽感的大字号：COUI headlineM（20sp）再加字距。
            textStyle = COUITheme.textStyles.headlineM.copy(
                letterSpacing = 4.sp, textAlign = TextAlign.Center, color = COUITheme.colorScheme.labelPrimary,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { verify() }),
            singleLine = true,
            enabled = !state.busy,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focus)
                .semantics { contentType = ContentType.SmsOtpCode }
                .testTag("account_sms_code"),
        )
        Button(
            onClick = { verify() },
            enabled = !state.busy && code.text.length >= 4,
            minHeight = 50.dp,
            colors = ButtonDefaults.buttonColorsPrimary(
                color = COUITheme.colorScheme.primary,
                contentColor = COUITheme.colorScheme.onPrimary,
                disabledColor = COUITheme.colorScheme.primary.copy(alpha = 0.36f),
                disabledContentColor = COUITheme.colorScheme.onPrimary.copy(alpha = 0.9f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_sms_verify"),
        ) {
            Text(if (submitted) "正在验证…" else "验证并登录", style = COUITheme.textStyles.bodyL, fontWeight = FontWeight.Bold)
        }
        TextButton(
            text = when {
                resending -> "正在重新发送…"
                state.phoneRemainingSeconds > 0 -> "${state.phoneRemainingSeconds} 秒后可重新获取"
                else -> "没收到？重新获取"
            },
            onClick = { resending = true; code = TextFieldValue(); model.sendSms(sendValue()) },
            enabled = !state.busy && state.phoneRemainingSeconds <= 0,
            colors = ButtonDefaults.textButtonColorsTransparent(textColor = COUITheme.colorScheme.primaryText),
            textStyle = COUITheme.textStyles.bodyS,
            modifier = Modifier.align(Alignment.CenterHorizontally).testTag("account_sms_send"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QrLoginForm(state: AccountState, model: AccountViewModel) {
    LaunchedEffect(Unit) { if (state.qrBytes == null && !state.busy) model.startQrLogin() }
    val bitmap = remember(state.qrBytes) { decodeAccountQr(state.qrBytes) }
    val qrShape = RoundedCornerShape(20.dp)

    Box(Modifier.fillMaxWidth().padding(top = 2.dp), Alignment.Center) {
        // 二维码底色必须是纯白（扫码对比度要求）：labelOnColor 在浅色/深色
        // 主题下都是纯白，这里用 token 而不用写死 hex。
        Surface(
            shape = qrShape,
            color = COUITheme.colorScheme.labelOnColor,
            modifier = Modifier.widthIn(max = 224.dp).fillMaxWidth().aspectRatio(1f),
        ) {
            Box(Modifier.fillMaxWidth().padding(12.dp), Alignment.Center) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "红果账号登录二维码",
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (state.qrRemainingSeconds > 0) 1f else .3f)
                            .testTag("account_qr_image"),
                    )
                } else {
                    AnimatedLoadingSwap(
                        loading = state.busy,
                        spinner = {
                            CircularProgressIndicator(
                                size = 26.dp,
                                strokeWidth = 2.dp,
                                colors = ProgressIndicatorDefaults.loadingViewColors(foregroundColor = COUITheme.colorScheme.primary),
                            )
                        },
                        content = {},
                    )
                }
            }
        }
    }
    Text(
        text = when {
            bitmap == null -> "用另一台设备上的红果 App 扫码确认"
            state.qrRemainingSeconds > 0 -> "用另一台设备上的红果 App 扫码并确认 · ${state.qrRemainingSeconds} 秒"
            else -> "二维码已过期，请刷新"
        },
        modifier = Modifier.fillMaxWidth().testTag("account_qr_expiry"),
        color = COUITheme.colorScheme.labelSecondary,
        style = COUITheme.textStyles.bodyS,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        // COUI 没有 OutlinedButton：用透明底色的 COUI Button 做描边感缺失的
        // 胶囊按钮（与旁边纯文字的“取消登录”仍能区分）。
        Button(
            onClick = model::startQrLogin,
            enabled = !state.busy || state.qrBytes != null,
            colors = ButtonDefaults.buttonColorsTransparent(contentColor = COUITheme.colorScheme.labelPrimary),
            modifier = Modifier.testTag("account_qr_refresh"),
        ) {
            Text(if (bitmap == null) "获取二维码" else "刷新二维码", fontWeight = FontWeight.SemiBold)
        }
        if (state.qrBytes != null || state.busy) {
            TextButton(
                text = "取消登录",
                onClick = model::cancelLogin,
                colors = ButtonDefaults.textButtonColorsTransparent(textColor = COUITheme.colorScheme.labelSecondary),
                modifier = Modifier.testTag("account_login_cancel"),
            )
        }
    }
}

/** 区号选择：COUI OverlayDialog + 自定义区号输入 + 常用地区列表（上游为 Material AlertDialog，这里直接按 COUI 写）。 */
@Composable
private fun PhoneRegionPickerDialog(
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var custom by remember { mutableStateOf(TextFieldValue()) }
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    OverlayDialog(
        show = true,
        title = "选择国家 / 地区区号",
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismiss,
        customContent = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextField(
                        value = custom,
                        onValueChange = { custom = digitInput(it, maxLength = 4) },
                        label = "自定义区号",
                        backgroundMode = TextFieldMode.Rectangle,
                        cornerRadius = 12.dp,
                        singleLine = true,
                        leadingIcon = {
                            Text("+", color = COUITheme.colorScheme.labelSecondary, modifier = Modifier.padding(start = 10.dp, end = 2.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (custom.text.isNotEmpty()) onSelect(custom.text) }),
                        modifier = Modifier.weight(1f).testTag("account_phone_region_custom"),
                    )
                    Button(
                        onClick = { if (custom.text.isNotEmpty()) onSelect(custom.text) },
                        enabled = custom.text.isNotEmpty(),
                        minWidth = 0.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        modifier = Modifier.testTag("account_phone_region_custom_confirm"),
                    ) { Text("使用", style = COUITheme.textStyles.bodyM, color = COUITheme.colorScheme.onPrimary) }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    PhoneRegions.forEachIndexed { index, region ->
                        val selected = region.code == selectedCode
                        BasicComponent(
                            modifier = Modifier.testTag("account_phone_region_${region.code}"),
                            title = region.name,
                            titleColor = if (selected) BasicComponentDefaults.titleColor(color = COUITheme.colorScheme.primaryText)
                                else BasicComponentDefaults.titleColor(),
                            endActions = {
                                Text(
                                    "+${region.code}",
                                    style = COUITheme.textStyles.bodyM,
                                    color = if (selected) COUITheme.colorScheme.primaryText else COUITheme.colorScheme.labelTertiary,
                                )
                            },
                            cardListPosition = cardListPositionOf(index, PhoneRegions.size),
                            selected = selected,
                            onClick = { onSelect(region.code) },
                        )
                    }
                }
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = "关闭", onClick = onDismiss),
            positive = null,
        )
    }
}
