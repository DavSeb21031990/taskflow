package com.dvv.taskflow.infra;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TaskMetrics {

    private final MeterRegistry meterRegistry;

    public void incremetCreatedTasks(){
        Counter.builder("taskflow.tasks.created")
        .description("Tareas creadas")
        .register(meterRegistry)
        .increment();
    }

}
