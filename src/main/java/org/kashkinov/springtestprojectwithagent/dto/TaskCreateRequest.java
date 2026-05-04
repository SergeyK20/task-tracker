package org.kashkinov.springtestprojectwithagent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Запрос на создание задачи")
public record TaskCreateRequest(
        @NotBlank(message = "Название задачи не должно быть пустым")
        @Schema(description = "Название задачи", example = "Сделать зарядку")
        String name,

        @NotNull(message = "Дата и время выполнения задачи обязательны")
        @Future(message = "Дата выполнения должна быть в будущем")
        @Schema(description = "Дата и время выполнения задачи", example = "2026-06-15T10:00:00")
        LocalDateTime executeDateTime
) {
}
