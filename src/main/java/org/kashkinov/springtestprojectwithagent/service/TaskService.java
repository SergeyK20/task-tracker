package org.kashkinov.springtestprojectwithagent.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskResponse;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.exception.TaskNotFoundException;
import org.kashkinov.springtestprojectwithagent.mapper.TaskMapper;
import org.kashkinov.springtestprojectwithagent.model.Task;
import org.kashkinov.springtestprojectwithagent.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public List<TaskResponse> getTasks() {
        log.info("Получение всех задач");
        return taskRepository.findAll().stream()
                .map(taskMapper::toTaskResponse)
                .toList();
    }

    public TaskResponse createTask(TaskCreateRequest request) {
        var task = taskMapper.toTask(request);
        var savedTask = taskRepository.save(task);
        log.info("Сохранена задача с id: {} и названием: {}", savedTask.getId(), savedTask.getName());
        return taskMapper.toTaskResponse(savedTask);
    }

    public TaskResponse getTaskById(Long id) {
        log.info("Получение задачи по id: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return taskMapper.toTaskResponse(task);
    }

    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        log.info("Обновление задачи с id: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskMapper.updateTaskFromRequest(task, request);
        var savedTask = taskRepository.save(task);
        log.info("Задача с id: {} успешно обновлена", savedTask.getId());
        return taskMapper.toTaskResponse(savedTask);
    }

    public Long deleteTask(Long id) {
        log.info("Удаление задачи с id: {}", id);
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
        log.info("Задача с id: {} успешно удалена", id);
        return id;
    }
}
