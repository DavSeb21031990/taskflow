package com.dvv.taskflow.service.exception;

public class NotFoundException extends BusinessException {
    public NotFoundException(String entity, Object id) {
        super("entity con id " + id + " no encontradó");
    }

}
