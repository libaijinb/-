package com.example.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import java.util.Locale

val LocalActiveDomains = staticCompositionLocalOf<List<LifeDomainEntity>> {
    LifeDomainDefaults.domains
}

private val DEFAULT_ZH_DOMAIN_NAMES = mapOf(
    "programming" to "编程开发",
    "career" to "事业创造",
    "wealth" to "财富理财",
    "emotional" to "情绪内在",
    "health" to "身心健康",
    "fitness" to "运动健身",
    "relations" to "人际关系",
    "relation" to "人际关系",
    "personal-growth" to "个人成长",
    "uncategorized" to "未分类"
)

/**
 * 将数据库中的领域 ID（例如 `personal-growth`、`relations`）映射为友好展示名称；
 * 若用户自定义了新的非默认领域名称，则优先尊重用户自定义的命名。
 */
fun resolveDomainDisplayName(
    rawIdOrName: String,
    activeDomains: List<LifeDomainEntity> = emptyList()
): String {
    val trimmed = rawIdOrName.trim()
    if (trimmed.isBlank()) return "未分类"
    val normalizedKey = trimmed.lowercase(Locale.ROOT)
    val matchedDomain = activeDomains.firstOrNull {
        it.id.equals(trimmed, ignoreCase = true) || it.name.equals(trimmed, ignoreCase = true)
    }
    if (matchedDomain != null) {
        val defaultDomain = LifeDomainDefaults.domains.firstOrNull { it.id == matchedDomain.id }
        val isCustomRename = defaultDomain == null || !matchedDomain.name.equals(defaultDomain.name, ignoreCase = true)
        if (isCustomRename) {
            return matchedDomain.name
        }
        return DEFAULT_ZH_DOMAIN_NAMES[matchedDomain.id.lowercase(Locale.ROOT)] ?: matchedDomain.name
    }
    return DEFAULT_ZH_DOMAIN_NAMES[normalizedKey] ?: trimmed
}

private val HEX_HASH_TITLE_REGEX = Regex("^[a-fA-F0-9]{24,}$")

/**
 * 清洗笔记/文档展示标题：若原标题为空或为随机十六进制哈希（如历史测试导入文件），
 * 自动提取正文首行标题或文本摘要，兜底返回「未命名笔记」，避免底层哈希直接暴露在界面上。
 */
fun sanitizeDocumentTitle(rawTitle: String, content: String = ""): String {
    val trimmed = rawTitle.trim()
    val withoutMdExt = if (trimmed.endsWith(".md", ignoreCase = true) && trimmed.length > 3) {
        trimmed.dropLast(3).trim()
    } else {
        trimmed
    }
    if (withoutMdExt.isNotBlank() && !HEX_HASH_TITLE_REGEX.matches(withoutMdExt)) {
        return withoutMdExt
    }
    val trimmedContent = content.trimStart()
    val bodyWithoutFrontmatter = if (trimmedContent.startsWith("---")) {
        val endIdx = trimmedContent.indexOf("\n---", startIndex = 3)
        if (endIdx > 0) trimmedContent.substring(endIdx + 4) else trimmedContent
    } else {
        trimmedContent
    }
    val derived = bodyWithoutFrontmatter
        .lineSequence()
        .map { it.trim().removePrefix("#").trim() }
        .firstOrNull { line ->
            line.isNotBlank() &&
                !line.startsWith("---") &&
                !HEX_HASH_TITLE_REGEX.matches(line)
        }
    return when {
        !derived.isNullOrBlank() -> if (derived.length > 32) derived.take(31) + "…" else derived
        else -> "未命名笔记"
    }
}

/**
 * 统一映射认知层级枚举到简体中文展示标签。
 */
fun displayCognitiveLevel(level: String): String = when (level.trim().uppercase(Locale.ROOT)) {
    "FACT" -> "事实"
    "INSIGHT" -> "认知"
    "PRINCIPLE" -> "原则"
    "MODEL" -> "模型"
    "ACTION" -> "行动"
    "HABIT" -> "习惯"
    else -> level.ifBlank { "认知" }
}

private val PATH_DATE_REGEX = Regex("(\\d{4})[/\\\\-](\\d{2})[/\\\\-](\\d{2})")

/**
 * 将底层文件系统路径转换为面向用户的日期与笔记类型副标题，隐藏技术路径细节。
 */
fun formatDocumentSubtitle(mdPath: String?, createdAt: Long, isFlashNote: Boolean): String {
    val dateFromPath = mdPath?.let { path ->
        PATH_DATE_REGEX.find(path)?.let { m ->
            "${m.groupValues[1]}-${m.groupValues[2]}-${m.groupValues[3]}"
        }
    }
    val dateLabel = dateFromPath ?: if (createdAt > 0L) {
        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date(createdAt))
    } else {
        "最近记录"
    }
    val typeLabel = if (isFlashNote) "闪念" else "笔记"
    return "$dateLabel · $typeLabel · 本地知识库"
}
