package com.example.data

import java.util.Locale

data class DomainSelection(
    val primaryId: String,
    val secondaryIds: List<String>
) {
    val allIds: List<String>
        get() = listOf(primaryId) + secondaryIds.filterNot { it == primaryId }
}

object LifeDomainDefaults {
    const val UNCATEGORIZED_ID = "uncategorized"

    val domains = listOf(
        LifeDomainEntity("programming", "Programming", "Programming,编程,开发", 0),
        LifeDomainEntity("career", "Career", "Career,事业,事业与创造,工作", 1),
        LifeDomainEntity("wealth", "Wealth", "Wealth,财富,理财", 2),
        LifeDomainEntity("emotional", "Emotional", "Emotional,情绪,情绪与内在,内在", 3),
        LifeDomainEntity("health", "Health", "Health,健康", 4),
        LifeDomainEntity("fitness", "Fitness", "Fitness,健身,运动", 5),
        LifeDomainEntity("relations", "Relations", "Relations,Relation,关系,关系与家庭,恋爱,家庭", 6),
        LifeDomainEntity("personal-growth", "Personal Growth", "Personal Growth,成长,学习与成长,生活与环境,娱乐与体验", 7),
        LifeDomainEntity(UNCATEGORIZED_ID, "Uncategorized", "Uncategorized,未分类", 99)
    )

    fun normalizeId(value: String, available: List<LifeDomainEntity> = domains): String {
        val clean = value.trim().trim('"').lowercase(Locale.ROOT)
        if (clean.isBlank()) return UNCATEGORIZED_ID
        return available.firstOrNull { domain ->
            clean == domain.id.lowercase(Locale.ROOT) ||
                clean == domain.name.lowercase(Locale.ROOT) ||
                domain.aliases.split(',', '，').any { clean == it.trim().lowercase(Locale.ROOT) }
        }?.id ?: UNCATEGORIZED_ID
    }

    fun parseLegacy(
        domains: String,
        available: List<LifeDomainEntity> = this.domains
    ): DomainSelection {
        val ids = domains
            .trim()
            .trim('[', ']')
            .replace("\"", "")
            .split(',', '，')
            .map { normalizeId(it, available) }
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty { listOf(UNCATEGORIZED_ID) }
        return DomainSelection(ids.first(), ids.drop(1))
    }

    fun displayNames(
        primaryId: String,
        secondaryIds: String,
        available: List<LifeDomainEntity> = domains
    ): String {
        val byId = available.associateBy { it.id }
        return (listOf(primaryId) + secondaryIds.toDomainIdList())
            .distinct()
            .mapNotNull { byId[it]?.name }
            .ifEmpty { listOf("Uncategorized") }
            .joinToString(", ")
    }
}

fun String.toDomainIdList(): List<String> =
    trim()
        .trim('[', ']')
        .replace("\"", "")
        .split(',', '，')
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()

fun domainSelection(
    primaryDomainId: String,
    secondaryDomainIds: String,
    legacyDomains: String,
    available: List<LifeDomainEntity>
): DomainSelection {
    if (primaryDomainId.isBlank()) return LifeDomainDefaults.parseLegacy(legacyDomains, available)
    val primary = LifeDomainDefaults.normalizeId(primaryDomainId, available)
    val secondary = secondaryDomainIds.toDomainIdList()
        .map { LifeDomainDefaults.normalizeId(it, available) }
        .filterNot { it == primary }
        .distinct()
    return DomainSelection(primary, secondary)
}

object LifeDomainRegistryCodec {
    const val relativePath = "99-System/life-domains.md"

    fun encode(domains: List<LifeDomainEntity>): String = buildString {
        appendLine("---")
        appendLine("id: \"life-domain-registry\"")
        appendLine("type: \"life_domain_registry\"")
        appendLine("version: 1")
        appendLine("---")
        appendLine()
        appendLine("# Life Domains")
        appendLine()
        appendLine("| id | name | aliases | order | active |")
        appendLine("| --- | --- | --- | ---: | :---: |")
        domains.sortedBy { it.sortOrder }.forEach { domain ->
            appendLine(
                "| ${escape(domain.id)} | ${escape(domain.name)} | ${escape(domain.aliases)} | " +
                    "${domain.sortOrder} | ${domain.isActive} |"
            )
        }
    }

    fun decode(markdown: String): List<LifeDomainEntity> =
        markdown.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("|") && !it.startsWith("| ---") && !it.contains("| id | name |") }
            .mapNotNull { line ->
                val cells = line.removePrefix("|").removeSuffix("|").split('|').map { unescape(it.trim()) }
                if (cells.size < 5) return@mapNotNull null
                val id = cells[0].takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val name = cells[1].takeIf { it.isNotBlank() } ?: return@mapNotNull null
                LifeDomainEntity(
                    id = id,
                    name = name,
                    aliases = cells[2],
                    sortOrder = cells[3].toIntOrNull() ?: 0,
                    isActive = cells[4].toBooleanStrictOrNull() ?: true
                )
            }
            .toList()

    private fun escape(value: String): String = value.replace("|", "\\|").replace("\n", " ")
    private fun unescape(value: String): String = value.replace("\\|", "|")
}

object DailyWorkspaceCodec {
    fun path(date: String): String =
        "01-Daily/Workspace/${date.take(7).replace('-', '/')}/$date.md"

    fun encode(date: String, items: List<DailyWorkspaceItemEntity>): String = buildString {
        appendLine("---")
        appendLine("id: \"workspace-$date\"")
        appendLine("type: \"daily_workspace\"")
        appendLine("date: \"$date\"")
        appendLine("---")
        appendLine()
        appendLine("# $date 今日工作区")
        appendLine()
        appendLine("## 当前工作区")
        items.filter { it.isInWorkspace }.sortedBy { it.sortOrder }.forEach {
            appendLine("- [x] ${it.itemType}:${it.itemId}")
        }
        appendLine()
        appendLine("## 今日候选")
        items.filterNot { it.isInWorkspace }.sortedBy { it.sortOrder }.forEach {
            appendLine("- [ ] ${it.itemType}:${it.itemId}")
        }
    }

    fun decode(date: String, markdown: String): List<DailyWorkspaceItemEntity> {
        var inWorkspace = false
        var order = 0
        return markdown.lineSequence().mapNotNull { raw ->
            val line = raw.trim()
            when {
                line == "## 当前工作区" -> {
                    inWorkspace = true
                    null
                }
                line == "## 今日候选" -> {
                    inWorkspace = false
                    null
                }
                line.startsWith("- [x] ") || line.startsWith("- [ ] ") -> {
                    val ref = line.substringAfter("] ").trim()
                    val type = ref.substringBefore(':').trim().lowercase(Locale.ROOT)
                    val id = ref.substringAfter(':', "").toIntOrNull() ?: return@mapNotNull null
                    DailyWorkspaceItemEntity(
                        date = date,
                        itemType = type,
                        itemId = id,
                        isInWorkspace = inWorkspace,
                        sortOrder = order++
                    )
                }
                else -> null
            }
        }.toList()
    }
}
