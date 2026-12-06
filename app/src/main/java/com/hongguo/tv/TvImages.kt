package com.hongguo.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import com.hongguo.android.ui.AppMotion

/**
 * TV 端图片请求的统一入口（第十三轮一致性补漏）：此前 TV 卡片直接拿 URL 字符串当
 * model，没有任何加载淡入，与手机端 PosterImage 的淡入不一致。统一在这里构建带
 * [AppMotion.ImageCrossfadeMillis] 淡入的请求，时长与手机端同一常量。
 */
@Composable
internal fun rememberTvCoverRequest(url: String): ImageRequest {
    val context = LocalContext.current
    return remember(context, url) {
        ImageRequest.Builder(context).data(url).crossfade(AppMotion.ImageCrossfadeMillis).build()
    }
}
