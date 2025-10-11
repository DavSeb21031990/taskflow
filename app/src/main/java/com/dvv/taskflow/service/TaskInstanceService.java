package com.dvv.taskflow.service;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DuplicateKeyException;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;
import com.dvv.taskflow.repository.TaskDefinitionRepository;
import com.dvv.taskflow.repository.TaskInstanceRepository;
import com.dvv.taskflow.service.exception.BusinessException;
import com.dvv.taskflow.service.exception.NotFoundException;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskInstanceService {

    private final TaskInstanceRepository repository;
    private final TaskDefinitionRepository taskDefRepository;

    public TaskInstance create(TaskInstance inst) {
        this.taskDefRepository.findById(inst.getDefinitionId())
                .orElseThrow(() -> new NotFoundException("TaskDefinition", inst.getDefinitionId()));

        validateInstance(inst);

        if (inst.getIdempotencyKey() != null) {
            boolean exists = this.repository.findByStatusOrderByPriority(TaskStatus.PENDING, 100)
                    .stream()
                    .anyMatch(i -> i.getIdempotencyKey() != null
                            && i.getIdempotencyKey().equals(inst.getIdempotencyKey()));
            if (exists) {
                throw new DuplicateKeyException(inst.getIdempotencyKey());
            }
        }

        if (inst.getPriority() == null) {
            inst.setPriority(5);
        }

        if (inst.getStatus() == null) {
            inst.setStatus(TaskStatus.PENDING);
        }

        if (inst.getCreatedAt() == null) {
            inst.setCreatedAt(Instant.now());
        }

        return repository.save(inst);

    }

    private void validateInstance(TaskInstance inst) {
        if (inst.getPayloadJson() == null) {
            throw new BusinessException("El PayloadJson es obligatorio");
        }
        if (inst.getDefinitionId() == null) {
            throw new BusinessException("Debe especificar la definición asociada");
        }
    }

    public List<TaskInstance> findPending(int limit) {
        return repository.findByStatusOrderByPriority(TaskStatus.PENDING, limit);
    }

}
