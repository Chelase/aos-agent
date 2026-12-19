# 技能路由：界面 UI 与工程化架构（建议）

界面/UI 或工程化架构任务可以参考下列技能提升质量；这些是建议工具，不是必须完成的工序。宿主没有相应技能或脚本不可用时，直接按目标手工完成即可，不必卡住。

## 1. 界面与 UI

| 技能 | 负责什么 | 什么时候有帮助 |
|---|---|---|
| `ui-ux-pro-max` | 选型与取数：风格、配色、字体配对、UX 反模式、图表建议 | 需要设计系统或方案时；`--design-system` 出方案，再按 `--domain` / `--stack` 补细节 |
| `frontend-design` | 美学方向与反模板化 | 需要定调、避免"AI 味"通用视觉时 |
| `impeccable` | 工序与质量底线：`shape` 立项、`critique` / `audit` 评审、`polish` / `harden` 交付前 | 全流程可按需选用 |

可以一个都不用，也可以按任务组合使用。常用做法：取候选设计方向 → 定调 → 编码 → 评审/收尾。

### 本项目参考参数

- 技能给出前端栈建议时，本项目原生 UI 对应 `--stack jetpack-compose`。
- 脚本入口：`python .agents/skills/ui-ux-pro-max/scripts/search.py`（本机已验证 Python 3.14 可跑，`jetpack-compose` 库有数据）。
- 已有设计系统：`app/src/main/java/com/aos/agent/ui/theme/`（Color / Type / Dimens）+ `ui/components/`，约束见 `../mechanisms/ui/ui-design-system.md`。延续既有风格时先读这两处；不必另建第二套设计规范。

## 2. 技能上下文的真来源映射

这些技能可能寻找或创建自己的上下文文件，本仓库根目录目前没有 `PRODUCT.md` / `DESIGN.md` / `CONTEXT.md` / `docs/adr/`。需要时优先映射到下列真来源，避免产生冲突的第二套文档：

| 技能想要的 | 本仓库的真来源 |
|---|---|
| PRODUCT.md（产品与用户） | `../mechanisms/core/requirements-analysis.md`、`../docs/unified-ecosystem-vision.md` |
| DESIGN.md（视觉世界） | `../mechanisms/ui/ui-design-system.md`、`app/src/main/java/com/aos/agent/ui/theme/`、`ui/components/` |
| CONTEXT.md（领域词表） | `../mechanisms/` 各文档中的对象与字段命名 |
| ADR（架构决策记录） | 决策写进 `../dev-plans/`，稳定事实写进 `../mechanisms/` |

若技能需要生成报告或中间文件，写到不污染仓库的位置（如系统临时目录）或按任务约定处理即可，不必把"写到仓库根即违规"当硬边界。

## 3. 工程化架构：`improve-codebase-architecture`（可选）

架构层面的调整（模块拆分、接口重划、可测性改造、跨模块链路变更）可以参考该技能的流程；也可以直接按任务目标做。若使用：可按"探索找浅模块 → 候选清单（含 before/after）→ 需要用户选定时再确认 → 设计接口"推进。

架构参考系：**Hermes、OpenClaw、Claude Code、Pi** 等成熟 Agent 工具。

- 架构决策可以说明"参考谁、借什么点"，与 `../mechanisms/core/agent-capabilities.md` 的参考表对齐；没有参考系时说明设计理由即可。
- 参考的是接口形态与工程模式，不复制代码；License 边界见 `../docs/` 调研文档。
- 术语可用 module / interface / implementation / depth / seam / adapter / leverage / locality，也可用团队习惯的说法。

## 4. 车机特有约束（优先于任何技能的美学建议）

1. 驾驶安全优先：座舱界面受 CarUxRestrictions 与分心约束，动效强度、信息密度、可点击尺寸让位于行车中可读可用。技能建议与本项目冲突时，本项目优先。
2. 视觉值优先来自 `ui/theme/` 的 token（见 `../mechanisms/ui/ui-design-system.md`），避免裸色值与硬编码字号。
3. 文案走 Android 资源并支持中英双语，示例文案不直接写进布局代码。
4. 验收优先在接近真实车机的形态下看（AAOS 模拟器尺寸、减少动态效果等）；如果暂时只能在桌面环境验证，说明局限即可。

## 5. 技能不可用时

宿主没有该技能或脚本跑不起来时，直接按任务目标手工完成，不必把技能清单当作阻塞条件；可在交付时说明未使用的原因。

> 更新时间：2026-12-19（由强制工序改为可选建议）
