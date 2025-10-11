package com.dvv.taskflow.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dvv.taskflow.api.dto.TaskDefinitionDto;
import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.service.TaskDefinitionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/tasks/definitions")
public class TaskDefinitionController {

    private final TaskDefinitionService taskDefinitionService;

    @PostMapping
    public ResponseEntity<TaskDefinition> create(@RequestBody @Valid TaskDefinitionDto request) {
        TaskDefinition def = new TaskDefinition();
        def.setType(request.type());
        def.setDescription(request.description());
        def.setMaxRetries(request.maxRetries() == null ? 3 : request.maxRetries());
        def.setTimeoutSeconds(request.timeoutSeconds() == null ? 120 : request.timeoutSeconds());
        def.setCronExpr(request.cronExpr());
        def.setFixedRateMs(request.fixedRateMs());
        def.setConcurrencyGroup(request.concurrencyGroup() == null ? "DEFAULT" : request.concurrencyGroup());
        TaskDefinition saved = this.taskDefinitionService.create(def);
        return ResponseEntity.created(URI.create("/api/v1/tasks/definitions/" + saved.getId())).body(saved);
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(this.taskDefinitionService.listAll());
    }

}
