package com.dvv.taskflow.api.dto;

import com.dvv.taskflow.api.validation.ValidSchedule;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@ValidSchedule
public record TaskDefinitionDto(
        @NotBlank String type,
        @Size(max = 500) String description,
        @Min(value = 0) @Max(value = 10) Integer maxRetries,
        @Min(value = 5) @Max(value = 3600) Integer timeoutSeconds,
        String cronExpr,
        Long fixedRateMs,
        String concurrencyGroup) {
}