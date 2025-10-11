package com.dvv.taskflow.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "task_definitions")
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
    private LocalDateTime createdAt;

}