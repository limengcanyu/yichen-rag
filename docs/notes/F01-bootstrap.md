# F01 复盘

- **现象**：`verify` 首次失败，报 `extension "vector" is not available`；compose 起 postgres 后容器反复重启，rustfs 报端口已占用。
- **原因**：Boot 4 拆分了自动装配模块，缺 `spring-boot-flyway` 时迁移不执行；PG 18 镜像要求数据卷挂 `/var/lib/postgresql`；宿主 9000/19000/8080 已有进程占用。
- **下次**：新起一个 Boot 大版本项目，先查"自动装配模块是否被拆分"，把健康检查与迁移日志一起看；compose 端口一律先用 `lsof` 探一遍再写。
