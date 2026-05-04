package org.kashkinov.springtestprojectwithagent;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Из-за добавления @TestInstance(PER_CLASS) контекст спринга начинал запускаться
 * до того как поднимался контейнер с БД, контекст не получал порт БД и подал.
 * Чтобы это поправить нужно вызывать запуск контейнера вручную, из статического блока.
 * А не доверять управлять жизненным циклом контейнера Junit
 */
public class PostgresConfigTestInt {

    //    @Container
    private final static PostgreSQLContainer<?> POSTGRES_SQL_CONTAINER =
            new PostgreSQLContainer<>("postgres:15");

    static {
        POSTGRES_SQL_CONTAINER.withDatabaseName("task_db");
        POSTGRES_SQL_CONTAINER.withReuse(true);
        POSTGRES_SQL_CONTAINER.withInitScript("sql/init-test-db.sql");
        POSTGRES_SQL_CONTAINER.start();
    }

    @DynamicPropertySource
    public static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES_SQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES_SQL_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRES_SQL_CONTAINER::getPassword);
        registry.add("spring.flyway.url", POSTGRES_SQL_CONTAINER::getJdbcUrl);
        registry.add("spring.flyway.user", POSTGRES_SQL_CONTAINER::getUsername);
        registry.add("spring.flyway.password", POSTGRES_SQL_CONTAINER::getPassword);
    }
}
