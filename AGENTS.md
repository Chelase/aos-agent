# AGENTS.md

本文件是 Codex 和其他 Agent 的桥接入口，完整规则在根 `.agent-rules/`。

开始任务前先读 `.agent-rules/README.md`，再按任务需要打开相关索引与文档即可，不需要全量预读：

- 执行约束：`.agent-rules/rules/README.md`
- 机制/架构事实：`.agent-rules/mechanisms/README.md`
- 开发计划：`.agent-rules/dev-plans/README.md`
- 续接会话：`.agent-rules/handoffs/README.md`
- 项目技能：`.agent-rules/skills/README.md`

规则优先级：

1. 系统或宿主工具指令。
2. 用户当前明确提出的要求。
3. 根 `.agent-rules/rules/` 下的项目规则。
4. 根 `.agent-rules/mechanisms/` 下的稳定机制文档。
5. 根 `.agent-rules/skills/` 下的项目技能。
6. 本文件或其他 Agent 桥接文件。
7. 其他项目文档。
