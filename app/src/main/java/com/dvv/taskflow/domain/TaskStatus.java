package com.dvv.taskflow.domain;

import lombok.Getter;

@Getter
public enum TaskStatus {
    PENDING,
    RUNNING,
    SUCESS,
    FAILED,
    RETRYING,
    CANCELLED
}