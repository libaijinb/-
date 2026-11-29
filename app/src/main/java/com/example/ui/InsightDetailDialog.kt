package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.AiApiClient
import com.example.data.InsightEntity
import com.example.data.toDomainIdList
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.glass.LiquidBottomSheet
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidOverlayEntry
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LiquidTextField
import com.example.ui.glass.LiquidTopNavBar
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.glass.LocalLiquidOverlayHost
import com.example.ui.glass.LocalLiquidToast
import com.example.ui.glass.LocalWindowBackdrop
import com.example.ui.theme.AccentColor
import com.example.ui.theme.DangerColor
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InsightDetailDialog(
    insight: InsightEntity,
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    var isFullScreen by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }

    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val latestInsight = remember(insights, insight) {
        insights.find { it.id == insight.id } ?: insight
    }
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()

    var editedContent by remember(latestInsight.content) { mutableStateOf(latestInsight.content) }
    val aiJobs by viewModel.aiJobs.collectAsStateWithLifecycle()
    val guideJobKey = "insight_guide_${latestInsight.id}"
    val guideJob = aiJobs[guideJobKey]
    val isGuideRunning = guideJob?.status == AiJobStatus.RUNNING
    val guideError = if (guideJob?.status == AiJobStatus.ERROR) guideJob.errorMessage else null
    val streamingPartial = if (isGuideRunning) guideJob?.partialText?.takeIf { it.isNotBlank() } else null

    var showDomainEditor by remember { mutableStateOf(false) }
    val aiGuideContent = streamingPartial ?: latestInsight.aiActionGuide
    var customRequest by remember(latestInsight.id) { mutableStateOf("") }
    val showToast = LocalLiquidToast.current
    val coroutineScope = rememberCoroutineScope()

    val domainName = remember(latestInsight.primaryDomainId, latestInsight.domains, activeDomains) {
        val rawId = latestInsight.primaryDomainId.ifBlank { latestInsight.domains.substringBefore(",") }
        resolveDomainDisplayName(rawId, activeDomains)
    }
    val levelLabel = remember(latestInsight.cognitiveLevel) {
        displayCognitiveLevel(latestInsight.cognitiveLevel)
    }

    val scrollState = rememberScrollState()

    @Composable
    fun InsightBodyContent() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("insight_detail_content"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isEditing) {
                LiquidTextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    label = t("卡片内容", "Content", viewModel),
                    singleLine = false,
                    minLines = 4,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LiquidButton(onClick = { isEditing = false }, height = 40.dp, horizontalPadding = 16.dp) {
                        Text(t("取消", "Cancel", viewModel), fontSize = 13.sp)
                    }
                    LiquidButton(
                        onClick = {
                            viewModel.updateInsight(latestInsight.copy(content = editedContent))
                            isEditing = false
                        },
                        height = 40.dp,
                        horizontalPadding = 20.dp,
                        tint = AccentColor
                    ) {
                        Text(t("保存", "Save", viewModel), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                LiquidInsetGroupedSection(tintColor = Color(0xFFFFFFFF)) {
                    Text(
                        text = editedContent,
                        color = FgColor,
                        fontSize = 15.5.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                if (aiGuideContent == null && !isGuideRunning) {
                    if (guideError != null) {
                        LiquidInsetGroupedSection(tintColor = DangerColor.copy(alpha = 0.08f)) {
                            Text(
                                text = guideError.orEmpty(),
                                color = DangerColor,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                    LiquidButton(
                        onClick = {
                            if (isGuideRunning) return@LiquidButton
                            viewModel.generateInsightActionGuideAsync(latestInsight.id)
                            showToast("已提交后台生成，可随时关闭页面")
                        },
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp), tint = AccentColor)
                        Text(
                            if (guideError != null) t("重新生成知行合一行动指南", "Retry Action Guide", viewModel)
                            else t("生成知行合一行动指南", "Generate Action Guide", viewModel),
                            color = AccentColor,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else if (aiGuideContent == null && isGuideRunning) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AccentColor, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            t("正在后台生成行动指南…（可随时关闭，完成后自动保存）", "Generating in background…", viewModel),
                            color = MutedColor,
                            fontSize = 13.sp
                        )
                    }
                } else if (aiGuideContent != null) {
                    LiquidInsetGroupedSection(
                        title = if (isGuideRunning) {
                            t("知行合一行动指南 · 正在流式生成…", "Action Guide · Streaming…", viewModel)
                        } else {
                            t("知行合一行动指南", "Action Guide", viewModel)
                        },
                        tintColor = Color(0xFFFFFFFF)
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            MarkdownText(
                                markdown = aiGuideContent.orEmpty(),
                                textColor = FgColor,
                                fontSize = 14.5.sp,
                                selectable = true
                            )
                        }
                    }

                    if (guideError != null) {
                        LiquidInsetGroupedSection(tintColor = DangerColor.copy(alpha = 0.08f)) {
                            Text(
                                text = guideError.orEmpty(),
                                color = DangerColor,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Text(
                        text = t("对上述内容提问或微调：", "Ask or refine this guide:", viewModel),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FgColor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidTextField(
                            value = customRequest,
                            onValueChange = { customRequest = it },
                            placeholder = t("例如：结合日常工作给具体步骤…", "E.g. tailor for my job…", viewModel),
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        coroutineScope.launch {
                                            delay(260)
                                            scrollState.animateScrollTo(scrollState.maxValue)
                                        }
                                    }
                                }
                        )
                        if (isGuideRunning) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AccentColor, strokeWidth = 2.dp)
                        } else {
                            LiquidIconOrb(
                                onClick = {
                                    if (isGuideRunning || customRequest.isBlank()) return@LiquidIconOrb
                                    val reqText = customRequest
                                    customRequest = ""
                                    viewModel.refineInsightActionGuideAsync(latestInsight.id, reqText)
                                    showToast("已提交后台微调，可随时关闭页面")
                                },
                                contentDescription = "发送请求",
                                size = 42.dp,
                                tint = if (customRequest.isNotBlank()) AccentColor else Color.Unspecified,
                                iconTint = if (customRequest.isNotBlank()) Color.White else MutedColor
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isFullScreen) {
        val overlayHost = LocalLiquidOverlayHost.current
        val renderFullScreen: @Composable () -> Unit = {
            val glassPrefs = LocalGlassPrefs.current
            BackHandler { isFullScreen = false }
            LiquidSecondaryBackdropSurface(
                parentBackdrop = LocalWindowBackdrop.current ?: LocalAmbientBackdrop.current,
                overlay = { contentBackdrop ->
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                        tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                        blurRadius = glassPrefs.secondaryBlurDp().dp,
                        backdrop = contentBackdrop,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            LiquidTopNavBar(
                                title = if (isEditing) t("编辑认知卡片", "Edit Card", viewModel) else t("认知卡片详情", "Insight Details", viewModel),
                                subtitle = "$domainName · $levelLabel",
                                onBack = { isFullScreen = false },
                                backContentDescription = "退出全屏",
                                backdrop = contentBackdrop,
                                trailingActions = {
                                    LiquidIconOrb(
                                        onClick = { showDomainEditor = true },
                                        backdrop = contentBackdrop,
                                        contentDescription = "编辑主要和次要领域",
                                        size = 38.dp,
                                        iconTint = AccentColor
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    LiquidIconOrb(
                                        onClick = onDismiss,
                                        backdrop = contentBackdrop,
                                        contentDescription = "关闭",
                                        size = 38.dp,
                                        iconTint = FgColor
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            )
                        }
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(scrollState)
                        .padding(start = 20.dp, end = 20.dp, top = 74.dp, bottom = 40.dp)
                ) {
                    InsightBodyContent()
                }
            }
        }

        if (overlayHost != null) {
            val entryId = remember { System.nanoTime() }
            DisposableEffect(overlayHost, entryId) {
                overlayHost.upsert(LiquidOverlayEntry(entryId, renderFullScreen))
                onDispose { overlayHost.remove(entryId) }
            }
        } else {
            Dialog(
                onDismissRequest = { isFullScreen = false },
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
            ) {
                renderFullScreen()
            }
        }
    } else {
        LiquidBottomSheet(
            onDismissRequest = onDismiss,
            title = if (isEditing) t("编辑认知卡片", "Edit Card", viewModel) else t("认知卡片详情", "Insight Details", viewModel),
            subtitle = "$domainName · $levelLabel",
            scrollable = true,
            trailingAction = {
                LiquidIconOrb(
                    onClick = { showDomainEditor = true },
                    contentDescription = "编辑主要和次要领域",
                    size = 36.dp,
                    iconTint = AccentColor
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                LiquidIconOrb(
                    onClick = { isFullScreen = true },
                    contentDescription = "全屏查看",
                    size = 36.dp,
                    iconTint = FgColor
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            },
            footer = if (isEditing) null else {
                {
                    LiquidButton(
                        onClick = { isEditing = true },
                        height = 42.dp,
                        horizontalPadding = 16.dp
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(t("编辑正文", "Edit", viewModel), fontSize = 13.sp)
                    }
                    LiquidButton(
                        onClick = onDismiss,
                        height = 42.dp,
                        horizontalPadding = 20.dp,
                        tint = AccentColor
                    ) {
                        Text(t("完成", "Close", viewModel), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        ) {
            InsightBodyContent()
        }
    }

    if (showDomainEditor) {
        DomainAssignmentDialog(
            itemTitle = latestInsight.content,
            domains = activeDomains,
            primaryDomainId = latestInsight.primaryDomainId,
            secondaryDomainIds = latestInsight.secondaryDomainIds.toDomainIdList(),
            onDismiss = { showDomainEditor = false },
            onSave = { primary, secondary ->
                viewModel.updateDomains("INSIGHT", latestInsight.id, primary, secondary)
            }
        )
    }
}
