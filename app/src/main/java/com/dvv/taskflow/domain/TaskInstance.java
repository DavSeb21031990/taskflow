package com.dvv.taskflow.domain;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "task_instance")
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