package com.example

import com.example.data.CoverageResult
import com.example.data.SourceBlock
import com.example.data.StructuredSource
import com.example.data.StudyMindMapGenerator
import com.example.data.StudyExperienceHtml
import com.example.util.DocumentParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class StudyMindMapTest {
    @Test
    fun markdownPreservesEveryAnchorAndContent() {
        val source = StructuredSource(
            "Demo",
            "text/plain",
            listOf(
                SourceBlock("p-1", "heading", "Chapter 1", 1),
                SourceBlock("p-2", "paragraph", "Definition: a complete definition.", 2),
                SourceBlock("p-3", "paragraph", "Example: x = 1 + 2.", 3)
            )
        )
        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)
        val coverage = StudyMindMapGenerator.validate(markdown, source)
        assertTrue(coverage.isComplete)
        assertTrue(markdown.contains("Definition: a complete definition."))
        assertTrue(markdown.contains("Example: x = 1 + 2."))
    }

    @Test
    fun docxParserKeepsParagraphOrderAndImages() {
        val bytes = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { zip ->
                zip.putNextEntry(ZipEntry("word/document.xml"))
                zip.write("<w:document><w:body><w:p><w:pPr><w:pStyle w:val=\"Heading1\"/></w:pPr><w:r><w:t>Chapter</w:t></w:r></w:p><w:p><w:r><w:t>Definition and formula x=1.</w:t></w:r></w:p></w:body></w:document>".toByteArray())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("word/media/image1.png")); zip.write(byteArrayOf(1, 2)); zip.closeEntry()
            }
        }.toByteArray()
        val source = DocumentParser.parseBytes(bytes, "demo.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        assertEquals("Chapter", source.blocks.first().text)
        assertTrue(source.blocks.any { it.text.contains("formula") })
        assertEquals(1, source.assets.size)
    }

    @Test
    fun missingAnchorIsNotReady() {
        val source = StructuredSource("Demo", "text/plain", listOf(SourceBlock("a", "paragraph", "A"), SourceBlock("b", "paragraph", "B")))
        val result = StudyMindMapGenerator.validate("# Demo\n##### [a] A", source)
        assertEquals(50, result.coveragePercent)
        assertTrue(!result.isComplete)
    }

    @Test
    fun unstructuredBlocksShareOneSectionAndDoNotDuplicateBody() {
        val source = StructuredSource(
            "Demo",
            "text/plain",
            listOf(
                SourceBlock("p-1", "paragraph", "First source paragraph."),
                SourceBlock("p-2", "paragraph", "Second source paragraph.")
            )
        )
        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)
        assertEquals(1, Regex("(?m)^## ").findAll(markdown).count())
        assertEquals(1, "First source paragraph.".toRegex().findAll(markdown).count())
        assertEquals(1, "Second source paragraph.".toRegex().findAll(markdown).count())
    }

    @Test
    fun numberedSubsectionsReceiveAChapterParent() {
        val source = StructuredSource(
            "Demo",
            "text/plain",
            listOf(
                SourceBlock("p-1", "heading", "1.1 Overview", 2),
                SourceBlock("p-2", "paragraph", "Complete definition."),
                SourceBlock("p-3", "heading", "1.2 Details", 2),
                SourceBlock("p-4", "heading", "2.1 Next topic", 2)
            )
        )

        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)

        assertTrue(markdown.indexOf("## 第1章") < markdown.indexOf("### 1.1 Overview"))
        assertTrue(markdown.indexOf("## 第2章") < markdown.indexOf("### 2.1 Next topic"))
    }

    @Test
    fun studyExperienceUsesBundledMarkmapAndReferenceReviewLayout() {
        val html = StudyExperienceHtml.render("# Demo\n\n## Chapter\n\n- Complete content", "Demo")

        assertTrue(html.contains("src=\"d3.min.js\""))
        assertTrue(html.contains("src=\"markmap-view.js\""))
        assertTrue(html.contains("window.markmap.Markmap.create"))
        assertTrue(html.contains("initialExpandLevel:2"))
        assertTrue(html.contains("id=\"zoomIn\""))
        assertTrue(html.contains("id=\"zoomOut\""))
        assertTrue(html.contains("Markdown 思维导图源"))
        assertTrue(html.contains("id=\"tocOverlay\""))
        assertTrue(html.contains("docx export · ai study review"))
    }
}
