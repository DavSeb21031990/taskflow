package com.dvv.taskflow.api;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.dvv.taskflow.api.dto.TaskDefinitionDto;
import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.service.TaskDefinitionService;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = TaskDefinitionController.class)
public class TaskDefinitionControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    TaskDefinitionService taskDefinitionService;

    @Test
    void createDefinition_ok() throws Exception {
        TaskDefinition saved = new TaskDefinition();
        saved.setId(1L);
        saved.setType("io.http.call");
        saved.setMaxRetries(3);
        saved.setTimeoutSeconds(30);
        when(taskDefinitionService.create(ArgumentMatchers.any())).thenReturn(saved);

        TaskDefinitionDto dto = new TaskDefinitionDto("io.htto.call", "desc", 3, 30, null, null, "IO");
        mvc.perform(post("/api/v1/tasks/definitions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("io.http.call"));

    }

    @Test
    void validaCamposrequeridos_badRequest() throws Exception {
        TaskDefinitionDto dto = new TaskDefinitionDto("", "desc", 3, 30, null, null, null);
        mvc.perform(post("/api/v1/tasks/definitions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

}
