package com.example.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SurfaceInset
import kotlinx.coroutines.delay

/**
 * 统一 iOS 26 弹簧滑动液态玻璃分段控制器：
 * 滑块严格限制在轨道内边距内，带真实弹簧位移动画，彻底消除旧 Surface 48dp 溢出缺陷。
 */
@Composable
fun LiquidSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector>? = null,
    height: Dp = 44.dp
) {
    if (labels.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, labels.lastIndex)
    val trackShape = RoundedCornerShape(18.dp)
    val thumbShape = RoundedCornerShape(14.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(trackShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x88DCE6F4), Color(0xA6E8F0FA))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.72f), trackShape)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / labels.size
        val thumbOffsetX by animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 420f
            ),
            label = "segmented-thumb-offset"
        )

        // 滑动液态玻璃水滴指示器
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = thumbShape,
                    ambientColor = Color(0x220F172A),
                    spotColor = Color(0x1E0F172A)
                )
                .clip(thumbShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xF6FFFFFF), Color(0xDCF3F9FF))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.96f), thumbShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == safeIndex
                val contentColor by animateColorAsState(
                    targetValue = if (active) AccentColor else Fg2Color.copy(alpha = 0.86f),
                    animationSpec = tween(180),
                    label = "segmented-text-color"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelected(index) }
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icons != null && index < icons.size) {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = label,
                        color = contentColor,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 高对比度液态玻璃水滴勾选框：
 * 未选中状态下有清晰的磨砂白底与柔灰蓝边框，选中时展现翡翠渐变 + 弹性对勾 + 完成微光脉冲。
 */
@Composable
fun LiquidCheckBox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentColor
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var initialized by remember { mutableStateOf(false) }
    var showCompletionPulse by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (initialized && checked) {
            showCompletionPulse = true
            delay(260)
            showCompletionPulse = false
        }
        initialized = true
    }

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "liquid-check-press"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (showCompletionPulse) 1.6f else 0.7f,
        animationSpec = tween(240),
        label = "liquid-check-pulse-scale"
    )
    val pulseAlpha by animateFloatAsState(
        targetValue = if (showCompletionPulse) 0.42f else 0f,
        animationSpec = tween(240),
        label = "liquid-check-pulse-alpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color(0xFF7B8CA3),
        animationSpec = tween(160),
        label = "liquid-check-border"
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color(0xE8FFFFFF),
        animationSpec = tween(160),
        label = "liquid-check-fill"
    )
    val boxShape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .size(34.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onClick = onCheckedChange
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .background(accentColor.copy(alpha = 0.25f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(boxShape)
                .background(
                    if (checked) {
                        Brush.linearGradient(
                            colors = listOf(fillColor, fillColor.copy(alpha = 0.88f))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xF2FFFFFF), Color(0xDCEAF1FA))
                        )
                    }
                )
                .border(
                    width = if (checked) 1.dp else 1.8.dp,
                    color = borderColor,
                    shape = boxShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = checked,
                enter = fadeIn(tween(90)) + scaleIn(
                    initialScale = 0.45f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ),
                exit = fadeOut(tween(80)) + scaleOut(targetScale = 0.45f, animationSpec = tween(80))
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * 统一柔光液态玻璃输入框（替代生硬的原生 Material 默认输入框）。
 */
@Composable
fun LiquidTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Fg2Color
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0x9AE4ECF8))
                .border(1.dp, Color.White.copy(alpha = 0.85f), shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cursorBrush = SolidColor(AccentColor),
                textStyle = TextStyle(
                    color = FgColor,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                color = MutedColor,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (trailingContent != null) {
                Spacer(Modifier.width(8.dp))
                trailingContent()
            }
        }
    }
}

/**
 * 统一可选中液态玻璃胶囊标签（单选/多选通用，带弹簧按压缩放与平滑色彩反馈）。
 */
@Composable
fun LiquidSelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentColor,
    leadingIcon: ImageVector? = null,
    showCheckWhenSelected: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chip-press"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.16f) else Color(0xACFFFFFF),
        animationSpec = tween(160),
        label = "chip-bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f),
        animationSpec = tween(160),
        label = "chip-border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accentColor else Fg2Color,
        animationSpec = tween(160),
        label = "chip-text"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CapsuleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CapsuleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        if (showCheckWhenSelected && selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 全 App 统一 iOS 26 液态玻璃弹窗容器（取代所有灰紫原生 AlertDialog / Dialog）。
 */
@Composable
fun LiquidDialogShell(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerActions: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scaleAnim = remember { Animatable(0.93f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(180))
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x660B1220))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            val dialogBackdrop = LocalAmbientBackdrop.current
            LiquidGlassSurface(
                modifier = modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.92f)
                    .heightIn(max = 720.dp)
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        alpha = alphaAnim.value
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                cornerRadius = 28.dp,
                padding = PaddingValues(18.dp),
                tintColor = Color(0xFEF8FBFF),
                enableLiveRefraction = false,
                backdrop = dialogBackdrop
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = FgColor
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedColor
                                )
                            }
                        }
                        if (headerActions != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                content = headerActions
                            )
                        }
                        LiquidIconOrb(
                            onClick = onDismissRequest,
                            backdrop = null,
                            contentDescription = "关闭弹窗",
                            size = 34.dp,
                            iconTint = Fg2Color
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        content()
                    }

                    if (footer != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = footer
                        )
                    }
                }
            }
        }
    }
}

data class LiquidToastMessage(
    val id: Long,
    val text: String
)

val LocalLiquidToast = staticCompositionLocalOf<(String) -> Unit> { {} }

/**
 * 全局轻量液态玻璃微反馈胶囊，悬浮于页面顶部，1.8 秒自动淡出。
 */
@Composable
fun LiquidFeedbackToast(
    message: LiquidToastMessage?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)
        ) { -it },
        exit = fadeOut(tween(180)) + slideOutVertically { -it },
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 10.dp, start = 20.dp, end = 20.dp)
    ) {
        val current = message ?: return@AnimatedVisibility
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 10.dp,
                    shape = CapsuleShape,
                    ambientColor = Color(0x220F172A),
                    spotColor = Color(0x220F172A)
                )
                .clip(CapsuleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xF5FFFFFF), Color(0xE8EAF5FE))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.96f), CapsuleShape)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = AccentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = current.text,
                color = FgColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
