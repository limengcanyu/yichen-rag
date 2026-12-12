package com.yichen.rag;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * 骨架级集成测试：真容器 + 真迁移 + 真 HTTP。
 *
 * <p>验证四件事：迁移能跑、健康检查含数据库、向量扩展已安装、异常与链路 ID 走统一信封。
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationIT {

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("pgvector/pgvector:pg18")
                    .withDatabaseName("rag")
                    .withUsername("rag")
                    .withPassword("rag");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    private static final HttpClient CLIENT =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @LocalServerPort private int port;

    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("健康检查返回 UP 且数据库可用")
    void should_report_health_up() throws Exception {
        HttpResponse<String> response = get("/actuator/health", null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"");
        assertThat(response.body()).contains("\"db\"");
    }

    @Test
    @DisplayName("Flyway 迁移已执行且向量扩展版本为 1.0.0")
    void should_install_vector_extension() {
        String version =
                jdbcTemplate.queryForObject(
                        "select extversion from pg_extension where extname = 'vector'",
                        String.class);
        Integer migrations =
                jdbcTemplate.queryForObject(
                        "select count(*) from rag.flyway_schema_history where success = true",
                        Integer.class);

        assertThat(version).isEqualTo("1.0.0");
        assertThat(migrations).isNotNull().isPositive();
    }

    @Test
    @DisplayName("未知路径返回统一信封与 404")
    void should_return_envelope_when_path_not_found() throws Exception {
        HttpResponse<String> response = get("/api/v1/not-exists", null);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("\"code\":10003");
        assertThat(response.body()).contains("\"traceId\"");
    }

    @Test
    @DisplayName("X-Request-Id 透传到响应头与响应体")
    void should_propagate_request_id() throws Exception {
        HttpResponse<String> response = get("/api/v1/not-exists", "client-trace-9");

        assertThat(response.headers().firstValue("X-Request-Id")).contains("client-trace-9");
        assertThat(response.body()).contains("client-trace-9");
    }

    private HttpResponse<String> get(String path, String requestId) throws Exception {
        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + path))
                        .timeout(Duration.ofSeconds(10))
                        .GET();
        if (requestId != null) {
            builder.header("X-Request-Id", requestId);
        }
        return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
