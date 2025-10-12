package com.dvv.taskflow.domain;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "task_definition")
public class TaskDefinition {

    @Id
    private Long id;

    private String type;
    private String description;
    private String cronExpr;
    private Long fixedRateMs;
    private Integer maxRetries;
    private Integer timeoutSeconds;
    private String concurrencyGroup;
    private Instant createdAt;

}