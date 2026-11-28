package com.example.ui.mindmap

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeDomainEntity
import com.example.data.MarkdownMindMapParser
import com.example.data.MarkdownMindNode
import com.example.data.MarkdownMindNodeType
import com.example.data.MarkdownNodeEditRef
import com.example.data.VaultMarkdownFile
import com.example.data.domainSelection
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.components.sanitizeDocumentTitle
import com.example.ui.theme.AccentColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.WarmHighlight

enum class MindMapLayoutMode(val label: String) {
    HORIZONTAL_TREE("树状"),
    RADIAL("放射")
}

enum class MindNodeKind {
    ROOT,
    CATEGORY,
    TASK,
    HABIT,
    INSIGHT,
    FOLDER,
    FILE,
    HEADING,
    DETAIL
}

@Immutable
data class MindNode(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val kind: MindNodeKind,
    val accentColor: Color,
    val isCompleted: Boolean = false,
    val isCheckable: Boolean = false,
    val isEditable: Boolean = false,
    val taskId: Int? = null,
    val habitId: Int? = null,
    val documentId: Int? = null,
    val editRef: MarkdownNodeEditRef? = null,
    val children: List<MindNode> = emptyList()
)

fun buildTodayMindTree(
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    checkedHabitIds: Set<Int>,
    insights: List<InsightEntity>,
    documentsById: Map<Int, DocumentEntity>,
    activeDomains: List<LifeDomainEntity>
): MindNode {
    val taskNodes = tasks.map { task ->
        val domainLabel = resolveDomainDisplayName(
            task.primaryDomainId.ifBlank { task.domains.substringBefore(',') },
            activeDomains
        )
        val sourceTitle = documentsById[task.linkedDocId]?.let { sanitizeDocumentTitle(it.title, it.content) }
        val meta = listOfNotNull(
            domainLabel,
            "${task.estimatedMinutes} 分钟",
            sourceTitle
        ).joinToString(" · ")
        MindNode(
            id = "today-task-${task.id}",
            title = task.title,
            subtitle = meta,
            kind = MindNodeKind.TASK,
            accentColor = WarmHighlight,
            isCompleted = task.isCompleted,
            isCheckable = true,
            taskId = task.id,
            documentId = task.linkedDocId.takeIf { it > 0 }
        )
    }

    val habitNodes = habits.map { habit ->
        val domainLabel = resolveDomainDisplayName(
            habit.primaryDomainId.ifBlank { habit.domains.substringBefore(',') },
            activeDomains
        )
        MindNode(
            id = "today-habit-${habit.id}",
            title = habit.title,
            subtitle = "$domainLabel · 每日习惯",
            kind = MindNodeKind.HABIT,
            accentColor = SignalBlue,
            isCompleted = habit.id in checkedHabitIds,
            isCheckable = true,
            habitId = habit.id,
            documentId = habit.sourceDocumentId
        )
    }

    val insightNodes = insights.map { insight ->
        val domainLabel = resolveDomainDisplayName(
            insight.primaryDomainId.ifBlank { insight.domains.substringBefore(',') },
            activeDomains
        )
        val sourceTitle = documentsById[insight.documentId]?.let { sanitizeDocumentTitle(it.title, it.content) }
        val meta = listOfNotNull(
            displayCognitiveLevel(insight.cognitiveLevel).takeIf { insight.cognitiveLevel.isNotBlank() },
            domainLabel,
            sourceTitle
        ).joinToString(" · ")
        MindNode(
            id = "today-insight-${insight.id}",
            title = insight.content,
            subtitle = meta,
            kind = MindNodeKind.INSIGHT,
            accentColor = AccentColor,
            documentId = insight.documentId.takeIf { it > 0 }
        )
    }

    val total = taskNodes.size + habitNodes.size + insightNodes.size
    val done = taskNodes.count { it.isCompleted } + habitNodes.count { it.isCompleted }
    val rootSubtitle = if (total == 0) "暂无推进项" else "$done/$total 已推进"

    return MindNode(
        id = "today-root",
        title = "今天",
        subtitle = rootSubtitle,
        kind = MindNodeKind.ROOT,
        accentColor = AccentColor,
        children = listOf(
            MindNode(
                id = "cat-action",
                title = "行动",
                subtitle = if (taskNodes.isEmpty()) "暂无" else "${taskNodes.size} 项",
                kind = MindNodeKind.CATEGORY,
                accentColor = WarmHighlight,
                children = taskNodes
            ),
            MindNode(
                id = "cat-habit",
                title = "习惯",
                subtitle = if (habitNodes.isEmpty()) "暂无" else "${habitNodes.size} 项",
                kind = MindNodeKind.CATEGORY,
                accentColor = SignalBlue,
                children = habitNodes
            ),
            MindNode(
                id = "cat-insight",
                title = "认知",
                subtitle = if (insightNodes.isEmpty()) "暂无" else "${insightNodes.size} 项",
                kind = MindNodeKind.CATEGORY,
                accentColor = AccentColor,
                children = insightNodes
            )
        )
    )
}

fun buildVaultMindTree(
    files: List<VaultMarkdownFile>,
    domains: List<LifeDomainEntity>
): MindNode {
    val parsedRoot = MarkdownMindMapParser.build(files, rootTitle = "LifeOS")
    val fileByPath = files.associateBy { it.relativePath.replace('\\', '/').trim('/') }

    fun flatten(node: MarkdownMindNode): List<MarkdownMindNode> =
        if (node.type == MarkdownMindNodeType.FILE) listOf(node)
        else node.children.flatMap(::flatten)

    val domainById = domains.associateBy { it.id }
    val buckets = linkedMapOf<
        String,
        MutableMap<String, MutableMap<String, MutableMap<String, MutableList<MarkdownMindNode>>>>
    >()

    flatten(parsedRoot).forEach { fileNode ->
        val path = fileNode.relativePath.orEmpty()
        val source = fileByPath[path] ?: return@forEach
        val metadata = source.metadata
        val selection = domainSelection(
            primaryDomainId = metadata["primary_domain"].orEmpty(),
            secondaryDomainIds = metadata["secondary_domains"].orEmpty(),
            legacyDomains = metadata["domains"].orEmpty(),
            available = domains
        )
        val segments = path.split('/').filter { it.isNotBlank() }
        val yearIndex = segments.indexOfFirst { it.matches(Regex("""20\d{2}""")) }
        val year = segments.getOrNull(yearIndex).takeIf { yearIndex >= 0 } ?: "未归档"
        val month = segments.getOrNull(yearIndex + 1)?.takeIf { it.matches(Regex("""0[1-9]|1[0-2]""")) } ?: "未归档"
        val type = when (metadata["type"].orEmpty().lowercase()) {
            "insight" -> "认知"
            "action" -> "行动"
            "habit" -> "习惯"
            "review" -> "复盘"
            "document", "note", "book", "capture" -> "知识库"
            else -> "Markdown"
        }

        val cleanFileTitle = sanitizeDocumentTitle(fileNode.title, source.content)
        val cleanFileNode = if (cleanFileTitle == fileNode.title) fileNode else fileNode.copy(title = cleanFileTitle)

        fun add(domainId: String, node: MarkdownMindNode) {
            buckets.getOrPut(year) { linkedMapOf() }
                .getOrPut(month) { linkedMapOf() }
                .getOrPut(domainId) { linkedMapOf() }
                .getOrPut(type) { mutableListOf() }
                .add(node)
        }
        add(selection.primaryId, cleanFileNode)
        selection.secondaryIds.forEach { secId ->
            val name = resolveDomainDisplayName(secId, domains)
            add(
                secId,
                cleanFileNode.copy(
                    id = "secondary:$path:$secId",
                    title = "${cleanFileNode.title} ↗ $name",
                    children = emptyList()
                )
            )
        }
    }

    fun convertMarkdownChild(node: MarkdownMindNode): MindNode {
        val color = when (node.type) {
            MarkdownMindNodeType.FILE -> SignalBlue
            MarkdownMindNodeType.HEADING -> AccentColor
            MarkdownMindNodeType.LIST_ITEM -> WarmHighlight
            MarkdownMindNodeType.FOLDER -> Fg2Color
            else -> MutedColor
        }
        val kind = when (node.type) {
            MarkdownMindNodeType.FOLDER -> MindNodeKind.FOLDER
            MarkdownMindNodeType.FILE -> MindNodeKind.FILE
            MarkdownMindNodeType.HEADING -> MindNodeKind.HEADING
            else -> MindNodeKind.DETAIL
        }
        return MindNode(
            id = node.id,
            title = node.title,
            subtitle = if (node.children.isNotEmpty()) "${node.children.size} 节点" else "",
            kind = kind,
            accentColor = color,
            isEditable = node.isEditable,
            editRef = node.editRef,
            children = node.children.map(::convertMarkdownChild)
        )
    }

    val yearNodes = buckets.toSortedMap().map { (year, months) ->
        MindNode(
            id = "year:$year",
            title = year,
            subtitle = "${months.size} 分组",
            kind = MindNodeKind.FOLDER,
            accentColor = Fg2Color,
            children = months.toSortedMap().map { (month, domainBuckets) ->
                MindNode(
                    id = "month:$year:$month",
                    title = if (month == "未归档") month else "${month}月",
                    subtitle = "${domainBuckets.size} 领域",
                    kind = MindNodeKind.FOLDER,
                    accentColor = Fg2Color,
                    children = domainBuckets.toSortedMap(compareBy { domainById[it]?.sortOrder ?: Int.MAX_VALUE })
                        .map { (domainId, typeBuckets) ->
                            val domainTitle = resolveDomainDisplayName(domainId, domains)
                            MindNode(
                                id = "domain:$year:$month:$domainId",
                                title = domainTitle,
                                subtitle = "${typeBuckets.values.sumOf { it.size }} 篇",
                                kind = MindNodeKind.CATEGORY,
                                accentColor = AccentColor,
                                children = typeBuckets.toSortedMap().map { (typeName, mdNodes) ->
                                    val typeColor = when (typeName) {
                                        "行动" -> WarmHighlight
                                        "习惯" -> SignalBlue
                                        "认知" -> AccentColor
                                        else -> Fg2Color
                                    }
                                    MindNode(
                                        id = "type:$year:$month:$domainId:$typeName",
                                        title = typeName,
                                        subtitle = "${mdNodes.size} 项",
                                        kind = MindNodeKind.CATEGORY,
                                        accentColor = typeColor,
                                        children = mdNodes.sortedBy { it.title.lowercase() }.map(::convertMarkdownChild)
                                    )
                                }
                            )
                        }
                )
            }
        )
    }

    return MindNode(
        id = "vault-root",
        title = "LifeOS",
        subtitle = "${files.size} 篇笔记",
        kind = MindNodeKind.ROOT,
        accentColor = AccentColor,
        children = yearNodes
    )
}
