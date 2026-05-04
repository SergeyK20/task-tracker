package org.kashkinov.springtestprojectwithagent;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public class PostgresConfigTestInt2 {

    @ServiceConnection
    @Container
    public static final PostgreSQLContainer<?> POSTGRES_SQL_CONTAINER =
            new PostgreSQLContainer<>("postgres:15");

    static {
        POSTGRES_SQL_CONTAINER.withDatabaseName("task_db");
        POSTGRES_SQL_CONTAINER.withReuse(true);
        POSTGRES_SQL_CONTAINER.withInitScript("sql/init-test-db.sql");
    }

    @DynamicPropertySource
    public static void property(DynamicPropertyRegistry registry) {
        registry.add("spring.flyway.url", POSTGRES_SQL_CONTAINER::getJdbcUrl);
        registry.add("spring.flyway.user", POSTGRES_SQL_CONTAINER::getUsername);
        registry.add("spring.flyway.password", POSTGRES_SQL_CONTAINER::getPassword);
    }
}
