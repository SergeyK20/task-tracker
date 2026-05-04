package org.kashkinov.springtestprojectwithagent.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Объект получения случайного числа")
public record RandomResponse(
        @Schema(description = "Возвращенное рандомное число",
                example = "43"
        )
        int value
) {
}