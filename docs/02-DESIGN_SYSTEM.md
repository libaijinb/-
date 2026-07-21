# LifeOS 设计系统

## 设计方向

视觉关键词为“安静、结构化、可信、可追溯”。界面借用纸张、目录和批注的知识工作语义，不使用拟物阴影、彩色渐变、装饰性大卡片或大面积单色。唯一高识别元素是“证据线”：行动和认知左侧的一条细色轨，表示它有可追溯来源。

## 色彩令牌

| 语义 | Light | 用途 |
|---|---|---|
| `canvas` | `#F5F6F3` | 页面背景 |
| `surface` | `#FFFFFF` | 阅读面与输入面 |
| `ink` | `#202521` | 主文字 |
| `inkSecondary` | `#3F4842` | 正文与图标 |
| `muted` | `#747C76` | 元数据 |
| `rule` | `#D9DED9` | 分隔线与边框 |
| `primary` | `#35684D` | 主操作、已确认状态 |
| `primarySoft` | `#E3EEE7` | 选中背景 |
| `information` | `#526A7C` | 事实、来源、链接 |
| `attention` | `#AD6E2B` | 待确认、截止提醒 |
| `danger` | `#9C4D4A` | 删除与不可逆操作 |

颜色不单独承担状态表达，必须同时配合图标或文字。正文对比度至少 4.5:1，图形与边界至少 3:1。

## 字体

- 页面名称与日期：系统 Serif，`21-28sp / 600`，只用于少量身份信息。
- 标题与正文：系统 Sans Serif，标题 `17sp / 600`，正文 `14-16sp / 400`，行高 `1.45-1.6`。
- 元数据：系统 Sans Serif，`11-12sp / 500`。
- 数字与时间：系统 Monospace 或 tabular figures，防止状态变化导致布局跳动。
- 所有 letter spacing 使用平台默认或 `0sp`；支持系统字体放大，关键内容不以单行截断作为唯一呈现方式。

## 尺寸与节奏

- 基础网格：`4dp`；常用间距：`4 / 8 / 12 / 16 / 24 / 32dp`。
- 手机水平边距：`16dp`；宽屏内容最大宽度 `720dp` 并居中。
- 图标视觉尺寸：`20 / 24dp`；交互热区不小于 `48dp`。
- 普通组件圆角：`6dp`；输入和重点面板：`8dp`；不使用超过 `12dp` 的通用卡片。
- 阴影只用于浮层和 Modal，列表与页面分组依赖留白及分隔线。

## Material 3 映射

- `colorScheme.primary` -> `primary`
- `colorScheme.surface` -> `surface`
- `colorScheme.background` -> `canvas`
- `colorScheme.surfaceVariant` -> `primarySoft` 或中性 inset
- `colorScheme.outline` -> `rule`
- `colorScheme.error` -> `danger`

一级导航使用 `NavigationBar`，顶层页面使用 `TopAppBar`。来源、筛选和编辑使用 `ModalBottomSheet`；确认不可逆删除使用 `AlertDialog`；长列表使用 `LazyColumn`。页面切换采用 Material 默认 150-300ms 动效，减少动态效果开启时移除非必要位移。

## 状态规范

所有异步组件具有 `idle / loading / success / empty / error`。加载超过 300ms 显示稳定尺寸的进度占位；错误必须说明原因和恢复动作。保存、打卡和采纳建议通过 Snackbar 提供可撤销反馈。按钮加载时保持宽高不变并禁用重复点击。

## 自适应与无障碍

- 验证宽度：`320dp / 360dp / 411dp / 600dp / 840dp`。
- 手机使用底部导航；`600dp+` 使用 NavigationRail，知识库可呈现双栏目录与内容；`840dp+` 图谱与详情允许并排。
- 完整支持 edge-to-edge、状态栏、导航手势区和 IME inset。
- 所有图标按钮有内容描述；选中、展开、已完成、待确认状态通过 semantics 宣告。
- 不依赖手势完成关键操作，图谱缩放和平移必须有可见的重置/适配按钮。

