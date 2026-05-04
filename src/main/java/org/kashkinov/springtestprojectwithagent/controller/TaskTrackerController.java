package org.kashkinov.springtestprojectwithagent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskResponse;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
@Tag(name = "Task Tracker API", description = "API для управления задачами")
@RequiredArgsConstructor
public class TaskTrackerController {

    private final TaskService taskService;

    // todo:: сделать возвращение не всех задача а части. Сделать через получение id и вытаскивания последующий задач
    @Operation(
            summary = "Получить все задачи",
            description = "Возвращать все задачи человека в системе"
    )
    @ApiResponse(responseCode = "200", description = "Задачи найдены")
    //todo:: добавить глобальную обработку ошибок
    @ApiResponse(responseCode = "404", description = "При возвращении задачи произошла ошибка")
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks() {
        return ResponseEntity.ok(taskService.getTasks());
    }

    @Operation(
            summary = "Создать задачу",
            description = "Создаёт новую задачу с указанным названием и датой выполнения"
    )
    @ApiResponse(responseCode = "201", description = "Задача успешно создана")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных")
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    @Operation(
            summary = "Получить задачу по ID",
            description = "Возвращает задачу по её уникальному идентификатору"
    )
    @ApiResponse(responseCode = "200", description = "Задача найдена")
    @ApiResponse(responseCode = "404", description = "Задача не найдена")
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @Parameter(description = "ID задачи", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @Operation(
            summary = "Обновить задачу",
            description = "Обновляет название и дату завершения задачи"
    )
    @ApiResponse(responseCode = "200", description = "Задача успешно обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных")
    @ApiResponse(responseCode = "404", description = "Задача не найдена")
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @Parameter(description = "ID задачи", example = "1") @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @Operation(
            summary = "Удалить задачу",
            description = "Удаляет задачу по её уникальному идентификатору"
    )
    @ApiResponse(responseCode = "200", description = "Задача успешно удалена")
    @ApiResponse(responseCode = "404", description = "Задача не найдена")
    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deleteTask(
            @Parameter(description = "ID задачи", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(taskService.deleteTask(id));
    }
}
