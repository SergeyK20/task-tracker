# AGENTS.md

## Project Overview

Spring Boot 4.0.6 REST API — Task Tracker with PostgreSQL.

**Java:** 25 | **Build:** Maven | **Port:** 8090
**DB:** PostgreSQL 15 on port 5433 via Docker Compose
**Swagger:** `http://localhost:8090/swagger-ui.html`

## Key Commands

```bash
docker-compose up -d              # Start database
./mvnw spring-boot:run            # Run app
./mvnw test                       # Run tests
./mvnw verify                     # Tests + JaCoCo coverage check
```

## Critical Quirks (Spring Boot 4)

- **`@MockitoBean`** — Spring Boot 4 replacement for `@MockBean`. Using the old annotation will cause compilation errors.
- **`tools.jackson`** — Jackson namespace changed from `com.fasterxml.jackson`. Tests must import `tools.jackson.databind.ObjectMapper`.
- **Docker compose file** — named `docker-compose.yaml` (not `.yml`).
- **Schema is not `public`** — JPA and Flyway use `task_schema`.
- **Flyway** enabled in `application.yaml`, migrations in `src/main/resources/db/migration/` (V0: users, V1: task); `init.sql` creates required `task_schema` on first DB start via Docker Compose.

## Active vs Legacy

- **Active API:** `TaskTrackerController` at `/api/v1/task`
- **Legacy:** `RandomController` and `RandomControllerTest` are deprecated and slated for removal
- **Currently unused but present:** `User` entity and `UserRepository`

## Architecture

```
src/main/java/.../springtestprojectwithagent/
├── controller/   TaskTrackerController (/api/v1/task), RandomController (deprecated)
├── dto/          TaskCreateRequest, TaskUpdateRequest, TaskResponse, RandomResponse (records)
├── exception/    TaskNotFoundException, GlobalExceptionHandler
├── mapper/       TaskMapper (DTO ↔ Entity)
├── model/        Task, User (JPA entities, @Getter/@Setter via Lombok)
├── repository/   TaskRepository, UserRepository (JpaRepository)
└── service/      TaskService
```

## Code Conventions

- DTOs are **records**; entities use **Lombok** (`@Getter`, `@Setter`)
- Constructor injection via `@RequiredArgsConstructor` + `final` fields
- DB columns named explicitly with `@Column(name = "...")`
- Primary keys use **sequence generators** (not IDENTITY)
- Controllers/DTOs use Swagger annotations (`@Operation`, `@ApiResponse`, `@Schema`)
- Request DTOs use Jakarta Validation with custom error messages
- Logging via `@Slf4j` + `log.info()` for key operations

## Testing

- Controllers: `@WebMvcTest` + `MockMvc` + `@MockitoBean`
- Services: `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks`
- Integration tests: `@SpringBootTest` + `@AutoConfigureMockMvc` + Testcontainers PostgreSQL via `PostgresConfigTestInt`
- Integration tests do **not** require local Docker Compose DB on port `5433`; they start their own PostgreSQL container
- Assertions: **AssertJ** (`assertThat()`), Mocking: **Mockito** (`when()`, `verify()`)
- Structure: given/when/then
- **JaCoCo excludes** from coverage are configured in `pom.xml`; intent is to exclude `model/**`, `*Application*`, and `mapper/**`. There is a stale mismatch in one plugin section that references `service/TaskMapper*`; verify `pom.xml` before changing coverage rules.
- Controller line coverage minimum is **50%** (annotation boilerplate inflates line count)
- Overall project minimum is **70%** (LINE and METHOD)

## Database

- **PostgreSQL 15** via Docker Compose on port `5433`
- DB: `task_db` | User: `user` | Password: `password`
- Schema: `task_schema` (created by `src/main/resources/sql/init.sql` on first DB start via Docker Compose)
- **Flyway** config in `application.yaml`: migrations from `classpath:db/migration`, runs in `task_schema`, enabled on startup
- Migrations: `src/main/resources/db/migration/V0__create_table_user.sql`, `V1__create_table_task.sql`

## Known TODOs

1. `RandomController` and `RandomControllerTest` are deprecated and should be removed
2. `User` entity and `UserRepository` exist but are currently unused
3. `TaskTrackerController#getTasks()` still returns the full repository result; pagination/filtering is not implemented

## When to Update This File

Update `AGENTS.md` whenever any of these change:

- **Dependencies** — new libraries, version bumps, removed deps
- **Commands** — new scripts, changed ports, new services in Docker Compose
- **Architecture** — new packages, moved files, new entry points
- **Conventions** — style guide changes, new annotation patterns
- **Quirks** — framework upgrades with breaking changes (like Spring Boot 3→4)
- **TODOs** — completed items should be removed, new ones added
- **JaCoCo rules** — coverage thresholds or exclusions

Keep it lean. Only add what an agent would otherwise guess wrong or miss.
