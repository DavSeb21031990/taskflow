package com.dvv.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.repository.TaskDefinitionRepository;
import com.dvv.taskflow.service.exception.BusinessException;

class TaskDefinitionServiceTest {

    @Test
    void noDebePermitirDuplicados() {
        var repo = mock(TaskDefinitionRepository.class);
        when(repo.findByType("duplicado")).thenReturn(Optional.of(new TaskDefinition()));

        var service = new TaskDefinitionService(repo);
        TaskDefinition taskDef = new TaskDefinition();
        taskDef.setType("duplicado");

        assertThrows(BusinessException.class, () -> service.create(taskDef), "Ya existe una tarea con ese tipo");
    }
}