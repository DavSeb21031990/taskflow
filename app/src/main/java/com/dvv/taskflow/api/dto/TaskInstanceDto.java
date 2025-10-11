package com.dvv.taskflow.api.dto;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskInstanceDto(
                @NotNull Long definitionId,
                @NotNull JsonNode payloadJson,
                @Size(max = 120) String idempotencyKey,
                Integer priority,
                String scheduledAt,
                String createdBy) {
}
