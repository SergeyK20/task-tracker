package org.kashkinov.springtestprojectwithagent.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Объект получения задачи")
public record TaskResponse(
        @Schema(description = "ID задачи", example = "1")
        Long id,

        @Schema(description = "Название задачи",
                example = "Сделать зарядку")
        String name,

        @Schema(description = "Дата и время создания задачи"
                // todo:: привести пример даты
        )
        LocalDateTime createdDateTime,

        @Schema(description = "Дата и время завершения задачи"
                // todo:: привести пример даты
        )
        LocalDateTime estimatedEndDate
) {
}
