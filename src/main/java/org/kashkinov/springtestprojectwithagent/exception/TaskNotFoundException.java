package org.kashkinov.springtestprojectwithagent.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(Long id) {
        super("Задача с id %d не найдена".formatted(id));
    }
}
