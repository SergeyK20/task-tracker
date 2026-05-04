package org.kashkinov.springtestprojectwithagent.controller;

import org.junit.jupiter.api.Test;
import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskResponse;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.exception.TaskNotFoundException;
import org.kashkinov.springtestprojectwithagent.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

@WebMvcTest(TaskTrackerController.class)
public class TaskTrackerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private TaskService taskService;

    @Test
    public void testGetTasks() throws Exception {
        // given
        List<TaskResponse> tasks = List.of(
                new TaskResponse(1L, "Task 1", LocalDateTime.now().minusDays(1L), LocalDateTime.now().plusDays(1L)),
                new TaskResponse(2L, "Task 2", LocalDateTime.now().minusDays(2L), LocalDateTime.now().plusDays(2L))
        );
        when(taskService.getTasks()).thenReturn(tasks);

        // when
        mockMvc.perform(get("/api/v1/task"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("[0].id").value(1))
                .andExpect(jsonPath("[0].name").value("Task 1"))
                .andExpect(jsonPath("[0].createdDateTime").value(
                        mapper.writeValueAsString(tasks.getFirst().createdDateTime()).replace("\"", "")))
                .andExpect(jsonPath("[0].estimatedEndDate").value(
                        mapper.writeValueAsString(tasks.getFirst().estimatedEndDate()).replace("\"", "")))
                .andExpect(jsonPath("[1].id").value(2))
                .andExpect(jsonPath("[1].name").value("Task 2"))
                .andExpect(jsonPath("[1].createdDateTime").value(
                        mapper.writeValueAsString(tasks.getLast().createdDateTime()).replace("\"", "")))
                .andExpect(jsonPath("[1].estimatedEndDate").value(
                        mapper.writeValueAsString(tasks.getLast().estimatedEndDate()).replace("\"", "")));

        //then

    }

    @Test
    public void testGetNoTasks() throws Exception {
        // given
        List<TaskResponse> tasks = Collections.emptyList();
        when(taskService.getTasks()).thenReturn(tasks);

        // when
        mockMvc.perform(get("/api/v1/task"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // then
    }

    @Test
    public void testCreateTaskSuccess() throws Exception {
        // given
        String taskName = "New Task";
        LocalDateTime executeDateTime = LocalDateTime.now().plusDays(5L);
        LocalDateTime createdDateTime = LocalDateTime.now();

        TaskCreateRequest request = new TaskCreateRequest(taskName, executeDateTime);
        TaskResponse response = new TaskResponse(1L, taskName, createdDateTime, executeDateTime);
        when(taskService.createTask(any(TaskCreateRequest.class))).thenReturn(response);

        // when
        mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value(taskName))
                .andExpect(jsonPath("$.createdDateTime").value(
                        mapper.writeValueAsString(response.createdDateTime()).replace("\"", "")))
                .andExpect(jsonPath("$.estimatedEndDate").value(
                        mapper.writeValueAsString(response.estimatedEndDate()).replace("\"", "")));

        // then
    }

    @Test
    public void testCreateTaskValidationError() throws Exception {
        // given
        TaskCreateRequest request = new TaskCreateRequest(
                "",
                LocalDateTime.now().plusDays(5L)
        );

        // when
        mockMvc.perform(post("/api/v1/task")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());

        // then
    }

    @Test
    public void testGetTaskByIdSuccess() throws Exception {
        // given
        Long taskId = 1L;
        TaskResponse response = new TaskResponse(taskId, "Task 1",
                LocalDateTime.now().minusDays(1L), LocalDateTime.now().plusDays(1L));
        when(taskService.getTaskById(taskId)).thenReturn(response);

        // when
        mockMvc.perform(get("/api/v1/task/{id}", taskId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.name").value("Task 1"));

        // then
    }

    @Test
    public void testGetTaskByIdNotFound() throws Exception {
        // given
        Long taskId = 999L;
        when(taskService.getTaskById(taskId)).thenThrow(new TaskNotFoundException(taskId));

        // when
        mockMvc.perform(get("/api/v1/task/{id}", taskId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());

        // then
    }

    @Test
    public void testUpdateTaskSuccess() throws Exception {
        // given
        Long taskId = 1L;
        TaskUpdateRequest request = new TaskUpdateRequest("Updated Task",
                LocalDateTime.now().plusDays(10L));
        TaskResponse response = new TaskResponse(taskId, "Updated Task",
                LocalDateTime.now(), request.executeDateTime());
        when(taskService.updateTask(eq(taskId), any(TaskUpdateRequest.class))).thenReturn(response);

        // when
        mockMvc.perform(put("/api/v1/task/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.name").value("Updated Task"));

        // then
    }

    @Test
    public void testUpdateTaskNotFound() throws Exception {
        // given
        Long taskId = 999L;
        TaskUpdateRequest request = new TaskUpdateRequest("Updated Task",
                LocalDateTime.now().plusDays(10L));
        when(taskService.updateTask(eq(taskId), any(TaskUpdateRequest.class)))
                .thenThrow(new TaskNotFoundException(taskId));

        // when
        mockMvc.perform(put("/api/v1/task/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());

        // then
    }

    @Test
    public void testUpdateTaskValidationError() throws Exception {
        // given
        TaskUpdateRequest request = new TaskUpdateRequest("",
                LocalDateTime.now().plusDays(5L));

        // when
        mockMvc.perform(put("/api/v1/task/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());

        // then
    }

    @Test
    public void testDeleteTaskSuccess() throws Exception {
        // given
        Long taskId = 1L;
        when(taskService.deleteTask(taskId)).thenReturn(taskId);

        // when
        mockMvc.perform(delete("/api/v1/task/{id}", taskId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(taskId));

        // then
        verify(taskService, times(1)).deleteTask(taskId);
    }

    @Test
    public void testDeleteTaskNotFound() throws Exception {
        // given
        Long taskId = 999L;
        when(taskService.deleteTask(taskId)).thenThrow(new TaskNotFoundException(taskId));

        // when
        mockMvc.perform(delete("/api/v1/task/{id}", taskId))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());

        // then
    }
}