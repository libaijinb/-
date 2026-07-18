package com.example.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.InputStream
import java.util.zip.ZipInputStream

object DocumentParser {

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
}
