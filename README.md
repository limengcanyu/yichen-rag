# 易宸 RAG · YiChen RAG

[![CI](https://github.com/limengcanyu/yichen-rag/actions/workflows/ci.yml/badge.svg)](https://github.com/limengcanyu/yichen-rag/actions/workflows/ci.yml)

Java 原生的开源企业级 RAG 系统：文档入得去、答案找得准、引用说得清、单机部署得起。

## 快速开始

```bash
docker compose up -d              # postgres(18 + pgvector) + rustfs
./mvnw -q verify                  # 编译 + 单测 + 集成测试（需要 Docker）
./mvnw spring-boot:run -pl rag-server
curl localhost:8090/actuator/health
```

全栈容器：

```bash
cp .env.example .env
docker compose --profile full up -d --build
```

## 当前状态

v0.1 开发中。F01 工程骨架已完成验收（`./mvnw verify` 20 个测试全绿，CI 通过），下一个功能 F02 配置与密钥管理。功能进度见 `docs/features/README.md`。

## 文档

| 文档 | 内容 |
|---|---|
| `AGENTS.md` | AI 与协作者入口：流程、硬约束 |
| `docs/00-总体规划.md` | 定位、范围、技术栈、里程碑 |
| `docs/01-功能开发规范.md` | 功能卡规则与功能顺序 |
| `docs/02-架构设计.md` | 模块边界、关键流程 |
| `docs/03-数据模型.md` | 表结构与迁移规范 |
| `docs/04-接口契约.md` | 信封、错误码、SSE |
| `docs/05-代码规范.md` | 分层、异常、日志、事务 |
| `docs/06-测试规范.md` | 三层测试与门禁 |
| `docs/07-环境与依赖.md` | 版本锁定与故障排查 |

## 技术栈

Java 21 · Spring Boot 4.2 · Spring AI 2.1（F04 引入）· PostgreSQL 18 + pgvector 1.0 · RustFS · Vue 3（F17）

## 许可

待定（计划 Apache-2.0）。