package org.kashkinov.springtestprojectwithagent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Запрос на обновление задачи")
public record TaskUpdateRequest(
        @Schema(description = "Название задачи", example = "Обновлённая задача")
        @NotBlank(message = "Название задачи не может быть пустым")
        String name,

        @Schema(description = "Дата и время завершения задачи")
        @NotNull(message = "Дата завершения не может быть пустой")
        LocalDateTime executeDateTime
) {
}
