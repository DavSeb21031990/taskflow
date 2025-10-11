package com.dvv.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.repository.TaskDefinitionRepository;
import com.dvv.taskflow.repository.TaskInstanceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class TaskInstanceServiceTest {

    @Test
    void creainstanciaConDefaultsYValidaciones() {
        var instRepo = mock(TaskInstanceRepository.class);
        var defRepo = mock(TaskDefinitionRepository.class);
        when(defRepo.findById(1L)).thenReturn(Optional.of(new TaskDefinition()));
        when(instRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        var service = new TaskInstanceService(instRepo, defRepo);

        ObjectNode json = new ObjectMapper().createObjectNode().put("param", "val");
        TaskInstance inst = new TaskInstance();
        inst.setDefinitionId(1L);
        inst.setPayloadJson(json);

        var saved = service.create(inst);

        assertEquals(5, saved.getPriority());
        assertNotNull(saved.getStatus());
        assertNotNull(saved.getCreatedAt());
    }

}
