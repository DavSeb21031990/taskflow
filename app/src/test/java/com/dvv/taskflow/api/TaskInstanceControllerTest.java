package com.dvv.taskflow.api;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.dvv.taskflow.api.dto.TaskInstanceDto;
import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;
import com.dvv.taskflow.service.TaskInstanceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(controllers = TaskInstanceController.class)
public class TaskInstanceControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    TaskInstanceService taskInstanceService;

    @Test
    void createInstance_ok() throws Exception {

        ObjectNode payload = objectMapper.createObjectNode().put("url", "http://example.org").put("method", "GET");

        TaskInstance saved = new TaskInstance();
        saved.setId(10L);
        saved.setDefinitionId(1L);
        saved.setPayloadJson(payload);
        saved.setStatus(TaskStatus.PENDING);
        when(taskInstanceService.create(ArgumentMatchers.any())).thenReturn(saved);

        TaskInstanceDto dto = new TaskInstanceDto(null, 1L, payload, "idem-1", 5, null, "2025-10-11T15:30:00Z", "tester");
        mvc.perform(post("/api/v1/tasks/instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/tasks/instances/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.definitionId").value(1));

    }

    @Test
    void validaPayloadYDefinition_badRequest() throws Exception {
        ObjectNode payload = null;
        TaskInstanceDto dto = new TaskInstanceDto(null, null, payload, null, null, null, null, null);

        mvc.perform(post("/api/v1/tasks/instances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

}
