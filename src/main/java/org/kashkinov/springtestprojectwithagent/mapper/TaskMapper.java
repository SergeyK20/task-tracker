package org.kashkinov.springtestprojectwithagent.mapper;

import org.kashkinov.springtestprojectwithagent.dto.TaskCreateRequest;
import org.kashkinov.springtestprojectwithagent.dto.TaskResponse;
import org.kashkinov.springtestprojectwithagent.dto.TaskUpdateRequest;
import org.kashkinov.springtestprojectwithagent.model.Task;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TaskMapper {

    public Task toTask(TaskCreateRequest request) {
        Task task = new Task();
        task.setName(request.name());
        task.setCreateDate(LocalDateTime.now());
        task.setExecuteDate(request.executeDateTime());
        return task;
    }

    public TaskResponse toTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getName(),
                task.getCreateDate(),
                task.getExecuteDate()
        );
    }

    public void updateTaskFromRequest(Task task, TaskUpdateRequest request) {
        task.setName(request.name());
        task.setExecuteDate(request.executeDateTime());
    }
}
