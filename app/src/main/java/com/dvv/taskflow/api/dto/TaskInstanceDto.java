package com.dvv.taskflow.api.dto;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskInstanceDto(
        @NotBlank(message = "{notBlank}") String type,
        @NotNull Long definitionId,
        @NotNull JsonNode payloadJson,
        @Size(max = 120) String idempotencyKey,

        @Min(value = 1, message = "{Min}") @Max(value = 10, message = "{Max}") Integer priority,

        @Size(max = 500, message = "{Size}") String description,

        String scheduledAt,
        String createdBy) {
}
