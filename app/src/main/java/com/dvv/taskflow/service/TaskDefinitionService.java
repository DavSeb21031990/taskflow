package com.dvv.taskflow.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.repository.TaskDefinitionRepository;
import com.dvv.taskflow.service.exception.BusinessException;
import com.dvv.taskflow.service.exception.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskDefinitionService {

    private final TaskDefinitionRepository repository;

    public TaskDefinition create(TaskDefinition def) {

        if (this.repository.findByType(def.getType()).isPresent()) {
            throw new BusinessException("Ya existe un tipo de tarea con nombre: " + def.getType());
        }

        validateDefinition(def);

        if (def.getCreatedAt() == null) {
            def.setCreatedAt(Instant.now());
        }

        return this.repository.save(def);

    }

    public List<TaskDefinition> listAll() {
        return this.repository.findByAllOrderByCreatedAtDesc();
    }

    public TaskDefinition getByType(String defType) {
        return this.repository.findByType(defType)
                .orElseThrow(() -> new NotFoundException("TaskDefinition", defType));
    }

    private void validateDefinition(TaskDefinition def) {
        if (def.getType() == null || def.getType().isBlank()) {
            throw new BusinessException("El tipo de tarea es obligatorio");

        }
        if (def.getMaxRetries() != null && (def.getMaxRetries() < 0 || def.getMaxRetries() > 10)) {
            throw new BusinessException("El numero maximo de reintentos debe estar entre 0 y 10");

        }
        if (def.getTimeoutSeconds() != null && (def.getTimeoutSeconds() < 10 || def.getTimeoutSeconds() > 3600)) {
            throw new BusinessException("El tiempo de espera debe estar entre 10 y 3600 segundos");

        }
    }

}
