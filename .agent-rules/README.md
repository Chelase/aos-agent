# aos-agent Agent 规则统筹

> 本规则链路由 `project-rule-chain-init` 技能初始化生成。
>
> - **技能仓库**：https://github.com/Chelase/skills
> - **作者**：Chelase
> - **技能版本**：1.4.0
> - **初始化时间**：2026-06-27
> - **最近更新**：2026-12-16（补齐 `skills/` 层、`skill-capture` 规则与索引约定）

## 1. 目的

`.agent-rules/` 是本项目的 Agent 规则统筹、机制梳理、开发计划索引、跨会话接力与项目技能沉淀目录。

以下文件都是桥接入口，不是独立规则库：

- `AGENTS.md`（默认生成，覆盖 Codex / 通用 Agent）
- `CLAUDE.md`（默认生成，覆盖 Claude Code）
- 其他 Agent 宿主约定的入口文件（如 `<agent-decided>.md`、`agent_readme.md`），仅在 `AGENTS.md` / `CLAUDE.md` 不覆盖该 Agent 时按需创建

如果桥接文件与根 `.agent-rules/` 冲突，以根 `.agent-rules/` 为准；当任务范围允许时，同步修正桥接文件，避免规则漂移。

## 2. 规则读取链路

在本项目开始分析、编辑、测试、评审或提交准备之前，Agent 必须读取：

1. 根据宿主工具入口读取对应桥接文件。默认只有 `AGENTS.md` 和 `CLAUDE.md`；其他 Agent（如 OpenClaw、Hermes）仅在不覆盖这两个文件时按需创建额外桥接入口。
2. 根 `.agent-rules/rules/README.md` 索引，按任务定位相关规则文件再精读。
3. 涉及具体机制、架构链路或业务模块时，先读取根 `.agent-rules/mechanisms/README.md` 索引，再按索引精读相关机制文档；文档很多时不要全量读取、不要逐个文件盲找。
4. 涉及具体开发任务时，先读取根 `.agent-rules/dev-plans/README.md` 索引，再按需读取相关计划文档。
5. 如果是延续上一轮会话、接力开发、继续未提交改动、提交准备或问题复盘，先读取根 `.agent-rules/handoffs/README.md` 索引，再按需读取最新的相关交接摘要。
6. 当任务命中 `rules/` 中标注的配套技能时，先读取根 `.agent-rules/skills/README.md` 索引，再精读对应的 `skills/<name>/SKILL.md`。未在规则中登记过的技能不要自行加载。
7. 与任务相关的其他项目文档（如根 `docs/` 下的架构文档、README 等）。

记忆只用于提示存在规则目录，不能替代规则文件本身。执行任务时必须以 `.agent-rules/` 的当前文件内容为准。

## 3. 规则优先级

规则冲突时，按以下顺序处理：

1. 系统或宿主工具指令。
2. 用户当前明确提出的要求。
3. 根 `.agent-rules/rules/` 下的项目规则。
4. 根 `.agent-rules/mechanisms/` 下的稳定机制文档。
5. 根 `.agent-rules/skills/` 下的项目技能操作步骤（与规则或机制冲突时，以规则和机制为准）。
6. `AGENTS.md`、`CLAUDE.md` 或其他 Agent 桥接文件中的摘要说明。
7. 其他项目文档。

如果项目文档与当前代码/配置冲突，不要继续扩散过期描述。优先遵守当前有效规则或实现，并在任务允许时更新相关文档。

## 4. 目录分层

`.agent-rules/` 按文档性质分层：

- `rules/`：项目执行规则，例如 Git 协作原则、代码规范、任务执行行为约定。
- `mechanisms/`：项目稳定机制文档，描述系统当前已经存在的链路、协议、数据契约、风险边界。
- `dev-plans/`：开发计划，描述本期要把系统改成什么样。
- `handoffs/`：跨会话接力摘要，描述当前未提交状态、已做决策和下一步接手要点。
- `skills/`：项目专用技能，存放"具体怎么做"的可复用操作流程、脚本与模板，必须与 `rules/` 成对使用。
- `docs/`：参考资料，存放外部规范、技术参考、学习笔记等辅助文档。

分类判断：

- 写项目级"必须/不要/优先"这类执行约束，放 `rules/`。
- 写"系统现在如何工作、接口如何协作、字段如何解释"，放 `mechanisms/`。
- 写"本期改哪些文件、按什么步骤验收、进度如何"，放 `dev-plans/`。
- 写"上一轮会话做到哪里、哪些文件未提交、下一轮怎么接"，放 `handoffs/`。
- 写"这件事具体怎么做"的可复用操作流程（步骤、脚本、模板），放 `skills/`，并在触发它的规则里登记「配套技能」。
- 写外部参考资料、技术规范摘要、学习笔记，放 `docs/`。

规模化约定：

- 每个目录的 `README.md` 都是该目录的一层索引，不是长文档堆放处。
- 当单个目录内文档数量明显变多（例如超过 12 个文件，或 Agent 已经需要滚动查找）时，按业务域、子系统或能力主题拆分子目录，并在父级 `README.md` 建立索引；`rules/` 推荐按 `core/`（愿景与排期裁决）、`safety/`（安全与生产边界）、`workflow/`（编码、Git、机制同步与文档纪律）拆分，`mechanisms/` 按域拆分（本项目为 `core/`、`ui/`、`voice/`、`platform/`、`network/`、`release/`），`dev-plans/` 按阶段子目录 + `archived/` 归档。
- 每个子目录也必须有自己的 `README.md`，列出该子目录内文档清单、适用场景和推荐读取顺序。
- 拆分或归档文档一律使用 `git mv` 保留历史，同步更新**子目录 `README.md` → 该层 `README.md` → 本文件索引**，并校验跨文档相对链接与桥接入口引用无死链。
- Agent 查找文档时先读索引、用关键词定位，再精读目标文档；不要把大量机制、计划或交接文档一次性全部读入上下文。

## 5. 当前规则文件

> 新增规则时在此追加索引，并保持与 `rules/README.md` 一致。
> 示例格式：`- rules/<name>.md：一句话说明。`

- `rules/git-operations.md` — Git 远端平台、中文约定式提交与提交粒度
- `rules/complex-feature-mechanism.md` — 复杂跨模块功能强制生成机制文档
- `rules/skill-routing.md` — 界面/UI 与工程化架构的技能路由（强制搭配指定技能 + 真来源映射）
- `rules/skill-capture.md` — 技能沉淀规则（重复 ≥3 次的流程固化成本项目技能）
- `rules/execution-behavior.md` — 汇报风格与任务执行行为约定

## 6. 当前机制文档

`mechanisms/` 按域拆分为 6 个子目录，读索引再精读，不要逐个文件盲找：

| 子目录 | 覆盖范围 |
|---|---|
| [core/](./mechanisms/core/README.md) | 系统总览、需求与风险、Agent 能力架构 |
| [ui/](./mechanisms/ui/README.md) | 主题 token、共享外壳、终端与工程师面板 |
| [voice/](./mechanisms/voice/README.md) | 语音识别/播报/指令、离线唤醒 |
| [platform/](./mechanisms/platform/README.md) | 开机常驻、模型配置 CLI、第三方应用 |
| [network/](./mechanisms/network/README.md) | 联网抓取与 AOC 接入 |
| [release/](./mechanisms/release/README.md) | 签名发版、检查更新、官网与 Pages |

新增机制文档必须按 `mechanisms/README.md` 的七段强制结构编写（结论 → 涉及对象 → 运行链路 → 使用点 → 修改点 → 关键约束 → 维护方式），并遵守禁止写入内容清单。

完成分析、梳理、排障复盘、架构理解或项目链路确认后，如果产生了可复用的系统事实，
必须按七段强制结构新增或更新相关机制文档，并同步更新本节与 `mechanisms/README.md` 的索引。

## 7. 开发计划目录

`.agent-rules/dev-plans/` 集中存放本项目进行中或近期要做的开发计划文档：

- 本目录文档描述"本期要把系统改成什么样"（流动的实施计划）；`.agent-rules/mechanisms/` 的机制文档描述"系统是什么样"。
- 每份开发计划顶部链接到配套机制文档；机制约束、协议契约、风险条款都在机制文档里，不要在计划文档里重复。
- 命名约定、结构要求、归档流程见 `dev-plans/README.md`。
- 涉及开发计划的任务必须先读 `dev-plans/` 下相关文档，再读 `mechanisms/` 下配套机制文档。
- **所有开发计划必须与 `docs/unified-ecosystem-vision.md` 对齐**，偏离该愿景的实现决策无效。

## 8. 会话交接目录

`.agent-rules/handoffs/` 存放跨会话接力摘要：

- 当用户说"继续""接着做""提交刚才的改动""根据上次状态处理"等延续性任务时，必须先读取本目录最新的相关交接摘要。
- 交接摘要只记录接力状态，不替代 `rules/`、`mechanisms/`、`dev-plans/`。
- 当交接摘要中的内容变成稳定机制或长期规则，应分别沉淀到 `mechanisms/` 或 `rules/`。

## 9. 项目专用技能目录

`.agent-rules/skills/` 存放本项目沉淀的操作型技能，与 `rules/` 成对使用：

- `rules/` 回答"什么时候用、允不允许用、用之前要过哪些检查"；`skills/` 回答"具体怎么做"。
- 每条技能必须被至少一条规则引用：规则文件内单独写 `## 配套技能` 段，表格固定五列（技能 / 何时使用 / 何时不要用 / 怎么用 / 关联章节）。没有规则引用的技能不会被触发。
- 技能与规则冲突时以规则为准；技能不得绕过规则中的禁止项、校验步骤和优先级。
- 每个技能一个目录 `skills/<name>/SKILL.md`，frontmatter 必须写 `name`（与目录同名）和 `description`（含触发词与禁用场景）；正文推荐「适用场景 → 前置检查 → 执行步骤 → 产出 → 边界与禁止 → 验证方式 → 配套规则」。
- 技能不是随手建的：同一套流程在本项目重复执行 ≥3 次才固化；判据、五步流程、验收门槛与废弃规则见 `rules/skill-capture.md`。
- 新增、改名或废弃技能时，同步更新 `skills/README.md` 索引与对应规则的「配套技能」表格，两边不允许漂移。
- 通用能力放全局技能目录，不复制进本项目；本目录只放仅在本项目成立的技能。
- 技能的加载方式是按需读取，不是宿主工具的原生技能发现；结构约定与索引见 `skills/README.md`。

## 10. 维护规则

- 新的项目级 Agent 规则添加到 `.agent-rules/rules/`。
- 每当 Agent 完成分析、梳理、排障复盘、架构理解或项目链路确认任务后，若得到了后续开发或维护可复用的稳定事实，必须新增或更新 `.agent-rules/mechanisms/` 下的机制文档。
- 新的稳定机制梳理添加到 `.agent-rules/mechanisms/`，并同步更新 `mechanisms/README.md` 与本文件 §6 的索引。
- 新的开发计划添加到 `.agent-rules/dev-plans/`。
- 新的跨会话接力摘要添加到 `.agent-rules/handoffs/`。
- 新的项目专用技能添加到 `.agent-rules/skills/<name>/SKILL.md`，在 `skills/README.md` 登记，并在触发它的规则文件补「配套技能」段；缺任一侧即视为未完成。
- 规则与技能的配套关系发生变化时，同时更新规则侧表格与 `skills/README.md` 索引。
- 目录中文档过多时，必须维护父级索引、拆分主题子目录，并在子目录内放置 `README.md`；查找时先读索引，不逐个文件盲找，不全量读取。
- 桥接文件保持简短，只指向 `.agent-rules/`，不要复制完整规则。默认只有 `AGENTS.md` 和 `CLAUDE.md`；其他 Agent 桥接入口按需创建，仅在默认两个不覆盖时才生成。
- 不同 Agent 入口只允许文件名和宿主适配说明不同，不允许维护多套规则正文。
- Agent 记忆只记录"应读取 `.agent-rules/`"和规则目录位置，不复制规则正文。
- 当出现长期有效的架构决策或项目发现时，优先更新 `rules/` 或 `mechanisms/`；如需记忆，只写索引指针。
- 改动必须围绕用户请求，不要借规则维护做无关重构。






