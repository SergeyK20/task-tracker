package org.kashkinov.springtestprojectwithagent.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskResponse;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.exception.TaskNotFoundException;
import org.kashkinov.springtestprojectwithagent.mapper.TaskMapper;
import org.kashkinov.springtestprojectwithagent.model.Task;
import org.kashkinov.springtestprojectwithagent.repository.TaskRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    public void testCreateTaskMapping() {
        // given
        String taskName = "Test Task";
        LocalDateTime createdDateTime = LocalDateTime.now();
        LocalDateTime executeDateTime = LocalDateTime.now().plusDays(5L);

        TaskCreateRequest request = new TaskCreateRequest(taskName, executeDateTime);

        Task taskToSave = new Task();
        taskToSave.setName(taskName);
        taskToSave.setCreateDate(createdDateTime);
        taskToSave.setExecuteDate(executeDateTime);

        Task savedTask = new Task();
        savedTask.setId(1L);
        savedTask.setName(taskName);
        savedTask.setCreateDate(createdDateTime);
        savedTask.setExecuteDate(executeDateTime);

        TaskResponse expectedResponse = new TaskResponse(1L, taskName, createdDateTime, executeDateTime);

        when(taskMapper.toTask(any(TaskCreateRequest.class))).thenReturn(taskToSave);
        when(taskRepository.save(taskToSave)).thenReturn(savedTask);
        when(taskMapper.toTaskResponse(savedTask)).thenReturn(expectedResponse);

        // when
        TaskResponse actualResponse = taskService.createTask(request);

        // then
        verify(taskMapper, times(1)).toTask(any(TaskCreateRequest.class));
        verify(taskRepository, times(1)).save(taskToSave);
        verify(taskMapper, times(1)).toTaskResponse(savedTask);

        assertThat(actualResponse.id()).isEqualTo(1L);
        assertThat(actualResponse.name()).isEqualTo(taskName);
        assertThat(actualResponse.createdDateTime()).isEqualTo(createdDateTime);
        assertThat(actualResponse.estimatedEndDate()).isEqualTo(executeDateTime);
    }

    @Test
    public void testGetTaskByIdSuccess() {
        // given
        Long taskId = 1L;
        Task task = new Task();
        task.setId(taskId);
        task.setName("Test Task");
        task.setCreateDate(LocalDateTime.now());
        task.setExecuteDate(LocalDateTime.now().plusDays(5L));

        TaskResponse expectedResponse = new TaskResponse(taskId, "Test Task",
                task.getCreateDate(), task.getExecuteDate());

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskMapper.toTaskResponse(task)).thenReturn(expectedResponse);

        // when
        TaskResponse actualResponse = taskService.getTaskById(taskId);

        // then
        assertThat(actualResponse.id()).isEqualTo(taskId);
        assertThat(actualResponse.name()).isEqualTo("Test Task");
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskMapper, times(1)).toTaskResponse(task);
    }

    @Test
    public void testGetTaskByIdNotFound() {
        // given
        Long taskId = 999L;
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // when/then
        assertThatThrownBy(() -> taskService.getTaskById(taskId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("999");

        verify(taskRepository, times(1)).findById(taskId);
    }

    @Test
    public void testUpdateTaskSuccess() {
        // given
        Long taskId = 1L;
        Task task = new Task();
        task.setId(taskId);
        task.setName("Old Name");
        task.setCreateDate(LocalDateTime.now());
        task.setExecuteDate(LocalDateTime.now().plusDays(1L));

        TaskUpdateRequest request = new TaskUpdateRequest("New Name",
                LocalDateTime.now().plusDays(10L));

        Task updatedTask = new Task();
        updatedTask.setId(taskId);
        updatedTask.setName("New Name");
        updatedTask.setCreateDate(task.getCreateDate());
        updatedTask.setExecuteDate(request.executeDateTime());

        TaskResponse expectedResponse = new TaskResponse(taskId, "New Name",
                updatedTask.getCreateDate(), updatedTask.getExecuteDate());

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(updatedTask);
        when(taskMapper.toTaskResponse(updatedTask)).thenReturn(expectedResponse);

        // when
        TaskResponse actualResponse = taskService.updateTask(taskId, request);

        // then
        assertThat(actualResponse.id()).isEqualTo(taskId);
        assertThat(actualResponse.name()).isEqualTo("New Name");
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    public void testUpdateTaskNotFound() {
        // given
        Long taskId = 999L;
        TaskUpdateRequest request = new TaskUpdateRequest("New Name",
                LocalDateTime.now().plusDays(10L));
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // when/then
        assertThatThrownBy(() -> taskService.updateTask(taskId, request))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).save(any());
    }

    @Test
    public void testDeleteTaskSuccess() {
        // given
        Long taskId = 1L;
        when(taskRepository.existsById(taskId)).thenReturn(true);

        // when
        Long deletedId = taskService.deleteTask(taskId);

        // then
        assertThat(deletedId).isEqualTo(taskId);
        verify(taskRepository, times(1)).existsById(taskId);
        verify(taskRepository, times(1)).deleteById(taskId);
    }

    @Test
    public void testDeleteTaskNotFound() {
        // given
        Long taskId = 999L;
        when(taskRepository.existsById(taskId)).thenReturn(false);

        // when/then
        assertThatThrownBy(() -> taskService.deleteTask(taskId))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).deleteById(any());
    }
}
