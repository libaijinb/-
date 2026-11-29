package com.example.ui

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.SignalBlue
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState

/**
 * 基于开源 `multiplatform-markdown-renderer-m3` 引擎的 Apple HIG 排版封装，
 * 完整支持 GFM 标题、列表、引用、表格、围栏代码块与链接，彻底取代手写正则解析器。
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = Fg2Color,
    fontSize: TextUnit = 14.5.sp,
    selectable: Boolean = false,
    syncParseLimit: Int = 240
) {
    val bodyLineHeight = (fontSize.value * 1.52f).sp
    val baseDisplayMedium = MaterialTheme.typography.displayMedium
    val baseHeadlineMedium = MaterialTheme.typography.headlineMedium
    val baseTitleLarge = MaterialTheme.typography.titleLarge

    val colors = markdownColor(
        text = textColor,
        codeBackground = Color(0xFFEAF1FA),
        inlineCodeBackground = Color(0x140F172A),
        dividerColor = Color(0x1F0F172A),
        tableBackground = Color(0xFFF3F7FD)
    )
    val bodyStyle = androidx.compose.runtime.remember(textColor, fontSize) {
        TextStyle(
            color = textColor,
            fontSize = fontSize,
            lineHeight = bodyLineHeight,
            fontFamily = FontFamily.SansSerif
        )
    }
    val typography = markdownTypography(
        h1 = androidx.compose.runtime.remember(baseDisplayMedium, fontSize) {
            baseDisplayMedium.copy(
                color = FgColor,
                fontSize = (fontSize.value + 7f).sp,
                lineHeight = ((fontSize.value + 7f) * 1.32f).sp,
                fontWeight = FontWeight.Bold
            )
        },
        h2 = androidx.compose.runtime.remember(baseHeadlineMedium, fontSize) {
            baseHeadlineMedium.copy(
                color = FgColor,
                fontSize = (fontSize.value + 4f).sp,
                lineHeight = ((fontSize.value + 4f) * 1.35f).sp,
                fontWeight = FontWeight.Bold
            )
        },
        h3 = androidx.compose.runtime.remember(baseTitleLarge, fontSize) {
            baseTitleLarge.copy(
                color = FgColor,
                fontSize = (fontSize.value + 2f).sp,
                lineHeight = ((fontSize.value + 2f) * 1.38f).sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        h4 = bodyStyle.copy(color = FgColor, fontWeight = FontWeight.SemiBold),
        h5 = bodyStyle.copy(color = FgColor, fontWeight = FontWeight.SemiBold),
        h6 = bodyStyle.copy(color = Fg2Color, fontWeight = FontWeight.SemiBold),
        text = bodyStyle,
        paragraph = bodyStyle,
        ordered = bodyStyle,
        bullet = bodyStyle,
        list = bodyStyle,
        quote = bodyStyle.copy(color = Fg2Color),
        code = androidx.compose.runtime.remember(fontSize) {
            TextStyle(
                color = FgColor,
                fontSize = (fontSize.value - 1.5f).coerceAtLeast(12f).sp,
                lineHeight = ((fontSize.value - 1.5f).coerceAtLeast(12f) * 1.45f).sp,
                fontFamily = FontFamily.Monospace
            )
        },
        inlineCode = androidx.compose.runtime.remember(fontSize) {
            TextStyle(
                color = FgColor,
                fontSize = (fontSize.value - 1f).coerceAtLeast(12f).sp,
                fontFamily = FontFamily.Monospace
            )
        },
        textLink = androidx.compose.runtime.remember {
            TextLinkStyles(
                style = SpanStyle(
                    color = SignalBlue,
                    textDecoration = TextDecoration.Underline,
                    fontWeight = FontWeight.Medium
                )
            )
        },
        table = bodyStyle.copy(fontSize = (fontSize.value - 1f).coerceAtLeast(12.5f).sp)
    )

    // 短内容同步零闪烁，长笔记/长对话自动移出主线程异步解析 AST
    val markdownState = rememberMarkdownState(
        content = markdown,
        retainState = true,
        immediate = markdown.length < syncParseLimit
    )

    if (selectable) {
        SelectionContainer(modifier = modifier) {
            Markdown(
                markdownState = markdownState,
                colors = colors,
                typography = typography
            )
        }
    } else {
        Markdown(
            markdownState = markdownState,
            colors = colors,
            typography = typography,
            modifier = modifier
        )
    }
}
