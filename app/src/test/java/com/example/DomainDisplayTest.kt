package com.example

import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.components.resolveDomainDisplayName
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainDisplayTest {

    @Test
    fun `default English domain IDs map cleanly to Chinese display names`() {
        val domains = LifeDomainDefaults.domains
        assertEquals("个人成长", resolveDomainDisplayName("personal-growth", domains))
        assertEquals("人际关系", resolveDomainDisplayName("relations", domains))
        assertEquals("编程开发", resolveDomainDisplayName("programming", domains))
        assertEquals("事业创造", resolveDomainDisplayName("career", domains))
        assertEquals("未分类", resolveDomainDisplayName("", domains))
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
