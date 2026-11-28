# LifeOS Mentor 开发规范与多技能自动工作流（AGENTS.md）

本文件为 **LifeOS Mentor**（Android 原生 Kotlin + Jetpack Compose 液态玻璃架构）的项目级强制规则。每次在本仓库开启新任务，Agent 必须主动按以下规范与 **4 阶段闭环** 自动调用对应 Skills 与工具，禁止跳过规格、禁止只改表面样式不修内部逻辑、禁止无独立审查直接宣布完成。

---

## 核心总则：先寻优复用，严禁重复造轮子，积极善用并扩展开发工具链

1. **动手前先找成熟方案（拒绝重复造轮子）**：凡开发新模块、重构 UI 组件/动画、搭建图谱/渲染引擎或攻克技术难点前，**必须先调研搜索**开源生态、官方 Jetpack/Android 库、GitHub 高星成熟组件与业界最佳实践，优先引入、下载和复用已验证的高质量方案，禁止闭门造车手写简陋替代品。
2. **积极善用并主动扩展工具链**：全流程积极主动调用已安装的 Skills、MCP 服务器与插件（设计/生图/工程/审查/真机测试）；若当前工具链无法达到商用级最优效果，应主动激活 `find-skills`（通过 `npx skills find` / `npx skills add <pkg> -g -y` 检索并接入 `skills.sh` 开放技能生态），或借助 `search_marketplace`、GitHub 与 Web 搜索寻找并补充更强的 Skill、MCP 工具、插件或原型设计工具，放手采用能把产品做到最好的更优方案。

---

## 阶段一：双路径视觉原型对比（大改 UI / 新增核心页面时强制执行）

在修改核心界面布局、重塑视觉风格或新增核心功能页面前，**必须先出高保真视觉方案并对比选型，再编写 Compose 代码**：

1. **路径 A — Google Stitch 原型路径**：
   - 前置检查：若当前会话已配置并连接 `stitch` MCP 工具，优先激活 `enhance-prompt`（优化设计提示词）→ `manage-design-system`（对齐配色/圆角/字体 Token）→ `generate-design`（生成页面高保真原型）→ `extract-design-md` / `design-md`（沉淀 `DESIGN.md`）→ `taste-design`（打磨排版与呼吸感）。
   - 若尚未连接 `stitch` MCP，跳过远程 Stitch 调用并明确提示用户补充 `STITCH_API_KEY`，同时继续完成路径 B，不阻塞开发。
2. **路径 B — Gemini 原生生图 + 本地 UI 设计体系路径**：
   - 激活 `impeccable`、`design-system`、`ui-ux-pro-max`（若做高保真 HTML 交互预览则加用 `huashu-design`），结合 `gemini-api-cli` / `gemini-api-dev`（或内置 `image-generator`）生成核心页面/组件的高保真视觉参考图与浅色液态玻璃 Token 方案。
3. **对比与定稿**：
   - 若路径 A 与路径 B 均可用，生成两套方案后放在一起做视觉层级、触控便利性、信息密度与商业成熟度对比，选出最优设计（或融合优点）后再落地 Kotlin Compose 代码。

---

## 阶段二：工程化规格、实现与测试驱动

严格遵循工程化 Skills 流程，杜绝“盲改代码 + 只顾表面好看”：

1. **立规格与拆任务**：中大型改动（多文件/核心交互/数据流变更）先读取 `spec-driven-development` 与 `planning-and-task-breakdown`，明确用户操作路径、状态流转、中文化文案、边界条件（空状态/超长标题/禁用态对比度/横竖或短屏滚动）和验证标准。
2. **渐进式开发**：遵循 `incremental-implementation` 按模块小步落地；修改 UI 时同步检查交互闭环（点击反馈、Loading/Error 状态、Toast 微反馈、数据库持久化与刷新联动），确保“表里如一”。
3. **测试与静态自检**：遵循 `test-driven-development` 与 `code-review-and-quality`，新逻辑、状态映射与交互控件必须补齐或更新 `app/src/test/` 单元测试 / Robolectric Compose UI 测试；遇到疑难问题遵循 `debugging-and-error-recovery` 先定位根因再修补。
4. **Gemini 接口改造**：凡涉及修改项目内 Gemini SDK 调用、Prompt 结构化输出或模型升级，必须先调用 `gemini-api-dev` / `gemini-api-docs` 确认当前最新写法，禁止使用废弃接口。

---

## 阶段三：大象-金鱼零包袱独立审查（Elephant-Goldfish Model）

**核心铁律：写完代码的大象 Agent 不允许只靠自己宣布“UI 没毛病、功能全好了”。**

1. **轻量或完整审查选择**：
   - 中大型设计重构、全模块上线或发版前：启用 `egm-draft` → `egm-review`（或 `egm-review-loop`）→ `egm-resolve` 完整流程（完整使用 `~/.gemini/config/plugins/egm/` 下审查角色与标准）。
   - 日常单点功能/界面改动：启用 `egm-lite` 快速完成「大象起草 → 金鱼挑刺 → 修复闭环」。
2. **金鱼子 Agent 隔离规范**：
   - 通过 `invoke_subagent` 启动**不带历史对话上下文的独立子 Agent（金鱼视角）**，仅向其传入：变更清单、关键源代码片段及最新模拟器真机截图路径（要求其用 `read_file` 逐图审视）。
   - 金鱼审查重点必查清单：
     - **视觉与风格统一**：是否残留老旧 Material `AlertDialog`/`RadioButton`/`Checkbox`、硬边直角块、双层套娃按钮、弹窗透传底字、禁用态文字模糊；
     - **中文产品化与文案**：是否存在遗漏未汉化的英文领域 ID/占位符/调试文本，超长文本是否错位截断或挤压按钮；
     - **操作习惯与功能闭环**：常用高频操作是否顺手（如 `+ 新建` 入口、一键返回、编辑后即时刷新反馈），是否存在“点了没反应”或空数据崩溃。
   - 金鱼指出的问题必须实际修复后再次复审，直到无阻塞级 UI 与逻辑缺陷。

---

## 阶段四：真机闭环交付闸门（`shipping-and-launch`）

遵循 `shipping-and-launch`，必须全部满足以下条件才可提交或向用户汇报完成：

1. **单元测试与构建全绿**：在项目根目录执行 `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` 必须成功，且统计 `app/build/test-results/testDebugUnitTest/TEST-*.xml` 全量 `Failures=0`、`Errors=0`、`Skipped=0`。
2. **雷电模拟器真机实测通过**：使用 `android-cli` / ADB 将最新 `app-debug.apk` 安装到模拟器实机运行，遍历核心 Tab、二级页、弹窗与交互动作，检查 `adb logcat` 中 `AndroidRuntime:E` 为空，并**亲自通过 `read_file` 逐张核查实际渲染截图**。
3. **安全与分支规范**：严禁提交任何硬编码 API Key（提交前执行扫描确认 0 命中）；严禁未授权覆盖 `main` / `classic-ui` / `neumorphism-ui` 等其他对比分支。
