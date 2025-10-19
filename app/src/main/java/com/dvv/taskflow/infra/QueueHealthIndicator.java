package com.dvv.taskflow.infra;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class QueueHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        boolean queueUp = checkQueue();
        return queueUp ?
        Health.up().withDetail("queue", "ok").build() :
        Health.down().withDetail("queue", "not reachable").build();
    }

    private boolean checkQueue() {
        return true;
    }

}
