# F01 工程骨架与统一约定

| 项 | 内容 |
|---|---|
| 状态 | 草稿（待确认「为什么 + 验收」） |
| 版本 | v0.1 |
| 依赖 | 无（全项目第一个功能） |
| 预估 | 8 小时（含 Wrapper、CI、compose、集成测试） |

## 1. 为什么

三个具体场景说明"不做会怎样"：

1. **每个功能都要重复造轮子**。没有统一的 `R<T>`、错误码、异常处理器，F05 上传、F11 检索、F13 问答会各写一套返回格式，前端要写三套解析，错误码互相冲突。返工量随功能数线性增长。
2. **出问题无法定位**。没有 traceId 贯穿，用户说"刚才那个问题答错了"，你只能翻几百行日志猜。这个问题在 F09 任务状态机上线后会被放大：入库失败时无法把"前端请求 → 任务 → 解析步骤"串起来。
3. **"能跑"没有证据**。没有 CI 和可复现的启动脚本，每个功能都靠口头保证"本地是好的"，集成时才炸。开源项目尤其致命：贡献者第一步就卡在启动。

不做的代价：后面 23 个功能全部建立在不一致的约定上，越晚补越贵。

## 2. 怎么做

### 2.1 范围与取舍

- 本次只建 **parent + rag-common + rag-server** 三个 Maven 模块。其余模块（knowledge / ingest / retrieval / chat / model / security / eval / ui）在对应功能开工时增量加入，避免一堆空模块。
- F01 引入 Flyway 与数据源，`V1` 只做 `create extension vector` + 建 schema `rag`；业务表由 F03 落地。理由：骨架必须能连真库、能被 Testcontainers 验证，否则"能起来"是假的。
- Compose 默认只起基础设施（postgres + rustfs），应用用 `--profile full` 起。日常开发在 IDE 里跑应用，避免每次改代码都重建镜像。

### 2.2 目录与关键文件

```
yichen-rag/
├── pom.xml                         父 POM：Boot 4.2.0 parent、release 21、BOM、插件
├── mvnw / mvnw.cmd / .mvn/         Maven Wrapper 3.3.4（本机无 mvn）
├── docker-compose.yml              postgres(pg18) + rustfs + app(profile full)
├── Dockerfile                      多阶段构建，eclipse-temurin:21-jre
├── .env.example                    POSTGRES_*、RUSTFS_*、APP_PORT
├── .gitignore / .editorconfig
├── .github/workflows/ci.yml        JDK 21 + 缓存 + ./mvnw -q verify
├── README.md                       一句话 + 启动三步 + 文档索引
├── rag-common/
│   ├── R.java                      code/message/data/traceId
│   ├── PageResult.java
│   ├── ErrorCode.java              枚举：code/message/httpStatus
│   ├── BizException.java
│   ├── GlobalExceptionHandler.java 参数校验/业务/未知异常 → R
│   ├── TraceIdFilter.java         X-Request-Id 透传 + MDC + 响应头
│   └── constants/ …
└── rag-server/
    ├── RagApplication.java
    ├── resources/application.yml / application-dev.yml
    ├── resources/db/migration/V1__create_schema_and_extension.sql
    └── test/…（集成测试 + ArchUnit）
```

### 2.3 首批错误码（F01 落地，后续只增）

| 码 | 含义 | HTTP |
|---|---|---|
| 10001 | 参数校验失败 | 400 |
| 10002 | 请求方法不支持 | 405 |
| 10003 | 资源不存在 | 404 |
| 20001 | 未登录或令牌失效 | 401 |
| 20003 | 无权限 | 403 |
| 30001 | 知识库不存在 | 404 |
| 40001 | 不支持的文件类型 | 400 |
| 40003 | 文档解析失败 | 422 |
| 50001 | 知识库暂无向量 | 409 |
| 60001 | 模型未配置 | 503 |
| 60002 | 模型服务超时 | 504 |
| 90001 | 内部错误 | 500 |

枚举里加一条单测：所有 code 不重复、按段位分段、`name` 与文档一致。

### 2.4 依赖与插件（锁定，登记进 07）

| 组件 | 版本 | 用途 |
|---|---|---|
| Maven Wrapper | 3.3.4 | 本机无 mvn |
| Spotless | 3.12.0 | 格式检查，绑 `verify` |
| google-java-format | 2.0.0（AOSP 变体） | 4 空格 / 100 列 |
| ArchUnit | 1.5.1 | 模块依赖规则 |
| JaCoCo | Boot 管理 | 覆盖率报告 |
| springdoc-openapi | 3.2.1 | `/swagger-ui` |
| Testcontainers | 2.0.5 | 集成测试真库 |

### 2.5 失败处理

| 失败点 | 表现 | 处理 |
|---|---|---|
| Wrapper 下载 Maven 超时 | `./mvnw` 卡住 | 脚本内置重试 + 文档给离线方案 |
| PG 容器未 healthy | 应用启动失败 | compose 用 `depends_on: service_healthy`，本地给出明确报错 |
| Flyway 迁移失败 | 启动中止 | 日志打印失败脚本与行号，禁止自动 repair |
| 格式检查失败 | `verify` 失败 | 输出差异文件名，`./mvnw spotless:apply` 一键修 |
| 镜像拉不到 | compose 起不来 | 07 文档第 3 节三种方案 |

### 2.6 明确不做

- 不做登录与权限（F16）。
- 不建业务表（F03）。
- 不做前端工程（F17）。
- 不加 LICENSE 与 GitHub 仓库配置（等你给仓库地址与 License 主体）。
- 不拆分模块（只有 3 个）。

## 3. 怎么测

| 层 | 用例 | 预期 |
|---|---|---|
| 单测 | `R.success()` 序列化含 code=0 与 traceId | JSON 字段齐全，null 字段不输出 |
| 单测 | `ErrorCode` 唯一性与段位 | 无重复，段位匹配 |
| 单测 | `BizException` 带参消息渲染 | `{0}` 被替换 |
| 单测 | `TraceIdFilter`：无请求头时生成、有请求头时透传 | 响应头与 MDC 一致 |
| 集成 | Testcontainers pg18 + `flyway migrate` | 表 `rag.schema_history` 存在，`pg_extension` 含 vector 1.0.0 |
| 集成 | `GET /actuator/health` | 200，status=UP，db=UP |
| 集成 | 访问不存在路径 | 404 + R 信封，含 traceId |
| 架构 | ArchUnit：common 不依赖 server；无循环依赖 | 通过 |
| 手工 | 故意提交未格式化文件 | `./mvnw -q verify` 失败并指出文件 |
| 手工 | `docker compose --profile full up -d` | 3 个容器 healthy，浏览器打开 `/actuator/health` |

## 4. 学习点

- Maven 多模块 + BOM 管理：为什么要有 parent、`dependencyManagement` 与 `pluginManagement` 的分工。
- Spring Boot 4 的自动装配与 `@ConfigurationProperties` 绑定方式（与 3.x 的差异）。
- Flyway 版本化迁移：为什么脚本不可改、`baselineOnMigrate` 什么时候能用。
- Testcontainers 生命周期：静态容器、复用策略、CI 与本地差异。
- traceId 传播：Filter → MDC → 日志 pattern → 响应头，以及它为什么不能靠 AOP 实现。

## 5. 验收标准

- [ ] `./mvnw -q verify` 在干净环境通过（首次 < 10 分钟，缓存后 < 2 分钟）
- [x] 故意破坏格式的文件被 `spotless:check` 拦截，且 `spotless:apply` 能修复
- [x] `docker compose up -d` 后 60 秒内 `curl localhost:8090/actuator/health` 返回 `{"status":"UP"}`
- [x] `SELECT extversion FROM pg_extension WHERE extname='vector'` 返回 `1.0.0`
- [x] 任意请求的响应头包含 `X-Request-Id`，服务端日志每行带同一 traceId
- [x] ArchUnit 测试通过，且故意给 common 加一个 server 依赖时测试失败
- [ ] CI 工作流在推送到仓库后为绿色（依赖仓库地址）
- [x] 07 文档登记本次新增的全部版本与命令

## 6. 已知取舍

- 只建 3 个模块，其余增量加入：骨架更轻，但每次加模块要改父 POM（一行）。
- F01 含 Flyway 与数据源：与 F03 有轻微重叠，换来"真库可验证"。
- 不做 Docker 镜像瘦身与多架构：v0.1 只保证 amd64/arm64 可构建，体积优化放发布前。
- 不引 Checkstyle：与 formatter 职责重叠，避免两套标准。

## 7. 实际结果（完成后补）

- 实际耗时：约 3 小时（含版本核对与镜像排障）。
- 与预期偏差：
  1. Boot 4 把自动装配拆成独立模块，`spring-boot-starter-web` 已改名 `spring-boot-starter-webmvc`；Flyway 必须额外引 `spring-boot-flyway`，否则迁移静默不执行（首次 verify 因此挂在"vector 扩展不存在"）。
  2. Testcontainers 2.0 坐标与包名变化：`testcontainers-postgresql`、`org.testcontainers.postgresql.PostgreSQLContainer`。
  3. PG 18 官方镜像的数据卷挂载点从 `/var/lib/postgresql/data` 改为 `/var/lib/postgresql`，挂错会重启循环。
- 遗留问题：
  1. 宿主 8080/9000/19000 均被占用，app 映射改 8090、rustfs 改 29000/29001；换机器时按 07 文档排查。
  2. CI 未实跑，等仓库地址与 License 主体确定。