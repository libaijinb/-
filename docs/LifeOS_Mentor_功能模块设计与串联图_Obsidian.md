---
title: LifeOS Mentor v1.1 功能模块设计文档与全局串联图
version: 1.1.0
architecture: Ice-Mist Liquid Glass + L1/L2 Async SSE AI Engine + Obsidian Bi-Directional Vault
tags:
  - lifeos
  - architecture
  - mermaid
  - obsidian
updated: 2026-11-29
---

# LifeOS Mentor v1.1 功能模块设计文档与全局串联图（Obsidian 原生兼容版）

> [!tip] Obsidian 渲染说明
> 本文档中的所有 `mermaid` 代码块均已针对 **Obsidian 内置 Mermaid 渲染器** 做了严格语法转义（所有含中文括号、斜杠、冒号的节点标签均加双引号 `"..."`，不使用 HTML 标签与非标实验语法），可直接放入任何 Obsidian 仓库（Vault）零报错渲染。

---

## 一、全局四大核心模块与数据串联总览图

LifeOS Mentor 围绕 **「输入（Capture）→ 内化（Internalize）→ 践行（Execute）→ 复盘（Reflect）」** 的知行合一闭环设计，由 **四大主工作台**、**三大横切底座（快速捕捉、后台异步 SSE AI 引擎、Obsidian 双向 Vault 存储）** 串联而成：

```mermaid
flowchart TB
    subgraph Capture ["00 · 全局快速捕捉与多源导入 (Input Layer)"]
        FAB["右下角 + 快速捕捉球"]
        FlashNote["闪念胶囊 (00-Inbox)"]
        FileImport["文档导入 (PDF / DOCX / TXT / MD)"]
        FAB --> FlashNote
        FAB --> FileImport
    end

    subgraph Library ["01 · 知识库工作台 (Knowledge & Second Brain)"]
        DocList["文件库 (知识笔记 + 收件箱)"]
        DocReader["文档阅读器 (三栏：导读 / 提炼 / 原文)"]
        StudyMap["导图助学与复习页 (Markmap 导图 + 沉浸复习 HTML)"]
        InsightCards["认知卡片库 (事实 / 洞见 / 原则 / 模型)"]
        ActionGuide["知行合一行动指南 (场景 + ASCII 流程图 + 步骤)"]
        StructGraph["Markdown 结构导图 (Vault 树状 / 放射图)"]
        ConceptGraph["知识关系图谱 (双链 + 跨领域力导向图)"]

        DocList --> DocReader
        DocReader -->|"秒开确定性结构 + 后台 AI 深化"| StudyMap
        DocReader -->|"AI 结构化拆解"| InsightCards
        InsightCards -->|"L1 后台异步 + L2 SSE 流式生成"| ActionGuide
        DocList --> StructGraph
        InsightCards --> ConceptGraph
    end

    subgraph Coach ["02 · AI 导师对话工作台 (Socratic Mentor)"]
        ContextInjector["全量上下文注入器 (当前文档 + 导图 + 认知 + 待办)"]
        CoachChat["苏格拉底式追问与实操测验"]
        RecommendCard["推荐认知卡片 (recommend_card)"]
        RecommendTask["推荐督导行动 (recommend_task)"]

        DocReader -->|"一键带入上下文"| ContextInjector
        ContextInjector --> CoachChat
        CoachChat -->|"用户点击采纳"| RecommendCard
        CoachChat -->|"用户点击采纳"| RecommendTask
    end

    subgraph Today ["03 · 今日工作台 (Daily Focus Workspace)"]
        TodayProgress["今日推进环 + AI 每日简评"]
        TodayActions["今日首要行动 (Top Priority Tasks)"]
        TodayHabits["微习惯今日打卡"]
        TodayInsights["今日认知提醒 + 待选队列"]
        TodayMindMap["今日全局焦点思维导图"]

        TodayProgress --- TodayActions
        TodayProgress --- TodayHabits
        TodayProgress --- TodayInsights
        TodayProgress --> TodayMindMap
    end

    subgraph Execute ["04 · 执行与复盘工作台 (Action, Habit & Review)"]
        ActionLib["行动库 (全部 / 待办 / 已完成 / 逾期)"]
        HabitLib["习惯库 (微习惯培养 + 连续打卡统计)"]
        LongPressSheet["iOS 液态玻璃长按菜单 (今日联动 / 领域 / 完成 / 彻底删除)"]
        DailyReview["每日回顾与督导打卡 (AI 复盘点评)"]

        ActionLib --> LongPressSheet
        HabitLib --> LongPressSheet
        ActionLib --> DailyReview
        HabitLib --> DailyReview
    end

    subgraph Storage ["05 · 双引擎持久化底座 (Room DB <-> Obsidian Vault)"]
        RoomDB[("Room SQLite 数据库")]
        ObsidianVault[("Obsidian 本地 Markdown 仓库")]
        AiCenter[["L1 后台异步任务中心 + L2 SSE 流式 AI 网关"]]
    end

    %% 跨模块核心串联流向
    FlashNote -->|"AI 提炼升级"| DocList
    FileImport -->|"自动拆解认知与行动"| DocList
    FileImport -->|"自动生成练习任务"| ActionLib
    RecommendCard -->|"写入第二大脑"| InsightCards
    RecommendTask -->|"写入行动库"| ActionLib
    ActionGuide -->|"转化为微习惯 / 行动"| HabitLib
    InsightCards <-->|"+ 加入今日 / 已在今日"| TodayInsights
    ActionLib <-->|"+ 加入今日 / 已在今日"| TodayActions
    HabitLib <-->|"+ 加入今日 / 已在今日"| TodayHabits
    DailyReview -->|"沉淀新认知"| InsightCards

    %% 底座连接
    Library <--> RoomDB
    Coach <--> RoomDB
    Today <--> RoomDB
    Execute <--> RoomDB
    RoomDB <-->|"双向同步 & 事务清理"| ObsidianVault
    AiCenter -.->|"非阻塞顶部玻璃胶囊 + 完成 Toast"| Library
    AiCenter -.-> Coach
    AiCenter -.-> Today
    AiCenter -.-> Execute
```

---

## 二、各核心功能模块职责与设计规范

### 1. 今日工作台（`TodayWorkspaceScreen`）
- **核心定位**：每天早上打开 App 的第一落点，聚焦「今天只做最重要的 3 件事 + 1 条认知刻意练习」。
- **关键子模块**：
  - **今日推进总览卡**：展示今日完成率圆环、状态标语及 **「AI 简评」**（结合今日任务、习惯与认知给出针对性行动建议）。
  - **今日首要行动 / 微习惯打卡 / 今日认知提醒**：由 `daily_workspace_items` 表驱动，与「知识库」「执行页」的 `+ 加入今日` / `已在今日` 胶囊按钮实时双向联动。
  - **今日焦点导图（`TodayFocusMindMapSheet`）**：右上角一键展开今日行动、习惯、认知与人生领域的放射状/树状思维导图。

### 2. 知识库工作台（`KnowledgeLibraryScreen` & `DocumentReaderScreen` & `StudyLearningScreen`）
- **核心定位**：本地优先（Local-First）的第二大脑，把外部死文档转化为可检索、可关联、可践行的活认知。
- **四大视图子标签**：
  1. **文件（Files）**：区分「收件箱（闪念胶囊）」与「知识笔记（正式 Markdown 文档）」。点开进入三栏式 **文档阅读器（导读 / 提炼 / 原文）**。
  2. **导图助学与复习页（Study & Review）**：
     - 采用 **「第一阶段本地确定性结构引擎秒开（< 0.5s 100% 锚点覆盖）+ 第二阶段按需后台异步 AI 深化」** 架构。
     - 内置离线 **Markmap 交互式思维导图** 与 **高对比杂志级沉浸复习页面**，点击底栏「导图助学」直达思维导图（`tab = 0`），点击「复习」直达沉浸复习页（`tab = 1`）。
  3. **认知（Insights）**：按四级认知阶梯（`事实 FACT` → `洞见 INSIGHT` → `原则 PRINCIPLE` → `模型 MODEL`）与九大人生领域管理认知卡片；详情弹窗支持 **后台异步 + L2 SSE 流式生成/微调「知行合一行动指南」**（含触发场景、ASCII 符号化流程图、分步动作与防坑口诀）。
  4. **结构图（Structure Map）与关系图（Concept Map）**：分别展示 Obsidian 目录层级树与跨文档/认知/行动的知识图谱双链网络。

### 3. AI 导师对话工作台（`FocusedCoachScreen`）
- **核心定位**：读取你全部笔记、导图、认知卡片与待办执行状态的「全知型苏格拉底私人教练」。
- **关键机制**：
  - **全量环境上下文注入**：对话时自动挂载当前研读文档全文、导图助学 Markdown、已确认原则卡片与当前待办任务。
  - **结构化工具块主动捕获**：AI 回答中可内嵌 `<recommend_card>` 与 `<recommend_task>`，界面自动解析渲染为液态玻璃采纳卡片，用户一键即可收入「认知库」或「行动库」。

### 4. 执行与复盘工作台（`ReviewWorkspaceScreen`）
- **核心定位**：把认知转化为肌肉记忆的督导闭环。
- **三大子模块**：
  1. **行动库（Actions）**：支持按「全部 / 待办 / 已完成 / 逾期」筛选，支持一键 `+ 加入今日`（立即切换为 `SignalBlue` 蔚蓝高亮态）。
  2. **习惯库（Habits）**：微习惯追踪与打卡计数，支持从认知卡片直接衍生微习惯。
  3. **长按液态玻璃操作菜单与原子级彻底删除**：长按任意行动或习惯卡片触发触觉反馈并弹出 `LiquidBottomSheet`（加入/移出今日、编辑所属领域、完成/打卡、红色「彻底删除」），删除时通过 Room 事务同步清理主表、`daily_workspace_items`、`knowledge_links`、`habit_check_ins` 及 Obsidian Vault 下的 `.md` 文件与工作区引用。

---

## 三、「知行合一」全链路业务时序图（Obsidian Mermaid）

```mermaid
sequenceDiagram
    autonumber
    actor User as "用户"
    participant UI as "液态玻璃 UI 层 (Compose)"
    participant VM as "LifeOSViewModel (后台任务中心)"
    participant Engine as "本地确定性解析引擎"
    participant AI as "AiApiClient (SSE 流式 + 退避重试)"
    participant Store as "Room DB & Obsidian Vault"

    rect rgb(235, 245, 255)
        Note over User,Store: 阶段 1：资料导入与秒开「导图助学 / 复习」
        User->>UI: 导入 PDF / DOCX / Markdown 或点击「导图助学 / 复习」
        UI->>VM: generateStudyArtifact(doc, forceAiEnhancement = false)
        VM->>Engine: DocumentParser.parseBytes + StudyMindMapGenerator
        Engine-->>VM: < 0.5s 生成 100% 覆盖率 Markdown 与复习 HTML
        VM->>Store: 写入 04-Knowledge/Mindmaps/*.md & *.html + Room
        VM-->>UI: 立即渲染 Markmap 思维导图 / 沉浸复习页 (零闪烁)
    end

    rect rgb(236, 253, 245)
        Note over User,Store: 阶段 2：认知卡片「知行合一行动指南」后台异步 + SSE 流式生成
        User->>UI: 点开认知卡片 -> 点击「生成知行合一行动指南」
        UI->>VM: generateInsightActionGuideAsync(insightId)
        VM->>UI: 注册 aiJobs[RUNNING]，顶部浮现「后台处理：生成知行合一指南」
        User->>UI: 随时关闭弹窗或切换到「今日 / 执行」页 (任务不中断)
        VM->>AI: streamCompletion(stream = true, readTimeout = 120s)
        loop SSE 逐块流式推送 (65ms 节流)
            AI-->>VM: onPartial(accumulatedMarkdown)
            VM-->>UI: 更新 partialText (若弹窗打开则实时流式渲染)
        end
        AI-->>VM: 返回完整 Markdown 指南 (场景 + ASCII 流程图 + 步骤)
        VM->>Store: 校验卡片仍存在 -> 更新 Room & 写入 Obsidian 01-Insights/*.md
        VM-->>UI: 发送 aiJobEvents -> 顶部弹出完成 Toast
    end

    rect rgb(254, 249, 235)
        Note over User,Store: 阶段 3：加入今日工作台与长按管理闭环
        User->>UI: 在认知/行动/习惯卡片点击「+ 加入今日」
        UI->>VM: toggleTodayWorkspaceItem(type, id)
        VM->>Store: 更新 daily_workspace_items & 同步 05-Daily/*.md
        VM-->>UI: 按钮单帧即时重绘为蔚蓝色「已在今日」
    end
```

---

## 四、后台异步 AI 任务中心状态机图（Obsidian Mermaid）

```mermaid
stateDiagram-v2
    [*] --> Idle: "初始空闲态"

    Idle --> Running: "触发后台 AI 任务 (按 jobKey 防重入)"

    state Running {
        [*] --> Connecting: "发起请求 (OkHttp 120s 超时)"
        Connecting --> Streaming: "SSE stream=true 首字节到达 (<1s)"
        Streaming --> Streaming: "parseSseChunkText 65ms 节流更新 partialText"
        Connecting --> BackoffRetry: "遇到 429 / 500 / 502 / 503 / 504 或首次超时"
        BackoffRetry --> Connecting: "指数退避 (900ms -> 2000ms) 自动重试"
        Connecting --> FallbackCompletion: "网关不支持 SSE，平滑回退非流式 getCompletion"
    }

    Running --> EntityCheck: "生成完成"
    EntityCheck --> Discarded: "原卡片已被用户删除 (防幽灵文件复活)"
    EntityCheck --> Persisted: "卡片存在，写入 Room & Obsidian Vault"

    Persisted --> Success: "更新状态为 SUCCESS 并弹出全局 Toast"
    Running --> Error: "400 / 401 / 403 或重试耗尽 -> 转中文可读诊断提示"

    Discarded --> [*]
    Success --> [*]
    Error --> Idle: "用户点击重新生成"
```

---

## 五、Room 数据库与 Obsidian 本地 Vault 双向映射关系图（Obsidian Mermaid）

```mermaid
erDiagram
    LIFE_DOMAIN ||--o{ DOCUMENT : "primaryDomainId"
    LIFE_DOMAIN ||--o{ INSIGHT : "primaryDomainId"
    LIFE_DOMAIN ||--o{ LEARNING_TASK : "primaryDomainId"
    LIFE_DOMAIN ||--o{ HABIT : "primaryDomainId"

    DOCUMENT ||--o{ INSIGHT : "提炼 (documentId)"
    DOCUMENT ||--o{ LEARNING_TASK : "拆解 (linkedDocId)"
    DOCUMENT ||--o| STUDY_ARTIFACT : "导图助学 (sourceDocumentId)"
    DOCUMENT ||--o{ COACHING_MESSAGE : "导师对话 (documentId)"

    INSIGHT ||--o{ HABIT : "衍生微习惯 (sourceInsightId)"

    DAILY_WORKSPACE_ITEM }o--|| INSIGHT : "entityType=insight"
    DAILY_WORKSPACE_ITEM }o--|| LEARNING_TASK : "entityType=action"
    DAILY_WORKSPACE_ITEM }o--|| HABIT : "entityType=habit"

    HABIT ||--o{ HABIT_CHECK_IN : "打卡记录 (habitId)"
    KNOWLEDGE_LINK }o--|| DOCUMENT : "双向图谱边"
    KNOWLEDGE_LINK }o--|| INSIGHT : "双向图谱边"

    DOCUMENT {
        int id PK
        string title "文档标题"
        string mdPath "00-Inbox 或 04-Knowledge/*.md"
        string sourceAttachmentPath "原始附件路径"
        boolean isFlashNote "是否为闪念胶囊"
    }

    INSIGHT {
        int id PK
        int documentId FK
        string cognitiveLevel "FACT / INSIGHT / PRINCIPLE / MODEL"
        string aiActionGuide "知行合一行动指南 Markdown"
        string mdPath "01-Insights/*.md"
    }

    STUDY_ARTIFACT {
        int sourceDocumentId PK
        string mindmapMarkdownPath "04-Knowledge/Mindmaps/*-study.md"
        string reviewHtmlPath "04-Knowledge/Mindmaps/*-study.html"
        string status "ready / error"
        int coveragePercent "原文锚点覆盖率"
    }

    LEARNING_TASK {
        int id PK
        string title "行动名称"
        string dueDate "截止日期 yyyy-MM-dd"
        boolean isCompleted "完成状态"
        string mdPath "02-Actions/*.md"
    }

    HABIT {
        int id PK
        string title "习惯名称"
        string frequency "daily / weekly"
        int streak "连续打卡次数"
        string mdPath "03-Habits/*.md"
    }

    DAILY_WORKSPACE_ITEM {
        int id PK
        string date "yyyy-MM-dd (05-Daily/*.md)"
        string entityType "action / habit / insight"
        int entityId "关联实体 ID"
    }
```

---

## 六、Obsidian 目录结构对照表（Vault 物理目录 ↔ App 模块）

| Obsidian Vault 目录 | 对应 App 功能模块 | 对应 Room 表 | 同步与删除机制 |
| :--- | :--- | :--- | :--- |
| `00-Inbox/` | 快速捕捉 · 闪念胶囊 & 原始附件 | `documents (isFlashNote=1)` | 提炼后自动迁入 `04-Knowledge/` |
| `01-Insights/` | 知识库 · 认知卡片（含知行合一指南） | `insights` | 生成/微调指南后实时覆写 YAML + Markdown 正文 |
| `02-Actions/` | 执行 · 行动库 | `learning_tasks` | 长按彻底删除时事务级联动清理 `.md` 与工作区引用 |
| `03-Habits/` | 执行 · 习惯库 | `habits` + `habit_check_ins` | 打卡与长按彻底删除实时同步 `.md` |
| `04-Knowledge/` | 知识库 · 正式笔记 & `Mindmaps/` 导图助学产物 | `documents` + `study_artifacts` | 同时保存 `*-study.md`（可被 Obsidian Markmap 插件直接打开）与 `*-study.html` |
| `05-Daily/` | 今日工作台 & 每日复盘记录 | `daily_workspace_items` + `daily_check_ins` | 点击 `+ 加入今日` 或移出时即时重写当日工作台 Markdown |
