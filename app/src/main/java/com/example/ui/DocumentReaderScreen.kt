package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.ExtractedTerminology
import com.example.data.DocumentEntity
import com.example.data.toDomainIdList
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.formatDocumentSubtitle
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.components.sanitizeDocumentTitle
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidDialogShell
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGroupedDivider
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LiquidSegmentedControl
import com.example.ui.glass.LiquidTopNavBar
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.theme.AccentColor
import com.example.ui.theme.BgColor
import com.example.ui.theme.DangerColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * 全屏推入式 iOS 沉浸笔记阅读器（取代旧居中笔记详情弹窗）：
 * 支持「精要 / 认知卡片 / 原文」三段切换，原文与摘要均由开源 `mikepenz` Markdown 引擎排版。
 */
@Composable
fun DocumentReaderScreen(
    doc: DocumentEntity,
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit,
    onStartCoaching: () -> Unit,
    onGenerateStudy: (DocumentEntity) -> Unit,
    onOpenReview: (DocumentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val studyState by viewModel.studyGeneration.collectAsStateWithLifecycle()
    val studyArtifactFlow = remember(doc.id) { viewModel.observeStudyArtifact(doc.id) }
    val studyArtifact by studyArtifactFlow.collectAsStateWithLifecycle()

    val latestDoc = remember(documents, doc) { documents.firstOrNull { it.id == doc.id } ?: doc }
    val effectiveDoc = remember(latestDoc, studyArtifact) {
        val artifact = studyArtifact
        if (latestDoc.sourceAttachmentPath != null || artifact == null) latestDoc
        else latestDoc.copy(
            sourceAttachmentPath = artifact.sourceAttachmentPath,
            sourceMimeType = latestDoc.sourceMimeType ?: "application/octet-stream",
            sourceSha256 = latestDoc.sourceSha256 ?: artifact.sourceDigest
        )
    }
    val docInsights = remember(insights, doc.id) { insights.filter { it.documentId == doc.id } }
    val docTerms = remember(latestDoc.terminologyJson) {
        if (latestDoc.terminologyJson.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = Types.newParameterizedType(List::class.java, ExtractedTerminology::class.java)
                val adapter = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                    .adapter<List<ExtractedTerminology>>(type)
                adapter.fromJson(latestDoc.terminologyJson) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    val cleanTitle = remember(latestDoc.title, latestDoc.content) {
        sanitizeDocumentTitle(latestDoc.title, latestDoc.content)
    }
    val metaSubtitle = remember(latestDoc.mdPath, latestDoc.createdAt, latestDoc.isFlashNote) {
        formatDocumentSubtitle(latestDoc.mdPath, latestDoc.createdAt, latestDoc.isFlashNote)
    }
    val domainNames = remember(latestDoc.primaryDomainId, latestDoc.secondaryDomainIds, latestDoc.domains, activeDomains) {
        val rawIds = buildList {
            if (latestDoc.primaryDomainId.isNotBlank()) add(latestDoc.primaryDomainId)
            addAll(latestDoc.secondaryDomainIds.toDomainIdList())
            if (isEmpty() && latestDoc.domains.isNotBlank()) {
                addAll(latestDoc.domains.split(",").map { it.trim() }.filter { it.isNotBlank() })
            }
        }.distinct()
        rawIds.map { resolveDomainDisplayName(it, activeDomains) }.ifEmpty { listOf("未分类") }
    }

    var readerTab by rememberSaveable(doc.id) { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showDomainEditor by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val glassPrefs = LocalGlassPrefs.current

    // 原文分块缓存：仅在正文变化时重新切分，切到「原文」不再整篇排版
    val contentBlocks = remember(latestDoc.content) {
        splitMarkdownBlocks(latestDoc.content.ifBlank { "暂无正文内容" })
    }

    val pagerState = rememberPagerState(initialPage = readerTab.coerceIn(0, 2)) { 3 }
    val pagerScope = rememberCoroutineScope()
    var headerCollapsed by remember { mutableStateOf(false) }
    val collapseConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -2f) headerCollapsed = true
                else if (available.y > 2f) headerCollapsed = false
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect {
            readerTab = it
            headerCollapsed = false
        }
    }

    LiquidSecondaryBackdropSurface(
        modifier = modifier.testTag("document_reader_screen"),
        overlay = { readerContentBackdrop ->
            // 上层顶部：悬浮毛玻璃导航与分段栏（折射下方滚动的笔记内容，同步响应用户毛玻璃调节）
            LiquidGlassSurface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                blurRadius = glassPrefs.secondaryBlurDp().dp,
                backdrop = readerContentBackdrop,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(bottom = 10.dp)
                ) {
                    LiquidTopNavBar(
                        title = cleanTitle,
                        subtitle = "${displayCognitiveLevel(latestDoc.cognitiveLevel)} · $metaSubtitle",
                        onBack = onDismiss,
                        backContentDescription = "返回",
                        backdrop = readerContentBackdrop,
                        trailingActions = {
                            Box {
                                LiquidIconOrb(
                                    onClick = { menuExpanded = true },
                                    backdrop = readerContentBackdrop,
                                    contentDescription = "笔记选项",
                                    size = 40.dp,
                                    iconTint = FgColor
                                ) {
                                    Icon(Icons.Default.MoreHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    modifier = Modifier.background(Color(0xF8F7FAFF))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("编辑所属领域", color = FgColor, fontSize = 14.sp) },
                                        onClick = {
                                            menuExpanded = false
                                            showDomainEditor = true
                                        }
                                    )
                                    if (effectiveDoc.sourceAttachmentPath != null) {
                                        DropdownMenuItem(
                                            text = { Text("导图助学", color = FgColor, fontSize = 14.sp) },
                                            onClick = {
                                                menuExpanded = false
                                                onGenerateStudy(effectiveDoc)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("打开复习页", color = FgColor, fontSize = 14.sp) },
                                            onClick = {
                                                menuExpanded = false
                                                onOpenReview(effectiveDoc)
                                            }
                                        )
                                    }
                                    HorizontalDivider(thickness = 0.5.dp, color = Color(0x160F172A))
                                    DropdownMenuItem(
                                        text = { Text("删除笔记", color = DangerColor, fontSize = 14.sp) },
                                        onClick = {
                                            menuExpanded = false
                                            showDeleteConfirmation = true
                                        }
                                    )
                                }
                            }
                        }
                    )

                    AnimatedVisibility(
                        visible = !headerCollapsed,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "归属 · ${domainNames.joinToString(" / ")}",
                                fontSize = 13.sp,
                                color = MutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "调整领域",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = SignalBlue,
                                modifier = Modifier
                                    .clickable { showDomainEditor = true }
                                    .padding(start = 10.dp, top = 4.dp, bottom = 4.dp)
                            )
                        }

                        LiquidSegmentedControl(
                            labels = listOf("精要", "卡片 (${docInsights.size})", "原文"),
                            selectedIndex = pagerState.currentPage,
                            onSelected = { pagerScope.launch { pagerState.animateScrollToPage(it) } },
                            modifier = Modifier.testTag("document_reader_tabs")
                        )
                    }
                    }
                }
            }

            // 上层底部：悬浮毛玻璃操作栏（下滑阅读时滑出收起，上滑或生成中恢复）
            AnimatedVisibility(
                visible = !headerCollapsed || studyState is StudyGenerationState.Running,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                blurRadius = glassPrefs.secondaryBlurDp().dp,
                backdrop = readerContentBackdrop,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isThisDocRunning = (studyState as? StudyGenerationState.Running)?.let {
                        (it.documentId == 0 || it.documentId == doc.id) && studyArtifact?.status != "ready"
                    } == true
                    val thisDocError = (studyState as? StudyGenerationState.Error)?.takeIf {
                        (it.documentId == 0 || it.documentId == doc.id) && studyArtifact?.status != "ready"
                    }
                    if (isThisDocRunning) {
                        val running = studyState as StudyGenerationState.Running
                        LinearProgressIndicator(
                            progress = { running.progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(running.stage, color = MutedColor, fontSize = 12.sp)
                    } else if (thisDocError != null) {
                        Text(thisDocError.message, color = DangerColor, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .align(Alignment.CenterHorizontally),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidButton(
                            onClick = onStartCoaching,
                            backdrop = readerContentBackdrop,
                            height = 46.dp,
                            horizontalPadding = 12.dp,
                            tint = AccentColor,
                            modifier = Modifier.weight(1.22f)
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("AI 导师对话", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1)
                        }
                        if (effectiveDoc.sourceAttachmentPath != null) {
                            LiquidButton(
                                onClick = { onGenerateStudy(effectiveDoc) },
                                backdrop = readerContentBackdrop,
                                height = 46.dp,
                                horizontalPadding = 10.dp,
                                enabled = !isThisDocRunning,
                                modifier = Modifier.weight(1.03f)
                            ) {
                                Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text("导图助学", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            LiquidButton(
                                onClick = { onOpenReview(effectiveDoc) },
                                backdrop = readerContentBackdrop,
                                height = 46.dp,
                                horizontalPadding = 10.dp,
                                modifier = Modifier.weight(0.78f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text("复习", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
            }
        }
    ) {
        val readerBackdrop = LocalAmbientBackdrop.current
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().nestedScroll(collapseConnection),
            beyondViewportPageCount = 0,
            key = { it }
        ) { page ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (page == 2) {
                // 原文：按段落分块的懒加载列表，仅组合可见块（避免一次性排版整篇长文导致卡顿）
                SelectionContainer {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 166.dp, bottom = 104.dp)
                    ) {
                        val lastIdx = contentBlocks.lastIndex
                        itemsIndexed(contentBlocks, key = { i, _ -> i }) { i, block ->
                            val top = if (i == 0) 22.dp else 0.dp
                            val bottom = if (i == lastIdx) 22.dp else 0.dp
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.84f)),
                                        RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
                                    )
                                    .padding(
                                        start = 18.dp, end = 18.dp,
                                        top = if (i == 0) 20.dp else 0.dp,
                                        bottom = if (i == lastIdx) 20.dp else 0.dp
                                    )
                            ) {
                                MarkdownText(
                                    markdown = block,
                                    textColor = FgColor,
                                    fontSize = 16.sp,
                                    syncParseLimit = 1600
                                )
                            }
                        }
                    }
                }
            } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 166.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                    when (page) {
                        0 -> {
                            item {
                                LiquidInsetGroupedSection(title = "核心摘要") {
                                    Box(modifier = Modifier.padding(16.dp)) {
                                        MarkdownText(
                                            markdown = latestDoc.summary.ifBlank { "暂无摘要，点击下方按钮可发起 AI 导师深度对话。" },
                                            textColor = FgColor,
                                            fontSize = 15.sp,
                                            selectable = true
                                        )
                                    }
                                }
                            }
                            if (!latestDoc.coreDebates.isNullOrBlank()) {
                                item {
                                    LiquidInsetGroupedSection(title = "核心冲突与辨析") {
                                        Box(modifier = Modifier.padding(16.dp)) {
                                            MarkdownText(
                                                markdown = latestDoc.coreDebates,
                                                textColor = Fg2Color,
                                                fontSize = 14.5.sp,
                                                selectable = true
                                            )
                                        }
                                    }
                                }
                            }
                            if (!latestDoc.actionableSteps.isNullOrBlank()) {
                                item {
                                    LiquidInsetGroupedSection(title = "实践指南") {
                                        Box(modifier = Modifier.padding(16.dp)) {
                                            MarkdownText(
                                                markdown = latestDoc.actionableSteps,
                                                textColor = Fg2Color,
                                                fontSize = 14.5.sp,
                                                selectable = true
                                            )
                                        }
                                    }
                                }
                            }
                            if (docTerms.isNotEmpty()) {
                                item {
                                    LiquidInsetGroupedSection(title = "核心术语词典（${docTerms.size}）") {
                                        docTerms.forEachIndexed { idx, term ->
                                            if (idx > 0) LiquidGroupedDivider()
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = term.term,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = FgColor
                                                )
                                                Text(
                                                    text = term.definition,
                                                    fontSize = 14.sp,
                                                    lineHeight = 21.sp,
                                                    color = Fg2Color
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (docInsights.isEmpty()) {
                                item {
                                    LiquidInsetGroupedSection {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("尚未提取认知卡片", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = FgColor)
                                            Text("可以通过 AI 导师对话提炼原则，或在知识库手动创建认知卡片。", fontSize = 14.sp, color = MutedColor)
                                        }
                                    }
                                }
                            } else {
                                item {
                                    LiquidInsetGroupedSection(title = "提取认知卡片（${docInsights.size}）") {
                                        docInsights.forEachIndexed { idx, insight ->
                                            if (idx > 0) LiquidGroupedDivider()
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${displayCognitiveLevel(insight.cognitiveLevel)} · ${if (insight.isConfirmed) "正式原则" else "候选认知"}",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (insight.isConfirmed) AccentColor else MutedColor
                                                    )
                                                    Text(
                                                        text = "置信度 ${(insight.confidence * 100).toInt()}%",
                                                        fontSize = 12.sp,
                                                        color = MutedColor
                                                    )
                                                }
                                                Text(
                                                    text = insight.content,
                                                    fontSize = 15.5.sp,
                                                    lineHeight = 23.sp,
                                                    color = FgColor
                                                )
                                                if (!insight.isConfirmed && insight.cognitiveLevel.uppercase() == "PRINCIPLE") {
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                        LiquidButton(
                                                            onClick = { viewModel.confirmInsight(insight) },
                                                            backdrop = readerBackdrop,
                                                            height = 36.dp,
                                                            horizontalPadding = 14.dp,
                                                            tint = AccentColor
                                                        ) {
                                                            Text("晋升为正式原则", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> Unit
                    }
                    item { Spacer(Modifier.height(8.dp)) }
            }
            }
            }
        }
    }

    if (showDomainEditor) {
        DomainAssignmentDialog(
            itemTitle = cleanTitle,
            domains = activeDomains,
            primaryDomainId = latestDoc.primaryDomainId,
            secondaryDomainIds = latestDoc.secondaryDomainIds.toDomainIdList(),
            onDismiss = { showDomainEditor = false },
            onSave = { primary, secondary ->
                viewModel.updateDomains("DOCUMENT", latestDoc.id, primary, secondary)
            }
        )
    }

    if (showDeleteConfirmation) {
        LiquidDialogShell(
            onDismissRequest = { showDeleteConfirmation = false },
            title = "彻底删除笔记？",
            subtitle = "此操作不可恢复",
            footer = {
                LiquidButton(
                    onClick = { showDeleteConfirmation = false },
                    height = 40.dp,
                    horizontalPadding = 16.dp
                ) {
                    Text("取消", fontSize = 13.sp)
                }
                LiquidButton(
                    onClick = {
                        viewModel.deleteDocument(latestDoc)
                        showDeleteConfirmation = false
                        onDismiss()
                    },
                    height = 40.dp,
                    horizontalPadding = 18.dp,
                    tint = DangerColor
                ) {
                    Text("彻底删除", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        ) {
            Text(
                text = "将删除「$cleanTitle」的本地 Markdown，以及由此提取的认知、行动、习惯、关系与对话引用。",
                color = MutedColor,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

/**
 * 将 Markdown 按空行切成约 [maxChars] 字的块（保持围栏代码块完整），供懒加载列表按需排版。
 */
internal fun splitMarkdownBlocks(markdown: String, maxChars: Int = 900): List<String> {
    val blocks = mutableListOf<String>()
    val current = StringBuilder()
    var inFence = false
    fun flush() {
        if (current.isNotBlank()) blocks += current.toString().trimEnd()
        current.clear()
    }
    for (line in markdown.lines()) {
        if (line.trimStart().startsWith("```")) inFence = !inFence
        current.append(line).append('\n')
        if (!inFence && line.isBlank() && current.length >= maxChars) flush()
    }
    flush()
    return blocks.ifEmpty { listOf(markdown) }
}
