package com.dvv.taskflow;

import static org.junit.Assert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

import java.time.Instant;

import org.hamcrest.Matcher;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.junit.jupiter.Container;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.dvv.taskflow.domain.TaskDefinition;
import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;
import com.dvv.taskflow.repository.TaskDefinitionRepository;
import com.dvv.taskflow.repository.TaskInstanceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.std.StdKeySerializers.Dynamic;

@Testcontainers
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TaskflowJdbcIntegrationTest {

    @Container
    static PostgreSQLContainer<?> pg = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("taskflow")
            .withUsername("taskflow")
            .withPassword("taskflow");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", pg::getJdbcUrl);
        registry.add("spring.datasource.username", pg::getUsername);
        registry.add("spring.datasource.password", pg::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
    }

    @Autowired
    TaskDefinitionRepository defRepo;
    @Autowired
    TaskInstanceRepository instRepo;
    @Autowired
    ObjectMapper mapper;

    @BeforeEach
    void clean() {
        defRepo.deleteAll();
        instRepo.deleteAll();
    }

    @Test
    @DisplayName("Flyway migra OK, se guarda Definition e Instance con JSONB y se consultan")
    void flywayAndCrud_ok() {

        TaskDefinition def = new TaskDefinition();
        def.setType("io.http.call");
        def.setDescription("Llamada HTTP simulada");
        def.setMaxRetries(3);
        def.setTimeoutSeconds(30);
        def.setConcurrencyGroup("IO");
        TaskDefinition savedDef = defRepo.save(def);
        Assertions.assertNotNull(savedDef.getId());
        Assertions.assertTrue(defRepo.findByType("io.http.call").isPresent());

        ObjectNode payload = mapper.createObjectNode()
                .put("url", "https://example.org/api")
                .put("method", "GET");

        TaskInstance inst = new TaskInstance();
        inst.setDefinitionId(savedDef.getId());
        inst.setPayloadJson(payload);
        inst.setIdempotencyKey("abc-123");
        inst.setPriority(5);
        inst.setStatus(TaskStatus.PENDING);
        inst.setCreatedBy("test");
        TaskInstance savedInst = instRepo.save(inst);

        Assertions.assertNotNull(savedInst.getId());

        long pendingCount = instRepo.countByStatus(TaskStatus.PENDING);
        Assertions.assertEquals(pendingCount, 1);
        ;
        Assertions.assertTrue(instRepo.findDueScheduled(Instant.now(), 10).isEmpty());

    }

}
