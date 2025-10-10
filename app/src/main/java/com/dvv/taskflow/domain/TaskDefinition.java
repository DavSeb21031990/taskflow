package com.dvv.taskflow.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String type;

    @Column(length = 500)
    private String description;

    @Column(length = 100)
    private String cronExpr;

    private Long fixedRateMs;

    @Column(nullable = false)
    private Integer maxRetries;

    @Column(nullable = false)
    private Integer timeoutSeconds;

    @Column(nullable = false)
    private String concurrencyGroup;

    @Column(nullable = false)
    private LocalDateTime createdAt;

}