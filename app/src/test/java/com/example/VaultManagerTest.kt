package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.LifeOSTaxonomy
import com.example.data.MarkdownCodec
import com.example.data.VaultManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VaultManagerTest {

    @Test
    fun `markdown keeps level domains and source metadata`() {
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "type" to "insight",
                "level" to "认知",
                "domains" to listOf("健康", "学习与成长"),
                "source" to "[[04-Knowledge/Books/思考.md]]"
            ),
            title = "训练后的恢复",
            body = "恢复是训练的一部分。"
        )

        val metadata = MarkdownCodec.metadata(markdown)
        assertEquals("insight", metadata["type"])
        assertEquals("认知", metadata["level"])
        assertTrue(metadata["domains"].orEmpty().contains("健康"))
        assertTrue(markdown.contains("# 训练后的恢复"))
    }

    @Test
    fun `internal vault writes and scans markdown`() = runTest {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val manager = VaultManager(application)
        val path = "00-Inbox/Captures/test/vault-check.md"
        val content = MarkdownCodec.encode(
            metadata = mapOf("type" to "capture", "level" to "原始记录"),
            title = "Vault check",
            body = "A local-first note."
        )

        assertTrue(manager.write(path, content).isSuccess)
        val files = manager.scanMarkdown().getOrThrow()
        assertTrue(files.any { it.relativePath == path && it.metadata["type"] == "capture" })
        assertTrue(LifeOSTaxonomy.directories.contains("03-Habits/Check-ins"))
    }

    @Test
    fun `internal vault deletes markdown by normalized path`() = runTest {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val manager = VaultManager(application)
        val path = "00-Inbox/Captures/delete-check/note.md"
        val content = MarkdownCodec.encode(
            metadata = mapOf("type" to "capture"),
            title = "Delete check",
            body = "Temporary note."
        )

        manager.write(path, content).getOrThrow()
        assertTrue(manager.scanMarkdown().getOrThrow().any { it.relativePath == path })

        manager.delete("/$path").getOrThrow()

        assertTrue(manager.scanMarkdown().getOrThrow().none { it.relativePath == path })
    }
}
