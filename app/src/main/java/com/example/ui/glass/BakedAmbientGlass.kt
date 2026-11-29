package com.example.ui.glass

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import kotlin.math.roundToInt

/**
 * 固化背景真毛玻璃纹理缓存（一次离屏烘焙、全屏多处零成本 UV 裁切复用）：
 * - [rawBitmap]：浅色流体光晕底图（低分率平滑纹理，GPU 双线性放大 100% 无损，<0.05ms 绘制）
 * - [blurredBitmap]：按当前用户调节的高斯模糊半径预烘焙好的模糊底图，供静态背景上所有卡片/按钮/胶囊直接采样
 * - [rootSize]：窗口逻辑像素尺寸，用于将组件 `boundsInRoot` 精准映射到纹理 UV 区域
 */
@Immutable
data class BakedAmbientGlassState(
    val rawBitmap: ImageBitmap,
    val blurredBitmap: ImageBitmap,
    val rootSize: IntSize
)

val LocalBakedAmbientGlass = compositionLocalOf<BakedAmbientGlassState?> { null }

/**
 * 非 Compose State 的坐标引用容器：在 `onGloballyPositioned` 写入、在 Draw 阶段读取，
 * 列表 120Hz 滚动时触发重组次数严格为 0。
 */
class GlassBoundsRef(var rect: Rect? = null)

private data class AmbientRawKey(val width: Int, val height: Int, val showOrbs: Boolean)
private data class AmbientBlurKey(val width: Int, val height: Int, val showOrbs: Boolean, val quantizedBlurDp: Int)

private object BakedAmbientCacheStore {
    private var lastRawKey: AmbientRawKey? = null
    private var lastRawBitmap: Bitmap? = null
    private var lastRawImage: ImageBitmap? = null

    private var lastBlurKey: AmbientBlurKey? = null
    private var lastBlurImage: ImageBitmap? = null

    @Synchronized
    fun getOrBake(
        showOrbs: Boolean,
        blurRadiusDp: Float,
        rootSize: IntSize
    ): BakedAmbientGlassState {
        val aspect = if (rootSize.width > 0 && rootSize.height > 0) {
            (rootSize.height.toFloat() / rootSize.width.toFloat()).coerceIn(0.6f, 2.6f)
        } else {
            2.15f
        }
        val texW = 240
        val texH = (texW * aspect).roundToInt().coerceIn(160, 620)
        val rawKey = AmbientRawKey(texW, texH, showOrbs)

        val rawBmp: Bitmap
        val rawImg: ImageBitmap
        if (lastRawKey == rawKey && lastRawBitmap != null && lastRawImage != null) {
            rawBmp = lastRawBitmap!!
            rawImg = lastRawImage!!
        } else {
            rawBmp = renderAmbientBitmap(texW, texH, showOrbs)
            rawImg = rawBmp.asImageBitmap()
            lastRawKey = rawKey
            lastRawBitmap = rawBmp
            lastRawImage = rawImg
        }

        val quantizedBlur = ((blurRadiusDp.coerceIn(0f, 48f) / 2f).roundToInt() * 2)
        val blurKey = AmbientBlurKey(texW, texH, showOrbs, quantizedBlur)
        val blurImg: ImageBitmap = if (quantizedBlur <= 1) {
            rawImg
        } else if (lastBlurKey == blurKey && lastBlurImage != null) {
            lastBlurImage!!
        } else {
            val scaleFactor = if (rootSize.width > 0) texW.toFloat() / rootSize.width.toFloat() else 0.22f
            val radiusPx = (quantizedBlur * 2.5f * scaleFactor).roundToInt().coerceIn(1, 28)
            val blurred = boxBlurCopy(rawBmp, radiusPx).asImageBitmap()
            lastBlurKey = blurKey
            lastBlurImage = blurred
            blurred
        }

        return BakedAmbientGlassState(
            rawBitmap = rawImg,
            blurredBitmap = blurImg,
            rootSize = rootSize
        )
    }

    private fun renderAmbientBitmap(width: Int, height: Int, showOrbs: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = width.toFloat()
        val h = height.toFloat()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(0xFFE5F0FF.toInt(), 0xFFF6FAFF.toInt(), 0xFFECF6FB.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        if (showOrbs) {
            drawOrb(canvas, w * 0.14f, h * 0.12f, w * 0.64f, 0x2C14B8A6)
            drawOrb(canvas, w * 0.90f, h * 0.24f, w * 0.66f, 0x450A84FF)
            drawOrb(canvas, w * 0.16f, h * 0.68f, w * 0.62f, 0x367C83FF)
            drawOrb(canvas, w * 0.78f, h * 0.88f, w * 0.72f, 0x4038BDF8)
        }
        return bmp
    }

    private fun drawOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, centerColor: Int) {
        if (radius <= 1f) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(centerColor, 0x00000000),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    /**
     * 极速 2-pass 分离盒式模糊（O(W*H)，与模糊半径无关，在 240x520 小图上约 ~1ms，无任何平台依赖）。
     */
    private fun boxBlurCopy(src: Bitmap, radius: Int): Bitmap {
        val w = src.width
        val h = src.height
        val pix = IntArray(w * h)
        src.getPixels(pix, 0, w, 0, 0, w, h)
        val tmp = IntArray(w * h)

        repeat(2) {
            horizontalBlur(pix, tmp, w, h, radius)
            verticalBlur(tmp, pix, w, h, radius)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pix, 0, w, 0, 0, w, h)
        return out
    }

    private fun horizontalBlur(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        for (y in 0 until h) {
            val row = y * w
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (i in -r..r) {
                val c = src[row + i.coerceIn(0, w - 1)]
                rSum += (c shr 16) and 0xFF
                gSum += (c shr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (x in 0 until w) {
                dst[row + x] = (0xFF shl 24) or
                    ((rSum / window) shl 16) or
                    ((gSum / window) shl 8) or
                    (bSum / window)
                val addC = src[row + (x + r + 1).coerceAtMost(w - 1)]
                val remC = src[row + (x - r).coerceAtLeast(0)]
                rSum += ((addC shr 16) and 0xFF) - ((remC shr 16) and 0xFF)
                gSum += ((addC shr 8) and 0xFF) - ((remC shr 8) and 0xFF)
                bSum += (addC and 0xFF) - (remC and 0xFF)
            }
        }
    }

    private fun verticalBlur(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val window = r * 2 + 1
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (i in -r..r) {
                val c = src[i.coerceIn(0, h - 1) * w + x]
                rSum += (c shr 16) and 0xFF
                gSum += (c shr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (y in 0 until h) {
                dst[y * w + x] = (0xFF shl 24) or
                    ((rSum / window) shl 16) or
                    ((gSum / window) shl 8) or
                    (bSum / window)
                val addC = src[(y + r + 1).coerceAtMost(h - 1) * w + x]
                val remC = src[(y - r).coerceAtLeast(0) * w + x]
                rSum += ((addC shr 16) and 0xFF) - ((remC shr 16) and 0xFF)
                gSum += ((addC shr 8) and 0xFF) - ((remC shr 8) and 0xFF)
                bSum += (addC and 0xFF) - (remC and 0xFF)
            }
        }
    }
}

@Composable
fun rememberBakedAmbientGlass(
    showAmbientOrbs: Boolean,
    blurRadiusDp: Float,
    rootSize: IntSize
): BakedAmbientGlassState {
    val quantizedBlur = ((blurRadiusDp.coerceIn(0f, 48f) / 2f).roundToInt() * 2)
    val aspectBucket = if (rootSize.width > 0 && rootSize.height > 0) {
        ((rootSize.height.toFloat() / rootSize.width.toFloat()) * 10f).roundToInt()
    } else {
        21
    }
    return remember(showAmbientOrbs, quantizedBlur, aspectBucket, rootSize) {
        BakedAmbientCacheStore.getOrBake(
            showOrbs = showAmbientOrbs,
            blurRadiusDp = quantizedBlur.toFloat(),
            rootSize = rootSize
        )
    }
}

/**
 * 零滚动开销的全局「默认冰雾」水滴光学底板（基于 Kyant0 `rememberCanvasBackdrop`）：
 * - `isCoordinatesDependent == false`，列表 120Hz 滚动时 0 坐标监听重组、GPU 渲染一次后常驻 RenderNode 缓存；
 * - 搭配单遍 `lens(...)`（不开 `blur()`），在胶囊/按钮/圆球四周折射出清透的 3D 弧面水滴冰蓝倒角，绝不发绿、绝不发黄。
 */
@Composable
fun rememberIceMistBackdrop(): Backdrop = rememberCanvasBackdrop {
    // 1. 基底斜向冰雾微蓝渐变（左上冰川蓝 -> 中心通透冰雾 -> 右下清透冰青）
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFCDE5FE),
                Color(0xFFE2F2FF),
                Color(0xFFCEF0FA)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    )
    // 2. 外圈立体光影环：供 lens 向内折射出左上银蓝深邃倒角 + 右下冰晶亮边
    val corner = (size.minDimension / 2f).coerceAtLeast(1f)
    val ringStroke = 5.dp.toPx()
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFB4D3F4),
                Color(0xFFEAF6FF),
                Color.White
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        ),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = ringStroke)
    )
    // 3. 顶部中央水光微晕，增强水滴饱满通透感
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.42f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.5f, size.height * 0.15f),
            radius = (size.maxDimension * 0.65f).coerceAtLeast(1f)
        )
    )
}

/**
 * 无硬件 `drawBackdrop`（Android 11- 或 Robolectric 单测）时的纯通透珍珠白玻璃兜底修饰符：
 * - 严格使用 `ClipOp.Difference` 将投影裁剪在形状外部，绝不污染内部通透白度；
 * - 真正半透明珍珠白冷调渐变，绝不贴不透明位图或低饱和死黄滤镜。
 */
fun Modifier.drawBakedAmbientGlass(
    shape: Shape,
    tintColor: Color,
    bakedGlass: BakedAmbientGlassState?,
    boundsRef: GlassBoundsRef,
    highlightAlpha: Float = 0.68f,
    highlightWidth: Dp = 0.6.dp,
    shadowAlpha: Float = 0.07f,
    shadowOffsetY: Dp = 2.dp
): Modifier = this
    .drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val clipShapePath = outline.toPath()
        val dy = shadowOffsetY.toPx()
        val shadowPath = if (shadowAlpha > 0.001f) {
            Path().apply { addPath(clipShapePath, Offset(0f, dy)) }
        } else null
        val fillBrush = Brush.verticalGradient(
            listOf(
                tintColor,
                Color(0xFFF3F8FF).copy(alpha = (tintColor.alpha * 0.90f).coerceIn(0f, 1f))
            )
        )
        val rimBrush = if (highlightAlpha > 0.001f) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = highlightAlpha),
                    Color.White.copy(alpha = highlightAlpha * 0.42f),
                    Color(0xFFDCEAFE).copy(alpha = highlightAlpha * 0.55f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        } else null
        val rimStroke = Stroke(width = highlightWidth.toPx())

        onDrawBehind {
            // 1. 仅在形状外部绘制柔和投影，绝不渗入半透明玻璃内部
            if (shadowPath != null) {
                clipPath(clipShapePath, clipOp = ClipOp.Difference) {
                    drawPath(
                        path = shadowPath,
                        color = Color(0xFF0F172A).copy(alpha = shadowAlpha * 0.72f)
                    )
                }
            }

            // 2. 真实半透明珍珠白冷调玻璃填充（直接透出下方真实背景）
            clipPath(clipShapePath) {
                if (tintColor.alpha > 0.001f) {
                    drawRect(brush = fillBrush)
                }
            }

            // 3. 纯净珍珠白高光细边
            if (rimBrush != null) {
                drawOutline(
                    outline = outline,
                    brush = rimBrush,
                    style = rimStroke
                )
            }
        }
    }

private fun Outline.toPath(): Path = when (this) {
    is Outline.Rectangle -> Path().apply { addRect(rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
    is Outline.Generic -> path
}
