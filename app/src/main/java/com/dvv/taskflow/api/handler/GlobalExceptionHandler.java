package com.dvv.taskflow.api.handler;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.dvv.taskflow.service.exception.BusinessException;
import com.dvv.taskflow.service.exception.DuplicateTaskException;
import com.dvv.taskflow.service.exception.NotFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> onValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, Object> details = ex.getBindingResult().getFieldErrors()
                .stream()
                .collect(Collectors.toMap(f -> f.getField(), f -> f.getDefaultMessage(), (a, b) -> a));
        return build(HttpStatus.BAD_REQUEST, "Validation error", details, ex, req);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> onConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        Map<String, Object> details = ex.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(f -> f.getPropertyPath().toString(), f -> f.getMessage(), (a, b) -> a));
        return build(HttpStatus.BAD_REQUEST, "Constraint violation", details, ex, req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> onNotFound(NotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Not found", Map.of(), ex, req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> onMissingStatic(NoResourceFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Not found", Map.of(), ex, req);
    }

    @ExceptionHandler(DuplicateTaskException.class)
    public ResponseEntity<ErrorResponse> onDuplicate(DuplicateTaskException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Conflict", Map.of(), ex, req);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> onBusiness(BusinessException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Business error", Map.of(), ex, req);
    }

    @ExceptionHandler(Exception.class)

    public ResponseEntity<ErrorResponse> onGeneric(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", Map.of(), ex, req);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, Map<String, Object> details,
            Exception ex,
            HttpServletRequest req) {
        String path = req.getRequestURI();
        String client = req.getRemoteAddr();
        String message = ex.getMessage();

        log.warn("Error de validación",
                kv("path", req.getRequestURI()),
                kv("errors", details),
                kv("requestId", MDC.get("requestId")));

        ErrorResponse response = new ErrorResponse(Instant.now(), status.value(), error, message, path,
                MDC.get("requestId"), details);
        Map<String, Object> context = Map.of(
                "path", path,
                "status", status.value(),
                "errorType", error,
                "message", message,
                "client", client);
        if (status.is5xxServerError()) {
            log.error("API_ERROR", context, ex);
        } else {
            log.warn("API_WARNING", context);
        }
        return ResponseEntity.status(status).body(response);
    }

}
