package com.dvv.taskflow.api.handler;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String requestId,
        Map<String, Object> details) {
    public static ErrorResponse of(int status, String error, String message, String path, String requesdtId) {
        return new ErrorResponse(
                Instant.now(),
                status,
                error,
                message,
                path,
                requesdtId,
                null);
    }

    public static ErrorResponse of(int status, String error, String message, String path, String requestId,
            Map<String, Object> details) {
        return new ErrorResponse(
                Instant.now(),
                status,
                error,
                message,
                path,
                requestId,
                details);
    }
}
