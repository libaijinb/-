package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = com.example.ui.theme.Fg2Color,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.sp
) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Header -> {
                    Text(
                        text = block.text,
                        color = if (block.level == 1) com.example.ui.theme.AccentColor else com.example.ui.theme.FgColor,
                        fontSize = when (block.level) {
                            1 -> (fontSize.value + 3f).sp
                            2 -> (fontSize.value + 1.5f).sp
                            else -> (fontSize.value + 0.5f).sp
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }
                is MarkdownBlock.ListItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent * 10).dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "• ",
                            color = com.example.ui.theme.AccentColor,
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = renderInlineMarkdown(block.text),
                            color = textColor,
                            fontSize = fontSize,
                            lineHeight = (fontSize.value * 1.45f).sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MarkdownBlock.CodeBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = com.example.ui.theme.SurfaceInset.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Text(
                            text = block.code,
                            color = com.example.ui.theme.FgColor,
                            fontSize = (fontSize.value - 1.5f).sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = (fontSize.value * 1.25f).sp
                        )
                    }
                }
                is MarkdownBlock.Paragraph -> {
                    Text(
                        text = renderInlineMarkdown(block.text),
                        color = textColor,
                        fontSize = fontSize,
                        lineHeight = (fontSize.value * 1.45f).sp
                    )
                }
            }
        }
    }
}

sealed class MarkdownBlock {
    data class Header(val text: String, val level: Int) : MarkdownBlock()
    data class ListItem(val text: String, val indent: Int) : MarkdownBlock()
    data class CodeBlock(val code: String) : MarkdownBlock()
    data class Paragraph(val text: String) : MarkdownBlock()
}

fun parseMarkdown(text: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val lines = text.split("\n")
    var inCodeBlock = false
    val codeContent = StringBuilder()
    
    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.startsWith("```")) {
            if (inCodeBlock) {
                blocks.add(MarkdownBlock.CodeBlock(codeContent.toString().trimEnd()))
                codeContent.clear()
                inCodeBlock = false
            } else {
                inCodeBlock = true
            }
            continue
        }
        
        if (inCodeBlock) {
            codeContent.append(line).append("\n")
            continue
        }
        
        if (trimmed.isEmpty()) {
            continue
        }
        
        if (trimmed.startsWith("#")) {
            val level = trimmed.takeWhile { it == '#' }.length
            val headerText = trimmed.drop(level).trim()
            blocks.add(MarkdownBlock.Header(headerText, level))
        } else if (trimmed.startsWith("* ") || trimmed.startsWith("- ") || trimmed.startsWith("• ")) {
            val indent = line.takeWhile { it.isWhitespace() }.length / 2
            val itemText = trimmed.substring(2).trim()
            blocks.add(MarkdownBlock.ListItem(itemText, indent))
        } else {
            blocks.add(MarkdownBlock.Paragraph(line))
        }
    }
    
    if (inCodeBlock && codeContent.isNotEmpty()) {
        blocks.add(MarkdownBlock.CodeBlock(codeContent.toString().trimEnd()))
    }
    
    return blocks
}

fun renderInlineMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            if (text.startsWith("**", i)) {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            } else if (text.startsWith("*", i) && !text.startsWith("**", i)) {
                val end = text.indexOf("*", i + 1)
                if (end != -1) {
                    withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append("*")
                    i += 1
                }
            } else if (text.startsWith("`", i)) {
                val end = text.indexOf("`", i + 1)
                if (end != -1) {
                    withStyle(style = SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = Color(0x1A000000),
                        fontWeight = FontWeight.Medium
                    )) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append("`")
                    i += 1
                }
            } else {
                append(text[i])
                i++
            }
        }
    }
}
