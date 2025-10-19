package com.dvv.taskflow.api;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.net.URI;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dvv.taskflow.api.dto.TaskInstanceDto;
import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;
import com.dvv.taskflow.service.TaskInstanceService;

import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/tasks/instances")
public class TaskInstanceController {

    private static final Logger log = LoggerFactory.getLogger(TaskInstanceController.class);
    private final TaskInstanceService taskInstanceService;

    @Timed(value = "api.tasks.create", description = "Tiempo creacion de tareas")
    @PostMapping
    public ResponseEntity<TaskInstance> create(@RequestBody @Valid TaskInstanceDto request) {

        if ("boom".equalsIgnoreCase(request.type())) {
            throw new RuntimeException("Simulated failure");
        }

        TaskInstance inst = new TaskInstance();
        inst.setDefinitionId(request.definitionId());
        inst.setPayloadJson(request.payloadJson());
        inst.setIdempotencyKey(request.idempotencyKey());
        inst.setPriority(request.priority() == null ? 5 : request.priority());
        if (request.scheduledAt() != null && !request.scheduledAt().isBlank()) {
            try {
                inst.setScheduledAt(Instant.parse(request.scheduledAt()));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("scheduledAt must be in ISO-8601 format");
            }
        }
        inst.setCreatedBy(request.createdBy());
        inst.setStatus(TaskStatus.PENDING);
        TaskInstance saved = taskInstanceService.create(inst);
        log.info("Nueva tarea creada", kv("requestId", MDC.get("requestId")), kv("id", saved.getId()));
        return ResponseEntity.created(URI.create("/api/v1/tasks/instances/" + saved.getId())).body(saved);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TaskInstance>> getTaskInstancePending(@RequestParam @Min(1) @Max(1000) Integer limit) {
        return ResponseEntity.ok(this.taskInstanceService.findPending(limit));
    }

}
