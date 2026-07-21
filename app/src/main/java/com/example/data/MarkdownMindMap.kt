package com.example.data

enum class MarkdownMindNodeType {
    ROOT,
    FOLDER,
    FILE,
    HEADING,
    LIST_ITEM,
    PARAGRAPH,
    CODE
}

data class MarkdownNodeEditRef(
    val relativePath: String,
    val startLine: Int,
    val endLine: Int = startLine,
    val prefix: String = "",
    val suffix: String = "",
    val updatesDocumentTitle: Boolean = false
)

data class MarkdownMindNode(
    val id: String,
    val title: String,
    val type: MarkdownMindNodeType,
    val relativePath: String? = null,
    val editRef: MarkdownNodeEditRef? = null,
    val children: List<MarkdownMindNode> = emptyList()
) {
    val isEditable: Boolean get() = editRef != null
}

object MarkdownMindMapParser {
    private data class MutableNode(
        val id: String,
        var title: String,
        val type: MarkdownMindNodeType,
        val relativePath: String? = null,
        val editRef: MarkdownNodeEditRef? = null,
        val children: MutableList<MutableNode> = mutableListOf()
    )

    private data class ParsedLine(
        val level: Int,
        val node: MutableNode
    )

    fun build(files: List<VaultMarkdownFile>, rootTitle: String = "我的 LifeOS"): MarkdownMindNode {
        val root = MutableNode("root", rootTitle, MarkdownMindNodeType.ROOT)
        val folders = mutableMapOf<String, MutableNode>()

        files.sortedBy { it.relativePath.lowercase() }.forEach { file ->
            val normalizedPath = file.relativePath.replace('\\', '/').trim('/')
            val parts = normalizedPath.split('/').filter { it.isNotBlank() }
            if (parts.isEmpty()) return@forEach

            var parent = root
            var folderPath = ""
            parts.dropLast(1).forEach { segment ->
                folderPath = if (folderPath.isEmpty()) segment else "$folderPath/$segment"
                parent = folders.getOrPut(folderPath) {
                    MutableNode(
                        id = "folder:$folderPath",
                        title = displayFolderName(segment),
                        type = MarkdownMindNodeType.FOLDER,
                        relativePath = folderPath
                    ).also(parent.children::add)
                }
            }

            val lines = file.content.lines()
            val h1Index = contentStartIndex(lines).let { start ->
                lines.indices.firstOrNull { it >= start && HEADING.matches(lines[it]) && lines[it].trimStart().startsWith("# ") }
            }
            val title = file.metadata["title"]
                ?.trim()
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: h1Index?.let { lines[it].trimStart().removePrefix("# ").trim() }
                ?: parts.last().removeSuffix(".md")
            val fileNode = MutableNode(
                id = "file:$normalizedPath",
                title = title,
                type = MarkdownMindNodeType.FILE,
                relativePath = normalizedPath,
                editRef = MarkdownNodeEditRef(
                    relativePath = normalizedPath,
                    startLine = h1Index ?: -1,
                    prefix = "# ",
                    updatesDocumentTitle = true
                )
            )
            parent.children += fileNode
            parseContent(file, fileNode, title)
        }

        return root.freeze()
    }

    fun replaceNodeText(markdown: String, editRef: MarkdownNodeEditRef, newText: String): String {
        val value = newText.trim()
        require(value.isNotBlank()) { "节点内容不能为空" }
        val lines = markdown.lines().toMutableList()

        if (editRef.startLine < 0) {
            val insertAt = contentStartIndex(lines)
            lines.add(insertAt, "# $value")
            lines.add(insertAt + 1, "")
        } else {
            require(editRef.startLine in lines.indices) { "Markdown 节点已变化，请刷新后重试" }
            val end = editRef.endLine.coerceAtMost(lines.lastIndex)
            repeat(end - editRef.startLine + 1) { lines.removeAt(editRef.startLine) }
            lines.add(editRef.startLine, editRef.prefix + value + editRef.suffix)
        }

        if (editRef.updatesDocumentTitle) {
            replaceFrontmatterTitle(lines, value)
        }
        return lines.joinToString("\n").trimEnd() + "\n"
    }

    fun body(markdown: String): String {
        val lines = markdown.lines()
        val start = contentStartIndex(lines)
        return lines.drop(start)
            .dropWhile { it.isBlank() || it.trimStart().startsWith("# ") }
            .joinToString("\n")
            .trim()
    }

    private fun parseContent(file: VaultMarkdownFile, fileNode: MutableNode, fileTitle: String) {
        val lines = file.content.lines()
        val stack = mutableListOf(ParsedLine(0, fileNode))
        var index = contentStartIndex(lines)

        while (index < lines.size) {
            val line = lines[index]
            val trimmed = line.trim()
            if (trimmed.isBlank() || trimmed == "---") {
                index++
                continue
            }

            if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
                val fence = trimmed.take(3)
                val start = index
                val code = mutableListOf<String>()
                index++
                while (index < lines.size && !lines[index].trim().startsWith(fence)) {
                    code += lines[index]
                    index++
                }
                val end = index.coerceAtMost(lines.lastIndex)
                if (index < lines.size) index++
                val title = code.joinToString("\n").trim().ifBlank { "代码块" }
                addLeaf(
                    stack = stack,
                    level = stack.last().level + 1,
                    node = MutableNode(
                        id = nodeId(file.relativePath, start, "code"),
                        title = title,
                        type = MarkdownMindNodeType.CODE,
                        relativePath = file.relativePath,
                        editRef = MarkdownNodeEditRef(
                            relativePath = file.relativePath,
                            startLine = start,
                            endLine = end,
                            prefix = "$fence\n",
                            suffix = "\n$fence"
                        )
                    ),
                    keepOnStack = false
                )
                continue
            }

            HEADING.matchEntire(line)?.let { match ->
                val hashes = match.groupValues[1]
                val value = cleanInlineMarkdown(match.groupValues[2])
                if (hashes.length == 1 && value == fileTitle) {
                    index++
                    return@let
                }
                addLeaf(
                    stack = stack,
                    level = hashes.length,
                    node = MutableNode(
                        id = nodeId(file.relativePath, index, "heading"),
                        title = value,
                        type = MarkdownMindNodeType.HEADING,
                        relativePath = file.relativePath,
                        editRef = MarkdownNodeEditRef(file.relativePath, index, prefix = "$hashes ")
                    ),
                    keepOnStack = true
                )
                index++
                return@let
            } ?: run {
                LIST_ITEM.matchEntire(line)?.let { match ->
                    val indent = match.groupValues[1]
                    val marker = match.groupValues[2]
                    var value = match.groupValues[3]
                    var prefix = "$indent$marker "
                    TASK_PREFIX.find(value)?.let { task ->
                        prefix += task.value
                        value = value.removePrefix(task.value)
                    }
                    val level = 7 + indent.replace("\t", "  ").length / 2
                    addLeaf(
                        stack = stack,
                        level = level,
                        node = MutableNode(
                            id = nodeId(file.relativePath, index, "list"),
                            title = cleanInlineMarkdown(value),
                            type = MarkdownMindNodeType.LIST_ITEM,
                            relativePath = file.relativePath,
                            editRef = MarkdownNodeEditRef(file.relativePath, index, prefix = prefix)
                        ),
                        keepOnStack = true
                    )
                    index++
                    return@run
                }

                val paragraphStart = index
                val paragraphLines = mutableListOf<String>()
                while (index < lines.size) {
                    val candidate = lines[index]
                    val candidateTrimmed = candidate.trim()
                    if (
                        candidateTrimmed.isBlank() ||
                        candidateTrimmed.startsWith("```") ||
                        candidateTrimmed.startsWith("~~~") ||
                        HEADING.matches(candidate) ||
                        LIST_ITEM.matches(candidate)
                    ) {
                        break
                    }
                    paragraphLines += candidateTrimmed.removePrefix("> ").trim()
                    index++
                }
                if (paragraphLines.isNotEmpty()) {
                    val original = lines[paragraphStart]
                    val prefix = when {
                        original.trimStart().startsWith("> ") -> original.substringBefore("> ") + "> "
                        else -> original.takeWhile { it.isWhitespace() }
                    }
                    addLeaf(
                        stack = stack,
                        level = stack.last().level + 1,
                        node = MutableNode(
                            id = nodeId(file.relativePath, paragraphStart, "paragraph"),
                            title = cleanInlineMarkdown(paragraphLines.joinToString(" ")),
                            type = MarkdownMindNodeType.PARAGRAPH,
                            relativePath = file.relativePath,
                            editRef = MarkdownNodeEditRef(
                                relativePath = file.relativePath,
                                startLine = paragraphStart,
                                endLine = index - 1,
                                prefix = prefix
                            )
                        ),
                        keepOnStack = false
                    )
                } else {
                    index++
                }
            }
        }
    }

    private fun addLeaf(
        stack: MutableList<ParsedLine>,
        level: Int,
        node: MutableNode,
        keepOnStack: Boolean
    ) {
        while (stack.size > 1 && stack.last().level >= level) stack.removeAt(stack.lastIndex)
        stack.last().node.children += node
        if (keepOnStack) stack += ParsedLine(level, node)
    }

    private fun replaceFrontmatterTitle(lines: MutableList<String>, value: String) {
        if (lines.firstOrNull()?.trim() != "---") return
        val end = lines.indexOfFirstFrom(1) { it.trim() == "---" }
        if (end < 0) return
        val titleIndex = (1 until end).firstOrNull { lines[it].substringBefore(':').trim() == "title" }
        val encoded = value.replace("\\", "\\\\").replace("\"", "\\\"")
        if (titleIndex == null) lines.add(1, "title: \"$encoded\"")
        else lines[titleIndex] = "title: \"$encoded\""
    }

    private fun contentStartIndex(lines: List<String>): Int {
        if (lines.firstOrNull()?.trim() != "---") return 0
        val end = lines.indexOfFirstFrom(1) { it.trim() == "---" }
        return if (end < 0) 0 else end + 1
    }

    private fun displayFolderName(segment: String): String = when (segment) {
        "00-Inbox" -> "收件箱"
        "01-Daily" -> "每日记录"
        "02-Actions" -> "行动"
        "03-Habits" -> "习惯"
        "04-Knowledge" -> "知识库"
        "05-Projects" -> "项目"
        "90-Archive" -> "归档"
        "Captures" -> "快速记录"
        "Attachments" -> "附件"
        "Check-ins" -> "打卡"
        "Books" -> "书籍"
        "Notes" -> "笔记"
        "Principles" -> "原则"
        else -> segment.replace(Regex("^\\d{2}-"), "").replace('-', ' ').trim().ifBlank { segment }
    }

    private fun cleanInlineMarkdown(value: String): String = value
        .replace(Regex("!\\[([^]]*)]\\([^)]*\\)"), "$1")
        .replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1")
        .replace(Regex("\\[\\[([^]|]+)(?:\\|([^]]+))?]]")) { match ->
            match.groupValues[2].ifBlank { match.groupValues[1].substringAfterLast('/') }
        }
        .replace(Regex("`([^`]+)`"), "$1")
        .replace("**", "")
        .replace("__", "")
        .replace("*", "")
        .trim()

    private fun nodeId(path: String, line: Int, kind: String): String = "$kind:$path:$line"

    private fun MutableNode.freeze(): MarkdownMindNode = MarkdownMindNode(
        id = id,
        title = title,
        type = type,
        relativePath = relativePath,
        editRef = editRef,
        children = children.map { it.freeze() }
    )

    private inline fun <T> List<T>.indexOfFirstFrom(start: Int, predicate: (T) -> Boolean): Int {
        for (index in start until size) if (predicate(this[index])) return index
        return -1
    }

    private val HEADING = Regex("^\\s*(#{1,6})\\s+(.+?)\\s*$")
    private val LIST_ITEM = Regex("^(\\s*)([-*+]|\\d+[.)])\\s+(.+)$")
    private val TASK_PREFIX = Regex("^\\[[ xX]]\\s+")
}
