# LifeOS AI 开发接续文档

> 用途：让新的 AI 对话不重新猜需求，直接从当前真实工程继续开发。
>
> 强制要求：开始修改前，必须完整阅读本文件和同目录的
> [`DEVELOPMENT_RULES.md`](./DEVELOPMENT_RULES.md)。后者是产品与交互的不可回归规范。

## 1. 唯一工程与真实性原则

- 唯一有效工作区：`H:\is\lifeios\os`
- Android applicationId：`com.aistudio.lifeos.ktmbyr`
- 不再使用旧目录 `C:\Users\lifei\Desktop\lifeios\os`。
- 当前文件、实际 Gradle 输出、模拟器截图和测试报告才是事实依据。历史对话里的
  “已经完成”“构建成功”“设备已连接”等描述必须重新核验。
- 不要覆盖用户已有修改，不要为了修一个页面重写无关模块。
- 任何完成声明都要附带实际执行的测试、截图和 APK 路径。

## 2. 产品定义

LifeOS 是一个以 Markdown Vault 为长期资产的个人知识、认知与行动系统。核心不是普通待办，
而是把以下内容连接成可追溯的系统：

```text
来源文档 / 书籍 / 每日记录
        ↓
认知 / 原则 / 模型
        ↓
行动 / 习惯 / 今日工作区
        ↓
完成记录 / 每日回顾 / 新的反思
```

所有内容必须能回到原始 Markdown 来源。AI 可以提取、建议和分类，但用户拥有最终决定权。

## 3. 技术栈与构建

- Kotlin
- Jetpack Compose + Material 3
- Room（本地索引和状态缓存）
- Storage Access Framework（外部 Markdown Vault）
- Retrofit / OkHttp / Moshi（AI 接口）
- Robolectric + Roborazzi（本地 UI 与截图测试）
- `compileSdk 36.1`、`targetSdk 36`、`minSdk 24`
- Robolectric 测试使用 SDK 35，避免 SDK 36 运行时要求 Java 21；这不影响应用以 SDK 36 构建。

常用命令：

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat recordRoborazziDebug
.\gradlew.bat assembleDebug
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Debug APK 输出：

```text
H:\is\lifeios\os\app\build\outputs\apk\debug\app-debug.apk
```

## 4. 代码入口

| 领域 | 主要文件 | 职责 |
| --- | --- | --- |
| 应用状态与业务写入 | `app/src/main/java/com/example/ui/LifeOSViewModel.kt` | Vault 刷新、Room 同步、今日状态、AI 调用、Markdown 持久化 |
| 主页面与知识库页面 | `app/src/main/java/com/example/ui/LifeOSWorkspaceScreens.kt` | 今日、知识库、对话、执行/回顾页面及列表卡片 |
| 结构图与关系图 | `app/src/main/java/com/example/ui/KnowledgeMapViews.kt` | XMind 式结构图、Obsidian 式关系图、今日思维导图 |
| Vault 读写 | `app/src/main/java/com/example/data/VaultManager.kt` | 内部/外部 Vault、递归扫描、Markdown 读写 |
| Markdown 树解析 | `app/src/main/java/com/example/data/MarkdownMindMap.kt` | 标题、列表、段落、代码块解析及节点行编辑引用 |
| 人生领域与今日工作区编码 | `app/src/main/java/com/example/data/DomainModels.kt` | 领域注册表、主次领域、今日工作区 Markdown |
| Room 实体 | `app/src/main/java/com/example/data/LifeOSEntity.kt` | 文档、认知、行动、习惯、关系、领域、今日项 |
| AI 分类与提取 | `app/src/main/java/com/example/api/AiApiClient.kt` | 使用当前领域注册表进行多领域分类 |

## 5. Markdown 是主数据源

当前连接的 Markdown Vault 是知识结构图和长期数据的最终来源，Room 不是最终来源。

数据流：

```text
用户或 AI 创建内容
  → 写入 Room 以支持快速状态更新
  → 同步生成/更新 Markdown
  → VaultManager.scanMarkdown() 扫描当前 Vault
  → vaultMarkdownFiles 更新
  → 结构思维导图重新由 Markdown 构建
```

Vault 选择规则：

1. 已连接外部 SAF 文件夹时，外部 Vault 是主 Vault。
2. 未连接时，使用 App 私有目录中的 `files/LifeOSVault`。
3. 不允许静默删除、移动或覆盖用户原 Markdown。
4. Room 中已有内容缺少 Markdown 时，`migrateRoomDataToMarkdown()` 负责补写，而不是让图直接绕过 Markdown 读取 Room。

核心 frontmatter 示例：

```yaml
---
title: "标题"
type: "insight"
primary_domain: "relations"
secondary_domains: ["career", "personal-growth"]
level: "INSIGHT"
source: "来源文档"
created_at: "2026-07-20"
---
```

主要 `type` 映射：

| type | 思维导图分类 |
| --- | --- |
| `insight` | 认知 |
| `action` | 行动 |
| `habit` | 习惯 |
| `review` | 复盘 |
| `document` / `note` / `book` / `capture` | 知识库 |

## 6. 人生领域注册表

人生领域不是硬编码后就不可变的标签。注册表也保存在 Markdown：

```text
99-System/life-domains.md
```

当前默认英文领域：

```text
Programming
Career
Wealth
Emotional
Health
Fitness
Relations
Personal Growth
Uncategorized
```

每个领域包含稳定 `id`、显示名、别名、顺序和启用状态。用户可以新增、改名、调整别名、
排序或停用；AI 后续读取文档时必须使用当前有效注册表分类，不能继续使用旧的固定列表。

每个文档、认知、行动和习惯可以有：

- 一个主要领域 `primary_domain`
- 零到多个次要领域 `secondary_domains`

用户可以修改 AI 给出的主次领域。知识库筛选命中主要或次要领域都应显示；主次之分主要用于
决定结构思维导图的主路径和轻量引用位置。

## 7. 今日与工作区是两级状态

“加入今日”和“加入今日工作区”不是同一状态：

```text
总行动页 / 总习惯页 / 总认知页
          ↓ 用户主动加入
       今日候选
          ↓ 用户再次选择
      当前工作区
          ↓
  首页今日思维导图与重点卡片
```

- 总行动、总习惯、总认知列表都必须提供“加入今日/移出今日”。
- 今日候选可以包含多个行动、习惯和认知。
- 只有用户推入当前工作区的项才进入首页今日思维导图，避免把所有历史内容塞进首页。
- 今日工作区也写入 Markdown：
  `01-Daily/Workspace/YYYY/MM/YYYY-MM-DD.md`。
- Markdown 中 `## 当前工作区` 与 `## 今日候选` 分别保存两种状态。
- 今日判断必须知道：今日候选、当前工作区、行动完成状态、习惯打卡状态和认知内容。
- 行动不允许只显示一个；多个工作区行动应支持紧凑横向浏览。

相关实现：`DailyWorkspaceCodec`、`addToToday()`、`removeFromToday()`、`setInWorkspace()`。

## 8. 结构思维导图的真实构建方式

知识库“结构图”由当前 Vault 的所有 Markdown 构建：

```text
LifeOS
└── 年
    └── 月
        └── 主要人生领域
            └── 认知 / 行动 / 习惯 / 复盘 / 知识库
                └── Markdown 文件
                    └── 标题 / 列表 / 段落 / 代码块
```

构建链路：

1. `VaultManager.scanMarkdown()` 递归扫描 `.md`。
2. `LifeOSViewModel.refreshVaultIndex()` 更新 `vaultMarkdownFiles`。
3. `StructuredMindMapScreen` 调用 `buildLifeDomainMindMap()`。
4. `MarkdownMindMapParser` 解析文件正文层级。
5. `MarkdownNodeEditRef` 把可编辑节点关联回原始 Markdown 行。

年份和月份来自路径，例如 `04-Knowledge/Notes/2026/07/...md`。
主要领域承载完整文件树；次要领域只放同一文件的轻量引用，不能复制或丢失源内容。

## 9. 关系图与结构图不是同一个功能

- 结构图：XMind 式稳定树形结构，用于完整、分层阅读 Markdown。
- 关系图：Obsidian 式自由关系图，用于探索跨内容连接。

关系图数据包括文档、认知、行动、习惯、领域标签、知识关系和手工连接。
五类语义关系为：`来源于 / 支持 / 实践 / 关联 / 反思于`。

关系图已经恢复到用户认可的原始连续力导向运动和标签展开逻辑。后续 AI 不得为了修点击、裁切或
视觉问题而替换其运动模型、默认展开方式或节点语义，除非用户明确要求。

## 10. 当前验证基线（2026-07-20）

- 外部 `os` Vault 已从内部数据同步到约 42 个 Markdown 文件。
- 结构图已验证能显示知识库、行动、认知；有习惯 Markdown 时应显示习惯。
- `Relations → 认知` 已验证可展开多个认知文件卡片。
- 结构图节点已具备点击、展开/收起和可编辑节点写回能力。
- 关系图原始展开与运动模式已恢复。
- 单元测试和 Debug 构建在该基线通过。

可用于回归对比的截图：

```text
artifacts/lifeos-structure-full-data-restored-20260720.png
artifacts/lifeos-structure-types-restored-20260720.png
artifacts/lifeos-structure-cognition-files-restored-20260720.png
artifacts/lifeos-relationship-original-expansion-restored-20260720.png
```

基线 APK：

```text
app/build/outputs/apk/debug/app-debug.apk
SHA-256: 125D5BEE430782DE4A3770E52C7995CAD3729D5AF8D8BF74561F126C5A81090D
```

此处只是交接基线，不代表未来会话可以直接宣称仍然通过；修改后必须重新测试。

## 11. 尚需持续复核的高风险流程

以下能力在代码中已有相应入口或实现，但不能仅凭函数存在就认定用户体验已经完成。新的 AI 应优先
在模拟器上按完整流程复核，并以用户最新反馈为准继续修正：

1. 从总行动、总习惯、总认知列表加入今日，再从今日候选加入工作区，两个状态是否准确回显。
2. 首页今日思维导图是否只显示工作区内容、是否支持多个项目、节点是否可点、下半部分是否可达。
3. 多个行动的横向浏览、认知卡片展开以及今日判断的真实上下文是否完整。
4. 主/次领域编辑后，Markdown、知识库筛选、结构图主路径和次要引用是否同时更新。
5. 结构图逐层展开、叶节点提示、节点编辑写回和长内容完整性是否符合 XMind 体验。
6. 关系图是否保留原始连续运动、标签展开、文档卡片和认知卡片，且没有裁切和点击偏移。
7. 小屏幕、系统字体放大、状态栏、底部手势区和弹窗状态下是否仍无重叠和截断。

不要把这些项目整体重写；先复现具体问题，再做最小范围修复并逐项截图验收。

## 12. 新 AI 开始工作的固定步骤

1. 确认当前目录确实是 `H:\is\lifeios\os`。
2. 完整阅读本文件与 `DEVELOPMENT_RULES.md`。
3. 检查当前文件状态，不依据旧对话猜测编译结果。
4. 先定位需求对应的现有实现，避免重写结构图或关系图核心。
5. 修改前保存或查看相关基线截图。
6. 修改后运行有针对性的测试，再运行完整单元测试和 `assembleDebug`。
7. 在模拟器上安装 APK，实际点击节点、展开卡片、滚动到底部并截图。
8. 最终说明改了什么、保留了什么、测试结果、截图路径和 APK 路径。
