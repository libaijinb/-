package com.example.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 16.dp,
    lightColor1: Color = Color(0xE6FFFFFF), // 0.90
    lightColor2: Color = Color(0xA6FFFFFF), // 0.65
    darkColor1: Color = Color(0x2E000000),  // 0.18
    darkColor2: Color = Color(0x1A000000)   // 0.10
) = this.drawBehind {
    drawIntoCanvas { canvas ->
        val cornerPx = cornerRadius.toPx()

        val drawShadow = { dx: Dp, dy: Dp, blur: Dp, color: Color ->
            val paint = Paint().apply {
                this.color = Color.White
                val frameworkPaint = asFrameworkPaint()
                frameworkPaint.setShadowLayer(
                    blur.toPx(),
                    dx.toPx(),
                    dy.toPx(),
                    color.toArgb()
                )
            }
            canvas.drawRoundRect(
                left = 0f, top = 0f, right = size.width, bottom = size.height,
                radiusX = cornerPx, radiusY = cornerPx, paint = paint
            )
        }

        // Dark shadows (bottom right)
        drawShadow(5.dp, 5.dp, 10.dp, darkColor1)
        drawShadow(12.dp, 12.dp, 24.dp, darkColor2)
        
        // Light shadows (top left)
        drawShadow(-5.dp, -5.dp, 10.dp, lightColor1)
        drawShadow(-12.dp, -12.dp, 24.dp, lightColor2)
    }
}

fun Modifier.neumorphicFlat(
    cornerRadius: Dp = 16.dp,
    lightColor: Color = Color(0xE6FFFFFF),
    darkColor1: Color = Color(0x2E000000),
    darkColor2: Color = Color(0x0D000000)
) = this.drawBehind {
    drawIntoCanvas { canvas ->
        val cornerPx = cornerRadius.toPx()

        val drawShadow = { dx: Dp, dy: Dp, blur: Dp, color: Color ->
            val paint = Paint().apply {
                this.color = Color.White
                val frameworkPaint = asFrameworkPaint()
                frameworkPaint.setShadowLayer(
                    blur.toPx(),
                    dx.toPx(),
                    dy.toPx(),
                    color.toArgb()
                )
            }
            canvas.drawRoundRect(
                left = 0f, top = 0f, right = size.width, bottom = size.height,
                radiusX = cornerPx, radiusY = cornerPx, paint = paint
            )
        }

        drawShadow(2.dp, 2.dp, 5.dp, darkColor1)
        drawShadow(6.dp, 6.dp, 14.dp, darkColor2)
        drawShadow(-2.dp, -2.dp, 5.dp, lightColor)
    }
}

fun Modifier.neumorphicInset(
    cornerRadius: Dp = 16.dp,
    lightColor: Color = Color(0x66FFFFFF),
    darkColor: Color = Color(0x1A000000)
) = this.drawBehind {
    val strokeWidth = 3.dp.toPx()
    val cornerPx = cornerRadius.toPx()
    
    drawRoundRect(
        color = darkColor,
        size = size,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx)
    )
    
    drawRoundRect(
        color = lightColor,
        topLeft = androidx.compose.ui.geometry.Offset(strokeWidth/2, strokeWidth/2),
        size = size.copy(width = size.width - strokeWidth, height = size.height - strokeWidth),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx)
    )
}
