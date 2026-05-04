package org.kashkinov.springtestprojectwithagent.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.kashkinov.springtestprojectwithagent.PostgresConfigTestInt;
import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
// создается один объект класса на все тестовые методы
@TestInstance(PER_CLASS)
public class TaskTrackerControllerIntTest extends PostgresConfigTestInt {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        repository.deleteAll();
    }

    // ========== GET /api/v1/task ==========

    /**
     * Что делает: Создает задачу через POST, затем выполняет GET запрос всех задач
     * Ожидаем: HTTP 200, список задач не пустой, содержит созданную задачу
     * Проверяем: Статус 200, размер списка 1, имя задачи совпадает,
     * id существует, даты соответствуют фактическим значениям
     */
    @Test
    void getTasks_ReturnsNonEmptyList_WhenTasksExist() throws Exception {
        LocalDateTime executeDateTime = LocalDateTime.now().plusDays(5);
        TaskCreateRequest createRequest = new TaskCreateRequest(
                "Test Task",
                executeDateTime
        );

        String createResponse = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // преобразуем в Json дерево, чтобы удобнее проверять данные
        JsonNode createdTask = mapper.readTree(createResponse);

        mockMvc.perform(get("/api/v1/task"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("[0].name").value("Test Task"))
                .andExpect(jsonPath("[0].id").value(createdTask.get("id").asLong()))
                .andExpect(jsonPath("[0].createdDateTime").value(
                        createdTask.get("createdDateTime").asString()))
                .andExpect(jsonPath("[0].estimatedEndDate").value(
                        createdTask.get("estimatedEndDate").asString()));
    }

    /**
     * Что делает: Выполняет GET запрос всех задач без предварительного создания (после очистки БД)
     * Ожидаем: HTTP 200, пустой список
     * Проверяем: Статус 200, размер списка 0
     */
    @Test
    void getTasks_ReturnsEmptyList_WhenNoTasks() throws Exception {
        mockMvc.perform(get("/api/v1/task"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ========== POST /api/v1/task ==========

    /**
     * Что делает: Отправляет валидный запрос на создание задачи
     * Ожидаем: HTTP 201, задача создана, ответ содержит корректные данные
     * Проверяем: Статус 201, id положительный, имя совпадает,
     * estimatedEndDate соответствует запросу, createdDateTime заполнена
     */
    @Test
    void createTask_ReturnsCreated_WhenValidRequest() throws Exception {
        LocalDateTime executeDateTime = LocalDateTime.now().plusDays(3);
        TaskCreateRequest request = new TaskCreateRequest(
                "New Task",
                executeDateTime
        );

        String response = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode task = mapper.readTree(response);

        assertThat(task.get("id").asLong()).isPositive();
        assertThat(task.get("name").asString()).isEqualTo("New Task");
        assertThat(task.get("createdDateTime").asString()).isNotEmpty();
        assertThat(task.get("estimatedEndDate").asString()).isEqualTo(
                mapper.writeValueAsString(executeDateTime).replace("\"", ""));
    }

    /**
     * Что делает: Отправляет запрос на создание задачи с пустым именем
     * Ожидаем: HTTP 400 (ошибка валидации)
     * Проверяем: Статус 400
     */
    @Test
    void createTask_ReturnsBadRequest_WhenNameIsBlank() throws Exception {
        TaskCreateRequest request = new TaskCreateRequest(
                "",
                LocalDateTime.now().plusDays(3)
        );

        mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Что делает: Отправляет запрос на создание задачи с датой выполнения в прошлом
     * Ожидаем: HTTP 400 (ошибка валидации)
     * Проверяем: Статус 400
     */
    @Test
    void createTask_ReturnsBadRequest_WhenDateInPast() throws Exception {
        TaskCreateRequest request = new TaskCreateRequest(
                "Task with past date",
                LocalDateTime.now().minusDays(1)
        );

        mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ========== GET /api/v1/task/{id} ==========

    /**
     * Что делает: Создает задачу, затем выполняет GET запрос по её ID
     * Ожидаем: HTTP 200, задача найдена, ответ содержит корректные данные
     * Проверяем: Статус 200, id совпадает, имя совпадает,
     * даты соответствуют фактическим значениям из ответа создания
     */
    @Test
    void getTaskById_ReturnsTask_WhenTaskExists() throws Exception {
        TaskCreateRequest createRequest = new TaskCreateRequest(
                "Task to find",
                LocalDateTime.now().plusDays(2)
        );
        String createResponse = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode createdTask = mapper.readTree(createResponse);
        Long taskId = createdTask.get("id").asLong();

        mockMvc.perform(get("/api/v1/task/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.name").value("Task to find"))
                .andExpect(jsonPath("$.createdDateTime").value(
                        createdTask.get("createdDateTime").asString()))
                .andExpect(jsonPath("$.estimatedEndDate").value(
                        createdTask.get("estimatedEndDate").asString()));
    }

    /**
     * Что делает: Выполняет GET запрос по несуществующему ID
     * Ожидаем: HTTP 404
     * Проверяем: Статус 404
     */
    @Test
    void getTaskById_ReturnsNotFound_WhenTaskDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/task/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    // ========== PUT /api/v1/task/{id} ==========

    /**
     * Что делает: Создает задачу, затем выполняет PUT запрос с обновленными данными
     * Ожидаем: HTTP 200, задача обновлена, ответ содержит новые данные
     * Проверяем: Статус 200, имя обновлено, estimatedEndDate соответствует запросу обновления,
     * id не изменился
     */
    @Test
    void updateTask_ReturnsUpdatedTask_WhenTaskExists() throws Exception {
        TaskCreateRequest createRequest = new TaskCreateRequest(
                "Original Task",
                LocalDateTime.now().plusDays(2)
        );
        String createResponse = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode createdTask = mapper.readTree(createResponse);
        Long taskId = createdTask.get("id").asLong();

        LocalDateTime newExecuteDate = LocalDateTime.now().plusDays(10);
        TaskUpdateRequest updateRequest = new TaskUpdateRequest(
                "Updated Task",
                newExecuteDate
        );

        String updateResponse = mockMvc.perform(put("/api/v1/task/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode updatedTask = mapper.readTree(updateResponse);

        assertThat(updatedTask.get("id").asLong()).isEqualTo(taskId);
        assertThat(updatedTask.get("name").asText()).isEqualTo("Updated Task");
        assertThat(updatedTask.get("estimatedEndDate").asText()).isEqualTo(
                mapper.writeValueAsString(newExecuteDate).replace("\"", ""));
    }

    /**
     * Что делает: Выполняет PUT запрос по несуществующему ID
     * Ожидаем: HTTP 404
     * Проверяем: Статус 404
     */
    @Test
    void updateTask_ReturnsNotFound_WhenTaskDoesNotExist() throws Exception {
        TaskUpdateRequest updateRequest = new TaskUpdateRequest(
                "Updated Task",
                LocalDateTime.now().plusDays(10)
        );

        mockMvc.perform(put("/api/v1/task/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    /**
     * Что делает: Выполняет PUT запрос с пустым именем задачи
     * Ожидаем: HTTP 400 (ошибка валидации)
     * Проверяем: Статус 400
     */
    @Test
    void updateTask_ReturnsBadRequest_WhenNameIsBlank() throws Exception {
        TaskCreateRequest createRequest = new TaskCreateRequest(
                "Task to update",
                LocalDateTime.now().plusDays(2)
        );
        String createResponse = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = mapper.readTree(createResponse).get("id").asLong();

        TaskUpdateRequest updateRequest = new TaskUpdateRequest(
                "",
                LocalDateTime.now().plusDays(10)
        );

        mockMvc.perform(put("/api/v1/task/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== DELETE /api/v1/task/{id} ==========

    /**
     * Что делает: Создает задачу, затем выполняет DELETE запрос по её ID
     * Ожидаем: HTTP 200, возвращен ID удаленной задачи, задача удалена из БД
     * Проверяем: Статус 200, возвращенный ID совпадает с созданной задачей,
     * повторный GET возвращает 404
     */
    @Test
    void deleteTask_ReturnsTaskId_WhenTaskExists() throws Exception {
        TaskCreateRequest createRequest = new TaskCreateRequest(
                "Task to delete",
                LocalDateTime.now().plusDays(2)
        );
        String createResponse = mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long taskId = mapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(delete("/api/v1/task/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(taskId));

        mockMvc.perform(get("/api/v1/task/{id}", taskId))
                .andExpect(status().isNotFound());
    }

    /**
     * Что делает: Выполняет DELETE запрос по несуществующему ID
     * Ожидаем: HTTP 404
     * Проверяем: Статус 404
     */
    @Test
    void deleteTask_ReturnsNotFound_WhenTaskDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/v1/task/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
