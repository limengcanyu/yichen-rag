# AGENTS.md

> 本文件是 AI 助手与协作者进入本仓库的第一入口。开工前必须先读；与其他文档冲突时，以本文件的硬约束为准。

## 1. 项目是什么

**yichen-rag**：Java 原生的开源企业级 RAG 系统。可作为独立知识库应用部署，也可作为依赖嵌入现有业务系统，提供文档入库、混合检索、流式问答与引用溯源。

当前阶段：**F01 工程骨架已完成并验收（CI 绿）**，下一个功能为 F02 配置与密钥管理。版本路线见 `docs/00-总体规划.md` 第 13 章，功能顺序见 `docs/01-功能开发规范.md`。

## 2. 角色分工

| 角色 | 职责 |
|---|---|
| 用户 | 产品负责人与唯一决策者：定范围、点头功能卡、验收 |
| AI | 架构师 + 实现者 + 结对导师：解释为什么、给出方案与取舍、写代码与测试、主动指出缺失与风险 |

AI 不替用户做未确认的产品决策；发现规划冲突时先停下来提问，不自行改方向。

## 3. 每次任务的标准流程

```
0. 读文档：00 总体规划 → 本文件 → 涉及的数据/接口/规范文档 → 当前功能卡
1. 写功能卡：docs/features/Fxx-名称.md（六段：为什么/怎么做/怎么测/学习点/验收/取舍）
2. 用户确认：确认「为什么」与「验收标准」后才动手
3. 实现：先列改动文件清单，再写代码；只动该功能涉及的文件
4. 测试：三层（单测 / Testcontainers 集成 / 手工验收），缺一层不算完成
5. 验收：给出可复现命令与预期输出，等用户点头
6. 复盘：docs/notes/Fxx-名称.md 记三行（现象/原因/下次）
```

一次只做一个功能；验收不通过不开始下一个。

## 4. 硬约束（违反即返工）

1. **版本锁定**：依赖版本以 `docs/07-环境与依赖.md` 为准，不得擅自升级或引入同功能替代品。
2. **模块依赖单向**：`server → chat → retrieval → knowledge → common`，`ingest → knowledge`，`security → common`。禁止反向依赖与循环依赖，ArchUnit 会测。
3. **技术栈边界**：v1.0 前不引入 Redis、MQ、Elasticsearch、MinIO、微服务框架、K8s Operator。
4. **事务边界**：禁止在数据库事务内调用模型、对象存储或任何网络 IO。
5. **日志安全**：不打印文档原文、用户完整问题、API Key、完整 Prompt；只打印 ID、长度、耗时、token 数。
6. **数字可溯**：README、文档、简历里的任何性能/效果数字，必须来自 `docs/eval/` 下可复现的记录；没有记录就不写。
7. **不做范围外功能**：新想法进 `docs/roadmap.md` 候选池，不在当前功能里顺手加。
8. **不写占位实现**：不留 TODO 空方法、不返回假数据、不吞异常。做不完就明说做不完。

## 5. 文档同步责任

| 改动内容 | 必须同步更新 |
|---|---|
| 表结构 / 索引 / 字段 | `docs/03-数据模型.md` + Flyway 脚本 |
| 接口路径 / 参数 / 错误码 / SSE 事件 | `docs/04-接口契约.md` |
| 模块边界 / 新增 SPI / 关键流程 | `docs/02-架构设计.md` |
| 依赖版本 / 环境要求 / 启动方式 | `docs/07-环境与依赖.md` |
| 架构级决策（选型、取舍） | `docs/00-总体规划.md` 第 3 章 |
| 功能范围变化 | `docs/00-总体规划.md` 第 2 章 + `roadmap.md` |

## 6. 代码与提交

- 分支：`feature/F{xx}-{slug}`，一个功能一个分支。
- 提交：Conventional Commits（`feat:` / `fix:` / `test:` / `docs:` / `refactor:`），一次提交只做一件事。
- 提交前：`./mvnw -q verify` 必须通过。
- 自查清单见 `docs/05-代码规范.md` 第 9 节。

## 7. 常用命令

```bash
scripts/dev.sh up                # 起 postgres + rustfs（等健康检查）
scripts/dev.sh app               # 本地起 rag-server（就绪才返回）
scripts/dev.sh status            # 容器 / 应用 / pgvector 版本
scripts/dev.sh logs [svc]        # 跟随日志
scripts/dev.sh down              # 停应用与容器，保留数据卷
scripts/dev.sh reset             # 删数据卷（需输入 yes）

./mvnw -q verify                 # 编译 + 单测 + 集成测试（Testcontainers 自起库）
./mvnw -pl rag-eval exec:java    # 跑离线评测（F10 后可用）
```

- 统一用 `./mvnw`，本机不装系统 Maven。
- 应用宿主端口 8090（8080 被其他项目占用），由 `.env` 的 `APP_PORT` 控制。

## 8. 已知环境坑

| 现象 | 原因 | 处理 |
|---|---|---|
| `mvn: command not found` | 本机未装 Maven | 用 `./mvnw`，或 `brew install maven` |
| `docker pull` 卡住无输出 | Docker Hub 直连被墙，只有镜像加速可用 | 用配置的加速源；必要时加 `docker.1panel.live/` 前缀 |
| `pgvector/pgvector:pg18` 拉取挂起 | 加速源未同步该标签 | 见 `docs/07-环境与依赖.md` 第 3 节的三种取镜像方案 |
| 迁移静默不执行 | Boot 4 拆了自动装配，缺 `spring-boot-flyway` | 显式加依赖，看启动日志有无 `Successfully applied` |
| PG 容器重启循环 | PG 18 卷挂到了 `/var/lib/postgresql/data` | 改挂 `/var/lib/postgresql`，`down -v` 重建 |
| 端口 allocated | 宿主 8080/9000 被其他项目占用 | 本项目用 8090（app）、29000/29001（rustfs） |
| 集成测试起容器超时 | Docker 分配内存不足或镜像未预拉 | 预拉镜像；Testcontainers 复用容器 |

## 9. 沟通约定

- 中文，结论先行；先给改动文件清单与关键片段，不整篇贴代码。
- 每个决策给"推荐 + 一句理由 + 备选代价"，不给开放式选项。
- 不确定就问，不猜；猜了要标注"假设"。
- 汇报进度用"做完了什么 / 卡在哪 / 下一步"，不写过程流水账。