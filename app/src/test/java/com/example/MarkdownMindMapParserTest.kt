package com.example

import com.example.data.MarkdownMindMapParser
import com.example.data.MarkdownMindNode
import com.example.data.MarkdownMindNodeType
import com.example.data.VaultMarkdownFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownMindMapParserTest {

    @Test
    fun `build keeps folders headings nested lists and paragraphs`() {
        val markdown = """
            ---
            id: "document-7"
            title: "训练计划"
            type: "document"
            domains: ["健康"]
            ---

            # 训练计划

            ## 本周目标

            完成三次力量训练，并记录每次恢复情况。

            - 深蹲
              - 逐周加重
              - 保持动作标准
            - 硬拉
        """.trimIndent()
        val root = MarkdownMindMapParser.build(
            listOf(
                VaultMarkdownFile(
                    relativePath = "04-Knowledge/Notes/训练计划.md",
                    content = markdown,
                    metadata = mapOf("title" to "训练计划", "type" to "document")
                )
            )
        )

        val folder = root.children.single()
        val nestedFolder = folder.children.single()
        val file = nestedFolder.children.single()
        val heading = file.findByTitle("本周目标")
        val squat = file.findByTitle("深蹲")

        assertEquals(MarkdownMindNodeType.FOLDER, folder.type)
        assertEquals("知识库", folder.title)
        assertEquals(MarkdownMindNodeType.FILE, file.type)
        assertNotNull(heading)
        assertNotNull(file.findByTitle("完成三次力量训练，并记录每次恢复情况。"))
        assertEquals(listOf("逐周加重", "保持动作标准"), squat?.children?.map { it.title })
        assertNotNull(file.findByTitle("硬拉"))
        assertFalse(file.findByTitle("硬拉")!!.children.isNotEmpty())
    }

    @Test
    fun `renaming file updates frontmatter and h1 without losing body`() {
        val markdown = """
            ---
            id: "document-7"
            title: "旧标题"
            type: "document"
            ---

            # 旧标题

            ## 保留章节

            - 保留内容
        """.trimIndent()
        val root = MarkdownMindMapParser.build(
            listOf(
                VaultMarkdownFile(
                    relativePath = "04-Knowledge/Notes/旧标题.md",
                    content = markdown,
                    metadata = mapOf("title" to "旧标题", "type" to "document")
                )
            )
        )
        val file = root.findByTitle("旧标题")!!
        val updated = MarkdownMindMapParser.replaceNodeText(
            markdown = markdown,
            editRef = file.editRef!!,
            newText = "新的训练标题"
        )

        assertTrue(updated.contains("title: \"新的训练标题\""))
        assertTrue(updated.contains("# 新的训练标题"))
        assertTrue(updated.contains("## 保留章节"))
        assertTrue(updated.contains("- 保留内容"))
    }

    @Test
    fun `editing nested task preserves checkbox and indentation`() {
        val markdown = """
            # 今日行动

            - [ ] 第一层
              - [x] 已完成的下级
        """.trimIndent()
        val root = MarkdownMindMapParser.build(
            listOf(VaultMarkdownFile("02-Actions/today.md", markdown, emptyMap()))
        )
        val child = root.findByTitle("已完成的下级")!!
        val updated = MarkdownMindMapParser.replaceNodeText(markdown, child.editRef!!, "新的下级行动")

        assertTrue(updated.contains("  - [x] 新的下级行动"))
    }

    private fun MarkdownMindNode.findByTitle(value: String): MarkdownMindNode? {
        if (title == value) return this
        return children.firstNotNullOfOrNull { it.findByTitle(value) }
    }
}
