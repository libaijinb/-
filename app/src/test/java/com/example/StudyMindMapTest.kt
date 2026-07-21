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
    fun markdownIntroUnderSyntheticSectionIsNotPromotedToHeading() {
        val source = StructuredSource(
            "Demo",
            "text/markdown",
            listOf(
                SourceBlock("title", "heading", "完整学习手册", 1),
                SourceBlock("intro", "paragraph", "讲师与学习建议"),
                SourceBlock("chapter", "heading", "第一篇：基础认知", 1),
                SourceBlock("section", "heading", "1.1 入门", 2)
            )
        )
        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)
        val result = StudyMindMapGenerator.validate(markdown, source)

        assertTrue(result.structureErrors.joinToString("\n"), result.isComplete)
    }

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
    fun markdownParserKeepsOrderedListsAsContent() {
        val markdown = """
            # Demo
            ## 3.2 言谈模仿法
            ### 三阶练习法
            1. 第一段
            2. 第二段
            3. 第三段
        """.trimIndent()

        val source = DocumentParser.parseBytes(markdown.toByteArray(), "Demo", "text/markdown")

        assertEquals(listOf("heading", "heading", "heading", "paragraph", "paragraph", "paragraph"), source.blocks.map { it.kind })
        assertEquals(listOf(1, 2, 3, 0, 0, 0), source.blocks.map { it.level })
    }

    @Test
    fun markdownFallbackUsesDocumentHeadingAsRootWithoutDuplicateChapters() {
        val source = StructuredSource(
            "demo.md",
            "text/markdown",
            listOf(
                SourceBlock("title", "heading", "完整学习手册", 1),
                SourceBlock("part-1", "heading", "第一篇：基础", 1),
                SourceBlock("section-11", "heading", "1.1 入门", 2),
                SourceBlock("part-2", "heading", "第二篇：进阶", 1),
                SourceBlock("section-21", "heading", "2.1 实践", 2)
            )
        )

        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)

        assertEquals(1, Regex("(?m)^# 完整学习手册$").findAll(markdown).count())
        assertTrue(!markdown.contains("## 第1章"))
        assertTrue(!markdown.contains("## 第2章"))
        assertTrue(StudyMindMapGenerator.validate(markdown, source).isComplete)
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
    fun structureValidationRejectsHeadingNestedInsidePreviousList() {
        val source = StructuredSource(
            "Demo",
            "text/markdown",
            listOf(
                SourceBlock("chapter", "heading", "第三篇", 1),
                SourceBlock("section-31", "heading", "3.1 镜像法", 2),
                SourceBlock("practice", "paragraph", "3. 进阶方向"),
                SourceBlock("section-32", "heading", "3.2 言谈模仿法", 2),
                SourceBlock("method", "heading", "三阶练习法", 3),
                SourceBlock("stage-1", "paragraph", "第一段")
            )
        )
        val malformed = """
            # Demo
            ## 第三篇 <!-- [chapter] -->
            ### 3.1 镜像法 <!-- [section-31] -->
            ## 3. 进阶方向
            <!-- [practice] -->
            ### 3.2 言谈模仿法 <!-- [section-32] -->
            #### 三阶练习法 <!-- [method] -->
            - 第一段 <!-- [stage-1] -->
        """.trimIndent()

        val result = StudyMindMapGenerator.validate(malformed, source)

        assertEquals(100, result.coveragePercent)
        assertTrue(result.structureErrors.any { it.contains("promoted to a heading") })
        assertTrue(result.structureErrors.isNotEmpty())
        assertTrue(!result.isComplete)
    }

    @Test
    fun deterministicFallbackPreservesHeadingParents() {
        val source = StructuredSource(
            "Demo",
            "text/markdown",
            listOf(
                SourceBlock("chapter", "heading", "第三篇", 1),
                SourceBlock("section-31", "heading", "3.1 镜像法", 2),
                SourceBlock("practice", "paragraph", "3. 进阶方向"),
                SourceBlock("section-32", "heading", "3.2 言谈模仿法", 2),
                SourceBlock("method", "heading", "三阶练习法", 3),
                SourceBlock("stage-1", "paragraph", "第一段")
            )
        )

        val markdown = StudyMindMapGenerator.generateMarkdown(source, "digest", 1)
        val result = StudyMindMapGenerator.validate(markdown, source)

        assertTrue(result.isComplete)
        assertTrue(markdown.indexOf("### 3.2 言谈模仿法") < markdown.indexOf("#### 三阶练习法"))
        assertTrue(markdown.indexOf("#### 三阶练习法") < markdown.indexOf("- 第一段"))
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
        assertTrue(html.contains("dblclick.zoom"))
        assertTrue(html.contains("cancelPendingFits"))
        assertTrue(html.contains("touchstart"))
        assertTrue(!html.contains("getUsedAssets"))
        assertTrue(!html.contains("loadJS"))
    }
}
