# 功能卡索引

> 一次只做一个功能。开工前写卡，六段齐全并确认「为什么 + 验收」后才动代码。

## 规则

1. 文件命名：`F{两位序号}-{kebab-case}.md`，例：`F01-bootstrap.md`。
2. 序号与 `docs/01-功能开发规范.md` 保持一致，不跳号、不复用。
3. 卡片状态只能按顺序流转：`草稿 → 已确认 → 开发中 → 待验收 → 已完成`。
4. 功能完成后不改卡片的"为什么/验收"，补充"实际结果"小节即可。
5. 卡片改动要同时更新下表状态。

## 索引

| # | 功能 | 卡文件 | 状态 | 版本 |
|---|---|---|---|---|
| F01 | 工程骨架与统一约定 | `F01-bootstrap.md` | 已完成（2026-12-12 验收） | v0.1 |
| F02 | 配置与密钥管理 | `F02-config-secret.md` | 待写卡 | v0.1 |
| F03 | 数据库与迁移 | `F03-database-migration.md` | 待写卡 | v0.1 |
| F04 | 模型接入层 | `F04-model-gateway.md` | 待写卡 | v0.1 |
| F05 | 文档上传与对象存储 | `F05-document-upload.md` | 待写卡 | v0.1 |
| F06 | 文档解析 | `F06-document-parsing.md` | 待写卡 | v0.1 |
| F07 | 切分策略 | `F07-chunking.md` | 待写卡 | v0.1 |
| F08 | 向量化与索引 | `F08-embedding-index.md` | 待写卡 | v0.1 |
| F09 | 入库任务状态机 | `F09-ingest-task.md` | 待写卡 | v0.1 |
| F10 | 评测基线 | `F10-eval-baseline.md` | 待写卡 | v0.1 |
| F11 | 混合检索与 RRF | `F11-hybrid-search.md` | 待写卡 | v0.1 |
| F12 | 重排 | `F12-rerank.md` | 待写卡 | v0.1 |
| F13 | 生成与流式问答 | `F13-stream-chat.md` | 待写卡 | v0.1 |
| F14 | 引用溯源 | `F14-citation.md` | 待写卡 | v0.1 |
| F15 | 会话与多轮 | `F15-conversation.md` | 待写卡 | v0.1 |
| F16 | 认证与 RBAC | `F16-auth-rbac.md` | 待写卡 | v0.1 |
| F17 | 管理端与问答端 | `F17-frontend.md` | 待写卡 | v0.1 |
| F18 | 反馈与 badcase 闭环 | `F18-feedback.md` | 待写卡 | v0.1 |
| F19 | 多租户 + 文档级 ACL | `F19-multitenant-acl.md` | 待写卡 | v1.0 |
| F20 | 评测平台化 | `F20-eval-platform.md` | 待写卡 | v1.0 |
| F21 | 容量与压测 | `F21-load-test.md` | 待写卡 | v1.0 |
| F22 | 稳定性与降级 | `F22-resilience.md` | 待写卡 | v1.0 |
| F23 | 可观测与成本 | `F23-observability.md` | 待写卡 | v1.0 |
| F24 | 索引版本与灰度重建 | `F24-shadow-reindex.md` | 待写卡 | v1.0 |