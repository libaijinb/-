# LifeOS UI 重设计方案
## 设计更具艺术感和设计感的界面（保持所有现有功能）

**创建时间**: 2026-07-22  
**设计原则**: 在保持所有现有功能不变的前提下，提升视觉层次、空间感和艺术性

---

## 一、设计方向升级

### 1.1 从"安静纸张"到"流动空间"
**当前状态**：安静、结构化、纸张语义  
**设计升级**：保留专业感，注入更多呼吸感、层次感和动态美学

**核心设计语言**：
- **空间层次**：通过微妙的海拔变化和柔和阴影创造深度
- **流动性**：增加更优雅的过渡动画和自然的交互反馈
- **呼吸感**：放大留白，减少视觉噪音
- **艺术感色彩**：在克制的基础上引入更丰富的色彩语义和渐变

### 1.2 保留的核心约束
✅ 所有现有功能不删减  
✅ 今日候选与工作区的两级状态  
✅ 四种知识库视图（文件/认知/结构图/关系图）  
✅ Markdown 为主数据源  
✅ 人生领域的主次标签系统  
✅ 关系图的连续力导向运动  

---

## 二、视觉系统重构

### 2.1 色彩系统增强

**保留现有色彩令牌，增加艺术性表达**：

```kotlin
// 基础色保持不变
val BgColor = Color(0xFFF5F6F3)           // 画布背景
val SurfaceColor = Color(0xFFFFFFFF)      // 阅读面
val FgColor = Color(0xFF202521)           // 主文字
val AccentColor = Color(0xFF35684D)       // 主操作

// 新增：渐变和艺术性色彩
val AccentGradientStart = Color(0xFF4A8366)   // 翠绿渐变起点
val AccentGradientEnd = Color(0xFF2D5940)     // 深绿渐变终点
val WarmGradientStart = Color(0xFFE8A86C)     // 暖橙渐变起点  
val WarmGradientEnd = Color(0xFFCE7D3A)       // 深橙渐变终点
val CoolGradientStart = Color(0xFF6B9CB5)     // 冷蓝渐变起点
val CoolGradientEnd = Color(0xFF4A6F85)       // 深蓝渐变终点

// 新增：玻璃态和氛围色
val GlassSurface = Color(0xFFFDFDFC)          // 轻微乳白玻璃
val GlassOverlay = Color(0x14000000)          // 微妙阴影叠加
val AmbientGlow = Color(0x0A35684D)           // 环境光晕（极淡绿）
val ElevatedShadow = Color(0x12000000)        // 悬浮阴影

// 新增：情绪化色彩（用于图谱和卡片点缀）
val InspireViolet = Color(0xFF8E7CC3)         // 灵感紫
val EnergyAmber = Color(0xFFFFB74D)           // 能量琥珀
val CalmCyan = Color(0xFF4DD0E1)              // 平静青
val GrowthLime = Color(0xFF9CCC65)            // 成长青柠
```

**应用策略**：
- **主要卡片**：白色表面 + 微妙阴影（不使用 neumorphic）
- **强调元素**：使用柔和渐变（今日工作区、行动卡片、重要按钮）
- **图谱节点**：根据认知层级使用情绪化色彩
- **背景氛围**：在关键区域添加极淡的环境光晕
