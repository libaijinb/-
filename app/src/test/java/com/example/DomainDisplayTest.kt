package com.example

import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.components.resolveDomainDisplayName
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainDisplayTest {

    @Test
    fun `all built-in English domain IDs map cleanly to Chinese display names`() {
        val domains = LifeDomainDefaults.domains
        assertEquals("编程开发", resolveDomainDisplayName("programming", domains))
        assertEquals("事业创造", resolveDomainDisplayName("career", domains))
        assertEquals("财富理财", resolveDomainDisplayName("wealth", domains))
        assertEquals("情绪内在", resolveDomainDisplayName("emotional", domains))
        assertEquals("身心健康", resolveDomainDisplayName("health", domains))
        assertEquals("运动健身", resolveDomainDisplayName("fitness", domains))
        assertEquals("人际关系", resolveDomainDisplayName("relations", domains))
        assertEquals("个人成长", resolveDomainDisplayName("personal-growth", domains))
        assertEquals("未分类", resolveDomainDisplayName("uncategorized", domains))
        assertEquals("未分类", resolveDomainDisplayName("", domains))
    }

    @Test
    fun `legacy aliases and spacing resolve to proper Chinese domain names`() {
        val domains = LifeDomainDefaults.domains
        assertEquals("个人成长", resolveDomainDisplayName("Personal Growth", domains))
        assertEquals("身心健康", resolveDomainDisplayName("Health", domains))
        assertEquals("人际关系", resolveDomainDisplayName("Relations", domains))
        assertEquals("运动健身", resolveDomainDisplayName("Fitness", domains))
    }

    @Test
    fun `custom or renamed domains preserve user defined labels`() {
        val domains = LifeDomainDefaults.domains + LifeDomainEntity(
            id = "custom-reading",
            name = "深度阅读",
            aliases = "阅读",
            sortOrder = 8
        )
        assertEquals("深度阅读", resolveDomainDisplayName("custom-reading", domains))
    }
}
