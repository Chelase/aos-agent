# 系统集成机制（platform/）

覆盖开机常驻、模型配置 CLI 与第三方应用管理。上级索引：[../README.md](../README.md)。

推荐顺序：`boot-and-foreground-service` → `llm-config-cli` → `third-party-apps`。

| 文档 | 覆盖范围 |
|---|---|
| [boot-and-foreground-service.md](./boot-and-foreground-service.md) | 开机自启广播链路与前台服务保活 |
| [llm-config-cli.md](./llm-config-cli.md) | 模型服务配置 CLI（aos-llm：终端快速配置/切换供应商、广播写通道、state.sh 读镜像） |
| [third-party-apps.md](./third-party-apps.md) | 第三方应用管理（上传 APK / 网络搜索 / 安装） |
