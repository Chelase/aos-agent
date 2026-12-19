# Git 操作约定

## 1. 本地检查

本地检查优先使用 `git`，例如 `git status`、`git diff`、`git log`、`git show`。

## 2. 远端平台

- 远端平台：GitHub
- 远端：`origin` → `https://github.com/Chelase/aos-agent.git`（公开仓库）
- 默认分支：`main`，本地 `main` 跟踪 `origin/main`
- 推送前留意工作区状态与改动范围，避免把无关改动带进去。

## 3. 提交内容语言

提交信息、PR/MR 与 issue 的标题或描述默认使用中文；需要英文术语、代码标识或约定式前缀时正常混用。

## 4. 提交信息格式

默认遵循 Conventional Commits 风格：

```text
<type>(<scope>): <说明>
```

- `type` 使用 `feat`、`fix`、`docs`、`refactor`、`test`、`chore`、`build`、`ci`、`perf`、`style`、`revert` 等类型。
- `scope` 可选，能表达模块或功能域时填写。
- 说明部分默认中文，保证一眼能看懂改动。
- 不强制；用户明确要求或其他约定优先时，按用户要求来。

## 5. 提交粒度

- 一个提交尽量聚焦一件事，避免混入无关改动。
- 提交前可查看 `git diff --staged` 确认范围；确实需要合在一起时说明即可。

## 6. GitHub 协作（gh）

已安装并认证（`github.com`，账号 `Chelase`，https）。

- 仓库：`Chelase/aos-agent`（公开），默认分支 `main`。
- PR / Issue / CI 查看优先使用 `gh`，也可按需使用网页。

```powershell
gh pr create --title "feat: xxx" --body "描述"
gh pr list
gh issue list
gh run list
```
