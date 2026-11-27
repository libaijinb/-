package com.example.ui

import androidx.compose.ui.geometry.Offset

/**
 * 纯几何三次贝塞尔连线描述符，供思维导图 Canvas 与单元测试共用，
 * 保证主节点出口锚点与分支入口锚点精确首尾相接、永不断线。
 */
data class CubicConnector(
    val start: Offset,
    val control1: Offset,
    val control2: Offset,
    val end: Offset
)

/**
 * 根据实测布局坐标系中的主节点右侧锚点 [rootRightAnchor] 与分支左侧锚点 [branchLeftAnchor]，
 * 计算平滑 S 型三次贝塞尔曲线控制点：
 * - start 严格等于 rootRightAnchor
 * - end 严格等于 branchLeftAnchor
 * - 水平跨度不足时仍维持最小对称曲率，避免断线或折角
 */
fun computeMindMapConnector(
    rootRightAnchor: Offset,
    branchLeftAnchor: Offset
): CubicConnector {
    val dx = (branchLeftAnchor.x - rootRightAnchor.x).coerceAtLeast(24f)
    val curveOffset = dx * 0.52f
    return CubicConnector(
        start = rootRightAnchor,
        control1 = Offset(rootRightAnchor.x + curveOffset, rootRightAnchor.y),
        control2 = Offset(branchLeftAnchor.x - curveOffset, branchLeftAnchor.y),
        end = branchLeftAnchor
    )
}
