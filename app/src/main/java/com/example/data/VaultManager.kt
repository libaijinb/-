package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VaultStatus(
    val isExternal: Boolean,
    val location: String,
    val isReady: Boolean,
    val lastError: String? = null
)

data class VaultMarkdownFile(
    val relativePath: String,
    val content: String,
    val metadata: Map<String, String>
)

object LifeOSTaxonomy {
    val domains = listOf(
        "健康",
        "情绪与内在",
        "关系与家庭",
        "恋爱",
        "事业与创造",
        "财富",
        "学习与成长",
        "生活与环境",
        "娱乐与体验"
    )

    val levels = listOf("原始记录", "事实", "认知", "原则", "模型", "目标", "项目", "行动", "习惯", "复盘")
    val relations = listOf("来源于", "支持", "实践", "关联", "反思于")

    val directories = listOf(
        "00-Inbox/Captures",
        "00-Inbox/Attachments",
        "01-Daily",
        "02-Actions",
        "03-Habits",
        "03-Habits/Check-ins",
        "04-Knowledge/Books",
        "04-Knowledge/Notes",
        "04-Knowledge/Principles",
        "05-Projects",
        "90-Archive",
        "99-System",
        "01-Daily/Workspace"
    )
}

object MarkdownCodec {
    fun encode(metadata: Map<String, Any?>, title: String, body: String): String {
        val yaml = metadata.entries.joinToString("\n") { (key, value) ->
            "$key: ${encodeValue(value)}"
        }
        return buildString {
            appendLine("---")
            appendLine(yaml)
            appendLine("---")
            appendLine()
            appendLine("# $title")
            appendLine()
            append(body.trim())
            appendLine()
        }
    }

    fun metadata(markdown: String): Map<String, String> {
        if (!markdown.startsWith("---")) return emptyMap()
        val end = markdown.indexOf("\n---", startIndex = 3)
        if (end < 0) return emptyMap()
        return markdown.substring(3, end)
            .lineSequence()
            .mapNotNull { line ->
                val separator = line.indexOf(':')
                if (separator <= 0) null
                else line.substring(0, separator).trim() to line.substring(separator + 1).trim().trim('"')
            }
            .toMap()
    }

    private fun encodeValue(value: Any?): String = when (value) {
        null -> "null"
        is Boolean, is Number -> value.toString()
        is Iterable<*> -> value.joinToString(prefix = "[", postfix = "]") { encodeValue(it) }
        else -> "\"${value.toString().replace("\\", "\\\\").replace("\"", "\\\"")}\""
    }
}

class VaultManager(private val context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val internalRoot = File(context.filesDir, "LifeOSVault")
    private val _status = MutableStateFlow(currentStatus())
    val status: StateFlow<VaultStatus> = _status.asStateFlow()

    init {
        ensureInternalStructure()
    }

    suspend fun connectExternalVault(uri: Uri): Result<VaultStatus> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            val root = requireNotNull(DocumentFile.fromTreeUri(context, uri)) { "无法访问所选文件夹" }
            require(root.canRead() && root.canWrite()) { "所选文件夹需要读写权限" }
            preferences.edit().putString(KEY_TREE_URI, uri.toString()).apply()
            ensureExternalStructure(root)
            currentStatus().also { _status.value = it }
        }.onFailure { error ->
            _status.value = currentStatus().copy(lastError = error.localizedMessage)
        }
    }

    fun disconnectExternalVault() {
        preferences.edit().remove(KEY_TREE_URI).apply()
        _status.value = currentStatus()
    }

    suspend fun switchToInternalVault(): Result<VaultStatus> = withContext(Dispatchers.IO) {
        runCatching {
            configuredTreeUri()?.let { treeUri ->
                val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) {
                    "External vault is unavailable"
                }
                copyExternalTree(root, internalRoot)
                require(preferences.edit().remove(KEY_TREE_URI).commit()) {
                    "Unable to switch to private storage"
                }
                runCatching {
                    context.contentResolver.releasePersistableUriPermission(
                        treeUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                }
            }
            ensureInternalStructure()
            currentStatus().also { _status.value = it }
        }.onFailure { error ->
            _status.value = currentStatus().copy(lastError = error.localizedMessage)
        }
    }

    suspend fun write(relativePath: String, markdown: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizePath(relativePath)
            val treeUri = configuredTreeUri()
            if (treeUri == null) {
                val target = File(internalRoot, normalized)
                target.parentFile?.mkdirs()
                target.writeText(markdown, Charsets.UTF_8)
            } else {
                val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                val parts = normalized.split('/').filter { it.isNotBlank() }
                require(parts.isNotEmpty()) { "Markdown 路径不能为空" }
                val parent = ensureExternalDirectory(root, parts.dropLast(1))
                val fileName = parts.last()
                val target = parent.findFile(fileName) ?: parent.createFile("text/markdown", fileName)
                requireNotNull(target) { "无法创建 $fileName" }
                context.contentResolver.openOutputStream(target.uri, "wt")?.bufferedWriter(Charsets.UTF_8).use { writer ->
                    requireNotNull(writer) { "无法写入 $fileName" }
                    writer.write(markdown)
                }
            }
            normalized
        }.onFailure { error ->
            _status.value = currentStatus().copy(lastError = error.localizedMessage)
        }
    }

    suspend fun writeText(relativePath: String, content: String, mimeType: String = "text/plain"): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val normalized = normalizePath(relativePath)
                val treeUri = configuredTreeUri()
                if (treeUri == null) {
                    val target = File(internalRoot, normalized)
                    target.parentFile?.mkdirs()
                    target.writeText(content, Charsets.UTF_8)
                } else {
                    val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                    val parts = normalized.split('/').filter { it.isNotBlank() }
                    val parent = ensureExternalDirectory(root, parts.dropLast(1))
                    val fileName = parts.last()
                    val target = parent.findFile(fileName) ?: parent.createFile(mimeType, fileName)
                    requireNotNull(target) { "无法创建 $fileName" }
                    context.contentResolver.openOutputStream(target.uri, "wt").use { output ->
                        requireNotNull(output) { "无法写入 $fileName" }
                        output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                    }
                }
                normalized
            }
        }

    suspend fun writeBytes(relativePath: String, bytes: ByteArray, mimeType: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val normalized = normalizePath(relativePath)
                val treeUri = configuredTreeUri()
                if (treeUri == null) {
                    val target = File(internalRoot, normalized)
                    target.parentFile?.mkdirs()
                    target.writeBytes(bytes)
                } else {
                    val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                    val parts = normalized.split('/').filter { it.isNotBlank() }
                    require(parts.isNotEmpty()) { "文件路径不能为空" }
                    val parent = ensureExternalDirectory(root, parts.dropLast(1))
                    val fileName = parts.last()
                    val target = parent.findFile(fileName) ?: parent.createFile(mimeType, fileName)
                    requireNotNull(target) { "无法创建 $fileName" }
                    context.contentResolver.openOutputStream(target.uri, "wt").use { output ->
                        requireNotNull(output) { "无法写入 $fileName" }
                        output.write(bytes)
                    }
                }
                normalized
            }.onFailure { error ->
                _status.value = currentStatus().copy(lastError = error.localizedMessage)
            }
        }

    suspend fun copyUriToVault(uri: Uri, relativePath: String, mimeType: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "无法读取原始资料" }
                    input.readBytes()
                }
                writeBytes(relativePath, bytes, mimeType).getOrThrow()
            }
        }

    suspend fun readBytes(relativePath: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizePath(relativePath)
            val treeUri = configuredTreeUri()
            if (treeUri == null) {
                val target = File(internalRoot, normalized)
                require(target.isFile) { "找不到文件：$normalized" }
                target.readBytes()
            } else {
                val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                val target = findExternalFile(root, normalized.split('/'))
                requireNotNull(target) { "找不到文件：$normalized" }
                context.contentResolver.openInputStream(target.uri).use { input ->
                    requireNotNull(input) { "无法读取文件：$normalized" }
                    input.readBytes()
                }
            }
        }
    }

    suspend fun readText(relativePath: String): Result<String> =
        readBytes(relativePath).map { it.toString(Charsets.UTF_8) }

    suspend fun scanMarkdown(): Result<List<VaultMarkdownFile>> = withContext(Dispatchers.IO) {
        runCatching {
            val treeUri = configuredTreeUri()
            if (treeUri == null) {
                scanInternal(internalRoot, internalRoot)
            } else {
                val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                scanExternal(root, "")
            }
        }
    }

    suspend fun delete(relativePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizePath(relativePath)
            val treeUri = configuredTreeUri()
            if (treeUri == null) {
                val target = File(internalRoot, normalized)
                if (target.exists()) require(target.delete()) { "无法删除 Markdown：$normalized" }
            } else {
                val root = requireNotNull(DocumentFile.fromTreeUri(context, treeUri)) { "外部知识库不可用" }
                val parts = normalized.split('/').filter { it.isNotBlank() }
                require(parts.isNotEmpty()) { "Markdown 路径不能为空" }
                var current: DocumentFile = root
                parts.forEachIndexed { index, part ->
                    val child = current.findFile(part)
                    if (index == parts.lastIndex) {
                        if (child != null) require(child.delete()) { "无法删除 Markdown：$normalized" }
                    } else {
                        if (child == null) return@runCatching
                        require(child.isDirectory) { "Markdown 路径包含非目录节点：$normalized" }
                        current = child
                    }
                }
            }
        }.onFailure { error ->
            _status.value = currentStatus().copy(lastError = error.localizedMessage)
        }
    }

    fun suggestedPath(folder: String, title: String, id: Int, timestamp: Long = System.currentTimeMillis()): String {
        val day = SimpleDateFormat("yyyy/MM", Locale.ROOT).format(Date(timestamp))
        return "$folder/$day/${id}-${sanitizeFileName(title)}.md"
    }

    private fun currentStatus(): VaultStatus {
        val uri = configuredTreeUri()
        return if (uri == null) {
            VaultStatus(false, internalRoot.absolutePath, internalRoot.exists())
        } else {
            val root = DocumentFile.fromTreeUri(context, uri)
            VaultStatus(true, root?.name ?: uri.toString(), root?.canRead() == true && root.canWrite())
        }
    }

    private fun configuredTreeUri(): Uri? = preferences.getString(KEY_TREE_URI, null)?.let(Uri::parse)

    private fun ensureInternalStructure() {
        internalRoot.mkdirs()
        LifeOSTaxonomy.directories.forEach { File(internalRoot, it).mkdirs() }
    }

    private fun ensureExternalStructure(root: DocumentFile) {
        LifeOSTaxonomy.directories.forEach { path ->
            ensureExternalDirectory(root, path.split('/'))
        }
    }

    private fun ensureExternalDirectory(root: DocumentFile, parts: List<String>): DocumentFile {
        return parts.filter { it.isNotBlank() }.fold(root) { current, part ->
            current.findFile(part)?.takeIf { it.isDirectory }
                ?: requireNotNull(current.createDirectory(part)) { "无法创建目录 $part" }
        }
    }

    private fun findExternalFile(root: DocumentFile, parts: List<String>): DocumentFile? {
        var current: DocumentFile = root
        parts.filter { it.isNotBlank() }.forEachIndexed { index, part ->
            val child = current.findFile(part) ?: return null
            if (index == parts.lastIndex) return child
            if (!child.isDirectory) return null
            current = child
        }
        return current
    }

    private fun copyExternalTree(source: DocumentFile, target: File) {
        if (source.isDirectory) {
            require(target.mkdirs() || target.isDirectory) { "Unable to create private vault directory" }
            source.listFiles().forEach { child ->
                val name = child.name.orEmpty()
                require(name.isNotBlank() && name != "." && name != ".." && '/' !in name && '\\' !in name) {
                    "Invalid vault file name"
                }
                copyExternalTree(child, File(target, name))
            }
        } else if (source.isFile) {
            target.parentFile?.mkdirs()
            context.contentResolver.openInputStream(source.uri).use { input ->
                requireNotNull(input) { "Unable to read ${source.name.orEmpty()}" }
                target.outputStream().use(input::copyTo)
            }
        }
    }

    private fun scanInternal(root: File, current: File): List<VaultMarkdownFile> =
        current.listFiles().orEmpty().flatMap { file ->
            when {
                file.isDirectory -> scanInternal(root, file)
                file.extension.equals("md", ignoreCase = true) -> {
                    val content = file.readText(Charsets.UTF_8)
                    listOf(VaultMarkdownFile(file.relativeTo(root).invariantSeparatorsPath, content, MarkdownCodec.metadata(content)))
                }
                else -> emptyList()
            }
        }

    private fun scanExternal(current: DocumentFile, prefix: String): List<VaultMarkdownFile> =
        current.listFiles().flatMap { file ->
            val path = if (prefix.isEmpty()) file.name.orEmpty() else "$prefix/${file.name.orEmpty()}"
            when {
                file.isDirectory -> scanExternal(file, path)
                file.name?.endsWith(".md", ignoreCase = true) == true -> {
                    val content = context.contentResolver.openInputStream(file.uri)?.bufferedReader(Charsets.UTF_8).use {
                        it?.readText().orEmpty()
                    }
                    listOf(VaultMarkdownFile(path, content, MarkdownCodec.metadata(content)))
                }
                else -> emptyList()
            }
        }

    private fun normalizePath(path: String): String = path.replace('\\', '/').trim('/').also {
        require(it.isNotBlank() && it.split('/').none { part -> part == ".." }) { "非法 Markdown 路径" }
    }

    private fun sanitizeFileName(value: String): String {
        val normalized = value.replace(Regex("[\\\\/:*?\"<>|]"), "-").trim().take(48)
        return normalized.ifBlank { "未命名" }
    }

    companion object {
        private const val PREFERENCES = "lifeos_vault"
        private const val KEY_TREE_URI = "tree_uri"
    }
}
