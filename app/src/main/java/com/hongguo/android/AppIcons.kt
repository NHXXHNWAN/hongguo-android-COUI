package com.hongguo.android

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/**
 * COUI 第二十二轮起只剩 COUI 2.1.0 图标集里找不到对应的几枚自绘图标（24×24 视框、圆头圆角描边）：
 * 画中画（「更多」面板小窗播放）、Wi‑Fi（离线下载「仅 Wi‑Fi」）；另保留 TV 端侧栏用的五枚
 * （首页 / 发现 / 搜索 / 片单 / 我的），TV UI 按 README 保留上游交互，不改。
 * 手机端其余图标全部改用 COUIIcons；新增图标先查 COUIIcons，确实没有再加到这里。
 */
internal object AppIcons {
    private const val VIEWPORT = 24f
    private const val STROKE = 1.72f
    private val InkBrush = SolidColor(Color.Black)

    // ==================== 手机端：COUI 没有对应的 ====================

    val PictureInPicture: ImageVector by lazy {
        icon("PictureInPicture") {
            strokePath { roundRect(2.8f, 4.7f, 21.2f, 19.3f, 3.1f) }
            fillPath { roundRect(11.6f, 11.5f, 18.6f, 16.7f, 1.55f) }
        }
    }

    val Wifi: ImageVector by lazy {
        icon("Wifi") {
            strokePath {
                moveTo(3.4f, 9.6f)
                arcTo(12.2f, 12.2f, 0f, false, true, 20.6f, 9.6f)
                moveTo(6.6f, 13.0f)
                arcTo(7.8f, 7.8f, 0f, false, true, 17.4f, 13.0f)
                moveTo(9.8f, 16.3f)
                arcTo(3.2f, 3.2f, 0f, false, true, 14.2f, 16.3f)
            }
            fillPath { circle(12f, 19.1f, 1.35f) }
        }
    }

    /**
     * 下一集（第二十三轮横屏底栏）：COUI 2.1.0 图标集没有 skip-next / 下一曲。照 COUIIcons.Play / Pause 的
     * 实心写法（Play = `M8,5v14l11,-7z`，ColorOS 相册）画：实心三角 + 圆角竖条，同 24 视框。
     */
    val SkipNext: ImageVector by lazy {
        icon("SkipNext", autoMirror = true) {
            fillPath {
                moveTo(6f, 5.5f)
                lineTo(6f, 18.5f)
                lineTo(15.5f, 12f)
                close()
            }
            fillPath { roundRect(16.4f, 5.5f, 18.4f, 18.5f, 1f) }
        }
    }

    // ==================== TV 端（按 README 保留上游交互，TvActivity 侧栏仍用这五枚） ====================

    val Home: ImageVector by lazy {
        icon("Home") {
            strokePath {
                roundedPolygon(
                    listOf(
                        12f to 3.3f,
                        20.2f to 9.8f,
                        20.2f to 19.8f,
                        3.8f to 19.8f,
                        3.8f to 9.8f,
                    ),
                    cornerRadius = { i -> if (i == 0) 2.2f else if (i == 1 || i == 4) 1.8f else 2.5f },
                )
            }
            strokePath {
                moveTo(9.4f, 19.8f)
                lineTo(9.4f, 15.2f)
                arcTo(2.6f, 2.6f, 0f, false, true, 14.6f, 15.2f)
                lineTo(14.6f, 19.8f)
            }
        }
    }

    val Explore: ImageVector by lazy {
        icon("Explore") {
            strokePath { circle(12f, 12f, 8.9f) }
            strokePath {
                roundedPolygon(
                    listOf(15.6f to 8.4f, 13.7f to 13.7f, 8.4f to 15.6f, 10.3f to 10.3f),
                    cornerRadius = { 0.75f },
                )
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            strokePath(width = 1.85f) {
                circle(10.8f, 10.8f, 6.6f)
                moveTo(15.7f, 15.7f)
                lineTo(20.0f, 20.0f)
            }
        }
    }

    val Bookmarks: ImageVector by lazy {
        icon("Bookmarks") {
            strokePath {
                moveTo(5.2f, 8.2f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7.7f, 5.7f)
                lineTo(13.3f, 5.7f)
                arcTo(2.5f, 2.5f, 0f, false, true, 15.8f, 8.2f)
                lineTo(15.8f, 19.6f)
                quadTo(15.8f, 20.5f, 15.0f, 20.0f)
                lineTo(11.0f, 17.4f)
                quadTo(10.5f, 17.1f, 10.0f, 17.4f)
                lineTo(6.0f, 20.0f)
                quadTo(5.2f, 20.5f, 5.2f, 19.6f)
                close()

                moveTo(8.8f, 3.4f)
                lineTo(16.2f, 3.4f)
                arcTo(2.5f, 2.5f, 0f, false, true, 18.7f, 5.9f)
                lineTo(18.7f, 16.8f)
            }
        }
    }

    val Person: ImageVector by lazy {
        icon("Person") {
            strokePath {
                circle(12f, 7.8f, 3.7f)
                moveTo(4.7f, 19.6f)
                curveTo(4.7f, 15.8f, 7.9f, 13.8f, 12f, 13.8f)
                curveTo(16.1f, 13.8f, 19.3f, 15.8f, 19.3f, 19.6f)
            }
        }
    }

    private fun icon(name: String, autoMirror: Boolean = false, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = "AppIcons.$name",
            defaultWidth = VIEWPORT.dp,
            defaultHeight = VIEWPORT.dp,
            viewportWidth = VIEWPORT,
            viewportHeight = VIEWPORT,
            autoMirror = autoMirror,
        ).apply(block).build()

    private fun ImageVector.Builder.strokePath(width: Float = STROKE, block: PathBuilder.() -> Unit) {
        path(
            stroke = InkBrush,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    private fun ImageVector.Builder.fillPath(evenOdd: Boolean = false, block: PathBuilder.() -> Unit) {
        path(
            fill = InkBrush,
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            pathBuilder = block,
        )
    }

    private fun PathBuilder.roundRect(left: Float, top: Float, right: Float, bottom: Float, radius: Float) {
        val r = radius.coerceAtMost(minOf(right - left, bottom - top) / 2f)
        moveTo(left + r, top)
        lineTo(right - r, top)
        arcTo(r, r, 0f, false, true, right, top + r)
        lineTo(right, bottom - r)
        arcTo(r, r, 0f, false, true, right - r, bottom)
        lineTo(left + r, bottom)
        arcTo(r, r, 0f, false, true, left, bottom - r)
        lineTo(left, top + r)
        arcTo(r, r, 0f, false, true, left + r, top)
        close()
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx + r, cy)
        arcTo(r, r, 0f, false, true, cx - r, cy)
        arcTo(r, r, 0f, false, true, cx + r, cy)
        close()
    }

    private fun PathBuilder.roundedPolygon(points: List<Pair<Float, Float>>, cornerRadius: (Int) -> Float) {
        val n = points.size
        for (i in 0 until n) {
            val prev = points[(i + n - 1) % n]
            val curr = points[i]
            val next = points[(i + 1) % n]
            val dPrev = hypot(prev.first - curr.first, prev.second - curr.second)
            val dNext = hypot(next.first - curr.first, next.second - curr.second)
            val r = cornerRadius(i).coerceAtMost(minOf(dPrev, dNext) * 0.46f)
            val sx = curr.first + (prev.first - curr.first) / dPrev * r
            val sy = curr.second + (prev.second - curr.second) / dPrev * r
            val ex = curr.first + (next.first - curr.first) / dNext * r
            val ey = curr.second + (next.second - curr.second) / dNext * r
            if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
            quadTo(curr.first, curr.second, ex, ey)
        }
        close()
    }
}
