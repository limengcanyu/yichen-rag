# 多阶段构建：Maven 编译 → JRE 运行
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY . .
# 依赖缓存挂载不进镜像层，改代码后重建只需增量编译
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/rag-server/target/rag-server-*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]