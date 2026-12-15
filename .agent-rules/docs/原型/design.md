---
name: AOS-Agent v11
description: 原生车载 Agent 的窑瓷蓝白现代座舱
colors:
  primary-light: "#1638A8"
  primary-dark: "#8AB4FF"
  on-primary-light: "#FFFFFF"
  on-primary-dark: "#06102A"
  background-light: "#F5F7FB"
  background-dark: "#060B16"
  surface-light: "#FFFFFF"
  surface-dark: "#0C152B"
  container-light: "#E8EEF9"
  container-dark: "#13203A"
  container-high-light: "#F0F4FC"
  container-high-dark: "#162544"
  rail-light: "#FFFFFF"
  rail-dark: "#0A1328"
  on-surface-light: "#0C152B"
  on-surface-dark: "#F1F5FD"
  on-surface-variant-light: "#3E4F6B"
  on-surface-variant-dark: "#A9BCD8"
  tertiary-text-light: "#8A9AB5"
  tertiary-text-dark: "#64748F"
  selected-light: "#D3DFF7"
  selected-dark: "#1A2C55"
  on-selected-light: "#0A1C44"
  on-selected-dark: "#D6E4FF"
  outline-light: "#B9C9E6"
  outline-dark: "#2C3E64"
  outline-subtle-light: "#DDE6F5"
  outline-subtle-dark: "#1A2742"
  success-light: "#166534"
  success-dark: "#4ADE80"
  warning-light: "#92400E"
  warning-dark: "#FFB84D"
  error-light: "#B91C1C"
  error-dark: "#FF8A80"
  success-surface-light: "#DFF2E3"
  success-surface-dark: "#0A3320"
  warning-surface-light: "#FFFFEDC2"
  warning-surface-dark: "#422E06"
  error-surface-light: "#FFFFE0DC"
  error-surface-dark: "#4A130E"
  terminal-background: "#04070E"
  terminal-foreground: "#C9DCFF"
typography:
  display:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "40sp"
    fontWeight: 700
    lineHeight: "48sp"
    letterSpacing: "-0.01em"
  headline:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "28sp"
    fontWeight: 700
    lineHeight: "36sp"
  title:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "20sp"
    fontWeight: 500
    lineHeight: "28sp"
  body:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "20sp"
    fontWeight: 400
    lineHeight: "30sp"
  supporting:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "17sp"
    fontWeight: 400
    lineHeight: "25sp"
  label:
    fontFamily: "Android sans-serif with system CJK fallback"
    fontSize: "19sp"
    fontWeight: 600
    lineHeight: "27sp"
  data:
    fontFamily: "Android monospace"
    fontSize: "18sp"
    fontWeight: 400
    lineHeight: "26sp"
  metric:
    fontFamily: "Android monospace"
    fontSize: "30sp"
    fontWeight: 700
    lineHeight: "36sp"
  terminal:
    fontFamily: "Android monospace"
    fontSize: "22sp"
    fontWeight: 400
    lineHeight: "32sp"
rounded:
  card: "16dp"
  control: "10dp"
  mast: "20dp"
  mast-item: "14dp"
spacing:
  xxs: "2dp"
  xs: "4dp"
  sm: "8dp"
  md: "16dp"
  lg: "24dp"
  xl: "32dp"
  xxl: "48dp"
components:
  button-primary:
    backgroundColor: "{colors.primary-light}"
    textColor: "{colors.on-primary-light}"
    typography: "{typography.label}"
    rounded: "{rounded.control}"
    padding: "32dp 16dp"
    height: "min 72dp"
  button-secondary:
    textColor: "{colors.primary-light}"
    typography: "{typography.label}"
    rounded: "{rounded.control}"
    padding: "24dp 16dp"
    height: "min 72dp"
  card:
    backgroundColor: "{colors.surface-light}"
    rounded: "{rounded.card}"
    padding: "20dp"
  status:
    rounded: "999dp"
    padding: "0dp 12dp"
    height: "min 36dp"
  navigation:
    width: "100dp"
    compact-width: "88dp"
    height: "min 72dp per item"
  input:
    height: "min 72dp"
---

# AOS-Agent v11 原生视觉规范

## Overview

**Creative North Star: "窑瓷蓝白现代座舱"**

界面帮助驾驶者和调试者快速读懂真实设备状态、发起对话与使用本地能力；功能和数字以实现为准。全局产品事实见 `../../mechanisms/requirements-analysis.md` 和 `../unified-ecosystem-vision.md`。

本规范从已实现的 `ui/theme/`、共享组件和页面提取。Android 系统字体保留完整中文回退；不套用网页的展示字体要求。主题沿用手动持久化、日间默认，没有自动夜间策略。

**Key Characteristics:**

- 常驻瓷轨导航，七个目的地共用装配点。
- 瓷釉日间为主脸、墨蓝夜间，平面表面、宽松触控和清晰文字层级。
- 状态文字与语义色并用，缺失能力保留原因。

## Colors

窑变钴蓝单强调：日间 `#1638A8`、夜间 `#8AB4FF`，不做大面积渐变。背景和承载面以冷蓝灰递进；完整数值见 frontmatter，来源为 `Color.kt` 与 `Theme.kt`。

### Primary

日间钴蓝用于主要操作、用户消息和选中状态；夜间浅蓝承担相同角色，前景随主题成对切换。

### Neutral

背景、卡片、容器和较高容器形成低反差层次；主文本、次级文本和辅助文本分别承担结果、说明及弱信息。导航轨独立表面：日间瓷白、夜间墨蓝。终端两主题都保持深底浅字。

### Semantic states

成功、警告、错误都有各自的前景及柔和状态底；同一状态必须有文字，不能只靠颜色理解。页面从 MaterialTheme/AOSTheme 取色。

**The Truth Rule.** 原型中的数字只说明排版；显示真实采集结果和缺失原因，不补造车辆或会话数据。

## Typography

显示和正文使用 Android sans-serif 与系统 CJK 回退；测量数据和终端使用 Android monospace。字号为 sp，支持系统字体缩放；长度和间距为 dp，不能把截图像素当原生单位。

车机 792px 高下 display 只到 40sp、headline 到 28sp，保证双语不断尾。frontmatter 记录跨页面常用层级；不要为新页面复制一套样式。

## Layout

共享导航轨常规宽度（100dp），根可用宽度小于（1150dp）时变为（88dp）。页面通常使用安全内边距（24dp）；卡片内部留白（20dp），节奏来自 spacing。

设置、工程师和对话摘要按页面可用宽度及字体比例自适应：至少（1150dp）且 fontScale 不超过（1.2）才用宽屏结构；双栏各自滚动，否则纵向滚动。主按钮和输入至少（72dp），行驶返回至少（88dp）。

## Elevation & Depth

卡片没有阴影，用背景、表面和容器层次区分区域。细分隔线用于数据行和导航边界。状态灯的小范围色晕属于状态标记，不是卡片投影。

**The Flat Surface Rule.** 共用卡片保持平面表面；层级来自色调和留白。

## Shapes

卡片 16dp 瓷边圆角；按钮和状态徽章更紧（10dp / 全圆角胶囊），均复用 token。App 标志保留第一版环形灯组与上方感知弧线的布局，蓝底白色；启动图标背景为 `#1638A8`，弧线与全部灯点均为 `#FFFFFF`，应用内同源图形随主题 primary 着色。源文件与精确尺寸见 `../../../artwork/README.md`。

## Components

- **导航与标题**：`AOSAppShell` 提供七目的地瓷轨、系统 Back 和选中指示；`AOSPageHeader` 统一页面标题与真实操作。
- **卡片和数据**：`AOSCard`、`AOSMetricCard`、`AOSDataRow`、`AOSSectionHeader` 共享表面、层级和排版。
- **按钮与输入**：主操作使用主题实底，次操作使用描边；输入保留 Material 焦点和禁用语义，附近解释缺失原因。
- **状态**：柔和底色徽章和状态圆点均配合文字；徽章本身不是触控目标。
- **对话**：用户蓝色、助手表面色；普通气泡随内容扩张且至多占（70%）宽度，工具轨迹至多（94%）。空、忙和阻断态有可读说明；摘要显示真实消息、调用、Skill 和 MCP 工具数。
- **驾驶遮罩**：覆盖整个外壳；底页从无障碍树隐藏并拦截手势，保留语音状态、麦克风和返回首页。
- **生命周期**：ChatConsole 在导航切换时保持组合；可保存页面状态和未发送输入由 SaveableStateHolder 保留。设置草稿只在当前根组合内存保留，密钥不进 saved bundle；不承诺对话跨 Activity 重建恢复。终端 ViewModel 和 PTY 生命周期沿用原机制。

## Do's and Don'ts

### Do:

- **Do** 从 theme token 与共享组件创建新页面。
- **Do** 成对维护中文英文、双主题与真实能力禁用原因。
- **Do** 在 AAOS 模拟器检查窄横屏、大字体、关闭动画和行驶遮罩。

### Don't:

- **Don't** 复制原型车辆示例或估算会话 token 用量。
- **Don't** 把导航状态保留写成 Activity 重建后的会话持久化。
- **Don't** 为设置草稿另建密钥持久化副本或 saved-state 字段。

> 提取日期：2026-11-16。v11 窑瓷蓝白：瓷釉日间为主脸，墨蓝夜间；单钴蓝强调，无大面积渐变。旧 v6 七页原型与 phase2-5 计划已归档，不再作为依据。
