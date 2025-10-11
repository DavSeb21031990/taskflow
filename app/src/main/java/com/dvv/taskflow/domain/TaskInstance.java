package com.dvv.taskflow.domain;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;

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
@Table(name = "task_instances")
public class TaskInstance {

    @Id
    private Long id;

    private Long definitionId;
    private JsonNode payloadJson;
    private String idempotencyKey;
    private Instant scheduledAt;
    private Integer priority;
    private TaskStatus status;
    private String createdBy;
    private Instant createdAt;

}