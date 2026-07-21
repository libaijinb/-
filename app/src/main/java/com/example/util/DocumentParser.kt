package com.example.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.InputStream
import java.util.zip.ZipInputStream
import com.example.data.SourceBlock
import com.example.data.StructuredSource
import java.util.zip.ZipEntry

object DocumentParser {

    fun parseStructured(context: Context, uri: Uri, mimeType: String = context.contentResolver.getType(uri).orEmpty()): StructuredSource {
        val name = getFileName(context, uri)
        val lower = (uri.toString() + " " + mimeType).lowercase()
        return when {
            lower.contains("pdf") -> parsePdf(context, uri, name)
            lower.contains("wordprocessingml") || lower.contains("docx") -> parseDocx(context, uri, name)
            else -> parseText(context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty(), name, mimeType)
        }
    }

    fun parseBytes(bytes: ByteArray, title: String, mimeType: String): StructuredSource {
        val lower = mimeType.lowercase()
        return when {
            lower.contains("wordprocessingml") || title.lowercase().endsWith(".docx") -> parseDocxBytes(bytes, title, mimeType)
            else -> parseText(bytes.toString(Charsets.UTF_8), title, mimeType)
        }
    }

    fun extractDocxMedia(bytes: ByteArray): Map<String, ByteArray> {
        val media = linkedMapOf<String, ByteArray>()
        ZipInputStream(bytes.inputStream()).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                if (!entry!!.isDirectory && entry!!.name.startsWith("word/media/")) {
                    media[entry!!.name.substringAfterLast('/')] = zip.readBytes()
                }
                entry = zip.nextEntry
            }
        }
        return media
    }

    /**
     * Get the visible file name from a Uri, stripping the file extension.
     */
    fun getFileName(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (columnIndex != -1) {
                            result = cursor.getString(columnIndex)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        // Remove extension if present
        if (result != null && result!!.contains(".")) {
            result = result!!.substring(0, result!!.lastIndexOf('.'))
        }
        return result ?: "未命名文档"
    }

    /**
     * Parse text from PDF Uri using PDFBox-Android.
     */
    fun extractTextFromPdf(context: Context, uri: Uri): String {
        return try {
            // Initialize PDFBox resource loader
            PDFBoxResourceLoader.init(context.applicationContext)
            
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                PDDocument.load(inputStream).use { pdDocument ->
                    val stripper = PDFTextStripper()
                    stripper.getText(pdDocument)
                }
            } ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("PDF 解析失败: ${e.localizedMessage}")
        }
    }

    /**
     * Parse text from DOCX Uri without needing massive Apache POI dependency.
     */
    fun extractTextFromDocx(context: Context, uri: Uri): String {
        return try {
            val extractedText = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                ZipInputStream(inputStream).use { zipInputStream ->
                    var entry = zipInputStream.nextEntry
                    var foundText: String? = null
                    while (entry != null) {
                        if (entry.name == "word/document.xml") {
                            val xmlContent = zipInputStream.bufferedReader(Charsets.UTF_8).readText()
                            val textBuilder = StringBuilder()
                            
                            // Parse paragraphs in word/document.xml
                            val paragraphs = Regex("<w:p\\b.*?>(.*?)</w:p>")
                            paragraphs.findAll(xmlContent).forEach { paragraphMatch ->
                                val paragraphXml = paragraphMatch.groupValues[1]
                                val tRegex = Regex("<w:t\\b.*?>(.*?)</w:t>")
                                val pText = tRegex.findAll(paragraphXml).map { tMatch ->
                                    tMatch.groupValues[1]
                                        .replace("&amp;", "&")
                                        .replace("&lt;", "<")
                                        .replace("&gt;", ">")
                                        .replace("&quot;", "\"")
                                        .replace("&apos;", "'")
                                }.joinToString("")
                                
                                if (pText.isNotEmpty()) {
                                    textBuilder.append(pText).append("\n")
                                }
                            }
                            foundText = textBuilder.toString()
                            break
                        }
                        entry = zipInputStream.nextEntry
                    }
                    foundText
                }
            }
            extractedText ?: throw Exception("未在 DOCX 文件中找到 word/document.xml")
        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Word (DOCX) 解析失败: ${e.localizedMessage}")
        }
    }

    private fun parseText(text: String, title: String, mimeType: String): StructuredSource {
        val isMarkdown = mimeType.contains("markdown", ignoreCase = true)
        val blocks = text.replace("\r\n", "\n").split('\n').mapIndexedNotNull { index, line ->
            if (line.isBlank()) null else {
                val hashes = line.takeWhile { it == '#' }.length
                val value = line.drop(hashes).trim()
                val inferredLevel = when {
                    hashes > 0 -> hashes
                    isMarkdown -> 0
                    else -> inferHeadingLevel(value)
                }
                SourceBlock("p-${index + 1}", if (inferredLevel > 0) "heading" else "paragraph", value, inferredLevel, null)
            }
        }
        return StructuredSource(title, mimeType, blocks)
    }

    private fun parsePdf(context: Context, uri: Uri, title: String): StructuredSource {
        PDFBoxResourceLoader.init(context.applicationContext)
        val blocks = mutableListOf<SourceBlock>()
        context.contentResolver.openInputStream(uri)?.use { input ->
            PDDocument.load(input).use { document ->
                document.pages.forEachIndexed { pageIndex, _ ->
                    val stripper = PDFTextStripper().apply { startPage = pageIndex + 1; endPage = pageIndex + 1 }
                    stripper.getText(document).replace("\r\n", "\n").split('\n').map { it.trim() }.filter { it.isNotBlank() }
                        .forEachIndexed { lineIndex, line ->
                            val level = inferHeadingLevel(line)
                            blocks += SourceBlock("page-${pageIndex + 1}-p-${lineIndex + 1}", if (level > 0) "heading" else "paragraph", line, level, pageIndex + 1)
                        }
                }
            }
        }
        return StructuredSource(title, "application/pdf", blocks)
    }

    private fun parseDocx(context: Context, uri: Uri, title: String): StructuredSource {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
        return parseDocxBytes(bytes, title, "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    }

    private fun parseDocxBytes(bytes: ByteArray, title: String, mimeType: String): StructuredSource {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(bytes.inputStream()).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                entries[entry!!.name] = zip.readBytes()
                entry = zip.nextEntry
            }
        }
        val xml = entries["word/document.xml"]?.toString(Charsets.UTF_8).orEmpty()
        val blocks = Regex("<w:p\\b[^>]*>(.*?)</w:p>", RegexOption.DOT_MATCHES_ALL).findAll(xml).mapIndexed { index, match ->
            val paragraph = match.groupValues[1]
            val text = Regex("<w:t\\b[^>]*>(.*?)</w:t>", RegexOption.DOT_MATCHES_ALL).findAll(paragraph)
                .joinToString("") { decodeXml(it.groupValues[1]) }
            val style = Regex("<w:pStyle[^>]*w:val=\"([^\"]+)\"", RegexOption.DOT_MATCHES_ALL).find(paragraph)?.groupValues?.getOrNull(1).orEmpty()
            val styleLevel = Regex("(\\d+)").find(style)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 6) ?: 0
            val inferredLevel = inferHeadingLevel(text)
            val isEmphasized = paragraph.contains("<w:b") && text.length <= 80
            val level = when {
                styleLevel > 0 -> styleLevel
                inferredLevel > 0 -> inferredLevel
                isEmphasized -> 3
                else -> 0
            }
            val drawing = paragraph.contains("<w:drawing")
            SourceBlock("docx-p-${index + 1}", if (level > 0) "heading" else "paragraph", text.ifBlank { if (drawing) "[原始图片]" else "" }, level)
        }.filter { it.text.isNotBlank() }.toMutableList()
        val assets = entries.keys.filter { it.startsWith("word/media/") }
        assets.forEachIndexed { index, path -> blocks += SourceBlock("docx-image-${index + 1}", "image", "原始图片 ${index + 1}", 0, null, path) }
        return StructuredSource(title, mimeType, blocks, assets)
    }

    private fun decodeXml(value: String): String = value.replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'")

    private fun inferHeadingLevel(value: String): Int {
        val text = value.trim()
        if (Regex("^第[一二三四五六七八九十百0-9]+章").containsMatchIn(text)) return 1
        val numbered = Regex("^(\\d+(?:\\.\\d+){0,3})[.、]?\\s+").find(text)?.groupValues?.getOrNull(1)
            ?: return 0
        return numbered.count { it == '.' }.plus(1).coerceIn(1, 4)
    }
}
