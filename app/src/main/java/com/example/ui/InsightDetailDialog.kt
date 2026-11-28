package com.example.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.AiApiClient
import com.example.data.InsightEntity
import com.example.data.toDomainIdList
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidTextField
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.BorderRule
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.liquidGlass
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
    var showDomainEditor by remember { mutableStateOf(false) }
    var aiGuideContent by remember(latestInsight.aiActionGuide) { mutableStateOf(latestInsight.aiActionGuide) }
    var isGenerating by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val domainName = remember(latestInsight.primaryDomainId, latestInsight.domains, activeDomains) {
        val rawId = latestInsight.primaryDomainId.ifBlank { latestInsight.domains.substringBefore(",") }
        resolveDomainDisplayName(rawId, activeDomains)
    }

    val bodyContent: @Composable () -> Unit = {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFullScreen) Modifier.systemBarsPadding().imePadding() else Modifier.imePadding()
                )
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 顶部液态玻璃栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) t("编辑认知卡片", "Edit Card", viewModel) else t("认知卡片详情", "Insight Details", viewModel),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = FgColor
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CapsuleShape)
                                .background(AccentSoftColor)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(domainName, fontSize = 10.5.sp, color = AccentColor, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CapsuleShape)
                                .background(SignalBlue.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(latestInsight.cognitiveLevel, fontSize = 10.5.sp, color = SignalBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                LiquidIconOrb(
                    onClick = { showDomainEditor = true },
                    backdrop = null,
                    contentDescription = "编辑主要和次要领域",
                    size = 36.dp,
                    iconTint = AccentColor
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                LiquidIconOrb(
                    onClick = { isFullScreen = !isFullScreen },
                    backdrop = null,
                    contentDescription = if (isFullScreen) "退出全屏" else "全屏查看",
                    size = 36.dp,
                    iconTint = Fg2Color
                ) {
                    Icon(
                        if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                }
                LiquidIconOrb(
                    onClick = onDismiss,
                    backdrop = null,
                    contentDescription = "关闭",
                    size = 36.dp,
                    iconTint = Fg2Color
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            HorizontalDivider(color = BorderRule)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        LiquidButton(onClick = { isEditing = false }, backdrop = null, height = 38.dp, horizontalPadding = 16.dp) {
                            Text(t("取消", "Cancel", viewModel), fontSize = 12.5.sp)
                        }
                        LiquidButton(
                            onClick = {
                                viewModel.updateInsight(latestInsight.copy(content = editedContent))
                                isEditing = false
                            },
                            backdrop = null,
                            height = 38.dp,
                            horizontalPadding = 18.dp,
                            tint = AccentColor
                        ) {
                            Text(t("保存", "Save", viewModel), fontSize = 12.5.sp, color = Color.White)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = 18.dp)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = editedContent,
                            color = FgColor,
                            fontSize = 15.sp,
                            lineHeight = 24.sp
                        )
                    }

                    if (aiGuideContent == null && !isGenerating) {
                        LiquidButton(
                            onClick = {
                                isGenerating = true
                                coroutineScope.launch {
                                    val prompt = """
                                        基于以下认知/原则：
                                        "${latestInsight.content}"
                                        
                                        请详细说明如何按照“知行合一”的原则，在实际生活中践行这条认知。
                                        要求包含以下内容，并且内容要详细：
                                        1. 适用场景（具体的生活/工作场景）
                                        2. 符号化流程图（使用Markdown代码块绘制简单的ASCII或符号化流程图）
                                        3. 拆分的详细步骤及对应的解释说明
                                        4. 实践中的难点及克服建议
                                        
                                        请直接使用Markdown格式返回内容，条理清晰。
                                    """.trimIndent()
                                    val response = AiApiClient.getCompletion(
                                        systemInstruction = "You are an expert action coach. The user will provide a principle, and you must explain how to apply it following the philosophy of 'Unity of Knowledge and Action' (知行合一). Provide a symbolic flowchart in markdown code block, and detailed steps.",
                                        userPrompt = prompt,
                                        temperature = 0.5f,
                                        responseJson = false
                                    )
                                    val updatedText = response ?: "Error generating response."
                                    aiGuideContent = updatedText
                                    viewModel.updateInsight(latestInsight.copy(aiActionGuide = updatedText))
                                    isGenerating = false
                                }
                            },
                            backdrop = null,
                            height = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp), tint = AccentColor)
                            Text(t("AI 生成“知行合一”行动指南", "AI Generate Action Guide", viewModel), color = AccentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (isGenerating) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AccentColor, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(t("AI正在思考中...", "AI is thinking...", viewModel), color = MutedColor, fontSize = 13.sp)
                        }
                    } else if (aiGuideContent != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 18.dp)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(18.dp), tint = AccentColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = t("知行合一行动指南", "Action Guide", viewModel),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentColor
                                )
                            }
                            MarkdownText(
                                markdown = aiGuideContent.orEmpty(),
                                textColor = FgColor,
                                fontSize = 13.5.sp
                            )
                        }

                        Text(
                            text = t("💡 对上述内容提问，或输入特定修改要求：", "💡 Ask questions or request modifications to this guide:", viewModel),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentColor
                        )

                        var customRequest by remember { mutableStateOf("") }
                        var isRefining by remember { mutableStateOf(false) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidTextField(
                                value = customRequest,
                                onValueChange = { customRequest = it },
                                placeholder = t("例如：结合我的具体工作、更具体一些...", "E.g. tailor for my job...", viewModel),
                                singleLine = false,
                                maxLines = 3,
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            coroutineScope.launch {
                                                delay(300)
                                                scrollState.animateScrollTo(scrollState.maxValue)
                                            }
                                        }
                                    }
                            )
                            if (isRefining) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AccentColor, strokeWidth = 2.dp)
                            } else {
                                LiquidIconOrb(
                                    onClick = {
                                        if (customRequest.isNotBlank()) {
                                            isRefining = true
                                            coroutineScope.launch {
                                                val prompt = """
                                                    用户针对以下原认知卡片内容：
                                                    "${latestInsight.content}"
                                                    
                                                    当前已生成的“知行合一”行动指南如下：
                                                    "${aiGuideContent}"
                                                    
                                                    用户提出了以下特定的修改、优化或提问要求：
                                                    "${customRequest}"
                                                    
                                                    请你根据用户的特定要求，对已生成的行动指南进行针对性的修改、润色或扩充。
                                                    要求保持格式条理清晰：
                                                    1. 适用场景（具体的生活/工作场景）
                                                    2. 符号化流程图（使用Markdown代码块绘制简单的ASCII或符号化流程图）
                                                    3. 拆分的详细步骤及对应的解释说明
                                                    4. 实践中的难点及克服建议
                                                    
                                                    请直接使用Markdown格式返回完整的、修改后的内容，条理清晰，确保充分满足用户的特定要求。
                                                """.trimIndent()
                                                val response = AiApiClient.getCompletion(
                                                    systemInstruction = "You are an expert action coach. The user will ask to modify the action guide of a principle. You must rewrite the guide incorporating their feedback elegantly.",
                                                    userPrompt = prompt,
                                                    temperature = 0.5f,
                                                    responseJson = false
                                                )
                                                if (response != null) {
                                                    aiGuideContent = response
                                                    viewModel.updateInsight(latestInsight.copy(aiActionGuide = response))
                                                    customRequest = ""
                                                }
                                                isRefining = false
                                            }
                                        }
                                    },
                                    backdrop = null,
                                    contentDescription = "发送请求",
                                    size = 40.dp,
                                    tint = if (customRequest.isNotBlank()) AccentColor else Color.Unspecified,
                                    iconTint = if (customRequest.isNotBlank()) Color.White else MutedColor
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(if (isFullScreen) 80.dp else 40.dp))
                    }
                }
            }

            if (!isEditing && !isFullScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidButton(
                        onClick = { isEditing = true },
                        backdrop = null,
                        height = 38.dp,
                        horizontalPadding = 16.dp
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(t("编辑正文", "Edit", viewModel), fontSize = 12.5.sp)
                    }
                    LiquidButton(
                        onClick = onDismiss,
                        backdrop = null,
                        height = 38.dp,
                        horizontalPadding = 18.dp,
                        tint = AccentColor
                    ) {
                        Text(t("完成", "Close", viewModel), fontSize = 12.5.sp, color = Color.White)
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        if (isFullScreen) {
            val fullBackdrop = rememberLayerBackdrop()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .animateContentSize(tween(240))
            ) {
                LiquidAmbientBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(fullBackdrop)
                )
                androidx.compose.runtime.CompositionLocalProvider(LocalAmbientBackdrop provides fullBackdrop) {
                    bodyContent()
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x660B1220))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.84f)
                        .animateContentSize(tween(240))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    cornerRadius = 28.dp,
                    tintColor = Color(0xF7F6FAFF),
                    enableLiveRefraction = false
                ) {
                    bodyContent()
                }
            }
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
