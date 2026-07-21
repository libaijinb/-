package com.example

import com.example.data.DailyWorkspaceCodec
import com.example.data.DailyWorkspaceItemEntity
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.data.LifeDomainRegistryCodec
import com.example.data.domainSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainModelsTest {

    @Test
    fun `legacy Chinese labels map to English domain ids`() {
        val selection = LifeDomainDefaults.parseLegacy("关系与家庭, 事业与创造")

        assertEquals("relations", selection.primaryId)
        assertEquals(listOf("career"), selection.secondaryIds)
    }

    @Test
    fun `primary and secondary domains stay distinct`() {
        val selection = domainSelection(
            primaryDomainId = "relations",
            secondaryDomainIds = "[\"career\", \"relations\", \"health\"]",
            legacyDomains = "",
            available = LifeDomainDefaults.domains
        )

        assertEquals("relations", selection.primaryId)
        assertEquals(listOf("career", "health"), selection.secondaryIds)
    }

    @Test
    fun `domain registry round trips editable fields`() {
        val domains = listOf(
            LifeDomainEntity("relations", "Relations", "relationship,family", 1),
            LifeDomainEntity("career", "Career", "work", 2, isActive = false)
        )

        val decoded = LifeDomainRegistryCodec.decode(LifeDomainRegistryCodec.encode(domains))

        assertEquals(domains.map { it.id }, decoded.map { it.id })
        assertEquals("relationship,family", decoded.first().aliases)
        assertFalse(decoded.last().isActive)
    }

    @Test
    fun `daily workspace keeps candidates separate from current workspace`() {
        val date = "2026-07-20"
        val items = listOf(
            DailyWorkspaceItemEntity(date, "action", 7, isInWorkspace = true, sortOrder = 0),
            DailyWorkspaceItemEntity(date, "insight", 9, isInWorkspace = false, sortOrder = 1)
        )

        val markdown = DailyWorkspaceCodec.encode(date, items)
        val decoded = DailyWorkspaceCodec.decode(date, markdown)

        assertTrue(decoded.first { it.itemType == "action" }.isInWorkspace)
        assertFalse(decoded.first { it.itemType == "insight" }.isInWorkspace)
        assertEquals(listOf(7, 9), decoded.sortedBy { it.sortOrder }.map { it.itemId })
    }
}
