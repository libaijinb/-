package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.AiApiClient
import com.example.data.InsightEntity
import com.example.data.toDomainIdList
import com.example.ui.theme.AccentColor
import com.example.ui.theme.SurfaceColor
import com.example.ui.theme.SurfaceInset
import androidx.compose.ui.focus.onFocusChanged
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
    
    // Load persisted AI guide from the database, unique to this insight
    var aiGuideContent by remember(latestInsight.aiActionGuide) { mutableStateOf(latestInsight.aiActionGuide) }
    var isGenerating by remember { mutableStateOf(false) }
    
    val coroutineScope = rememberCoroutineScope()
    
    val content = @Composable {
        Column(modifier = Modifier
            .fillMaxSize()
            .background(SurfaceColor)
            .let { modifier ->
                if (isFullScreen) {
                    modifier.systemBarsPadding().imePadding()
                } else {
                    modifier.imePadding()
                }
            }
            .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) t("编辑卡片", "Edit Card", viewModel) else t("认知卡片详情", "Insight Details", viewModel),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.example.ui.theme.FgColor
                )
                Row {
                    IconButton(onClick = { showDomainEditor = true }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "编辑主要和次要领域",
                            tint = AccentColor
                        )
                    }
                    IconButton(onClick = { isFullScreen = !isFullScreen }) {
                        Icon(
                            if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Full Screen",
                            tint = com.example.ui.theme.MutedColor
                        )
                    }
                    if (!isFullScreen) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = com.example.ui.theme.MutedColor)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val scrollState = rememberScrollState()
            Column(modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
            ) {
                if (isEditing) {
                    OutlinedTextField(
                        value = editedContent,
                        onValueChange = { editedContent = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentColor,
                            focusedTextColor = com.example.ui.theme.FgColor,
                            unfocusedTextColor = com.example.ui.theme.FgColor
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { isEditing = false }) {
                            Text(t("取消", "Cancel", viewModel), color = com.example.ui.theme.MutedColor)
                        }
                        Button(
                            onClick = {
                                viewModel.updateInsight(latestInsight.copy(content = editedContent))
                                isEditing = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
                        ) {
                            Text(t("保存", "Save", viewModel), color = Color.White)
                        }
                    }
                } else {
                    Text(
                        text = editedContent,
                        color = com.example.ui.theme.FgColor,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (aiGuideContent == null && !isGenerating) {
                        Button(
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
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceInset)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp), tint = AccentColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(t("AI 生成“知行合一”行动指南", "AI Generate Action Guide", viewModel), color = AccentColor)
                        }
                    } else if (isGenerating) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AccentColor, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(t("AI正在思考中...", "AI is thinking...", viewModel), color = com.example.ui.theme.MutedColor)
                        }
                    } else if (aiGuideContent != null) {
                        HorizontalDivider(color = com.example.ui.theme.BorderRule)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(20.dp), tint = AccentColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = t("知行合一行动指南", "Action Guide", viewModel),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        MarkdownText(
                            markdown = aiGuideContent!!,
                            textColor = com.example.ui.theme.FgColor,
                            fontSize = 14.sp
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = com.example.ui.theme.BorderRule.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = t("💡 对上述内容提问，或输入特定修改要求：", "💡 Ask questions or request modifications to this guide:", viewModel),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentColor,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        var customRequest by remember { mutableStateOf("") }
                        var isRefining by remember { mutableStateOf(false) }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customRequest,
                                onValueChange = { customRequest = it },
                                placeholder = {
                                    Text(
                                        text = t("例如：结合我的具体工作、更具体一些...", "E.g. tailor for my specific job, provide more detail...", viewModel),
                                        fontSize = 12.sp,
                                        color = com.example.ui.theme.MutedColor
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(max = 80.dp)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            coroutineScope.launch {
                                                // Wait for soft keyboard to finish rendering/resizing
                                                delay(300)
                                                scrollState.animateScrollTo(scrollState.maxValue)
                                            }
                                        }
                                    },
                                textStyle = TextStyle(fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentColor,
                                    unfocusedBorderColor = com.example.ui.theme.BorderRule,
                                    focusedTextColor = com.example.ui.theme.FgColor,
                                    unfocusedTextColor = com.example.ui.theme.FgColor,
                                    focusedContainerColor = SurfaceColor,
                                    unfocusedContainerColor = SurfaceColor,
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isRefining) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AccentColor, strokeWidth = 2.dp)
                            } else {
                                IconButton(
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
                                    modifier = Modifier
                                        .background(if (customRequest.isNotBlank()) AccentColor else SurfaceInset, RoundedCornerShape(50.dp))
                                        .size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Send",
                                        tint = if (customRequest.isNotBlank()) Color.White else com.example.ui.theme.MutedColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(if (isFullScreen) 140.dp else 100.dp))
                    }
                }
            }
            
            if (!isEditing && !isFullScreen) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { isEditing = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = com.example.ui.theme.MutedColor)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(t("编辑", "Edit", viewModel), color = com.example.ui.theme.MutedColor)
                    }
                    Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentColor)) {
                        Text(t("关闭", "Close", viewModel), color = Color.White)
                    }
                }
            }
        }
    }
    
    if (isFullScreen) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            content()
        }
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                decorFitsSystemWindows = false
            )
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f) // Slightly taller to fit the interactive box
                    .border(1.dp, com.example.ui.theme.BorderRule, RoundedCornerShape(16.dp))
            ) {
                content()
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
