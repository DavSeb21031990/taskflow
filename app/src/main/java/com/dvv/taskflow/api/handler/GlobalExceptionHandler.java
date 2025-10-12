package com.dvv.taskflow.api.handler;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.dvv.taskflow.api.dto.ErrorResponse;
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
        List<String> details = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation error", details, ex, req);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> onConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(err -> err.getPropertyPath() + ": " + err.getMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Constraint violation", details, ex, req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> onNotFound(NotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Not found", List.of(), ex, req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> onMissingStatic(NoResourceFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Not found", List.of(), ex, req);
    }

    @ExceptionHandler(DuplicateTaskException.class)
    public ResponseEntity<ErrorResponse> onDuplicate(DuplicateTaskException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Conflict", List.of(), ex, req);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> onBusiness(BusinessException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Business error", List.of(), ex, req);
    }

    @ExceptionHandler(Exception.class)

    public ResponseEntity<ErrorResponse> onGeneric(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", List.of(), ex, req);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, List<String> details, Exception ex,
            HttpServletRequest req) {
        String path = req.getRequestURI();
        String client = req.getRemoteAddr();
        String message = ex.getMessage();
        ErrorResponse response = new ErrorResponse(Instant.now(), status.value(), error, message, path, details);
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
