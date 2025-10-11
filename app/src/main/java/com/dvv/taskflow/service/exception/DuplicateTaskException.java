package com.dvv.taskflow.service.exception;

public class DuplicateTaskException extends BusinessException {
    public DuplicateTaskException(String key) {
        super("Ya existe una clave con la clave de idempotencia: " + key);
    }
}