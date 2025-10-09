CREATE TABLE IF NOT EXISTS task_definition(
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    cron_expr VARCHAR(100),
    fixed_rate_ms BIGINT,
    max_retries INT NOT NULL DEFAULT 3 CHECK(max_retries >= 0 AND max_retries <= 10),
    timeout_seconds INT NOT NULL DEFAULT 120 CHECK(timeout_seconds BETWEEN 5 AND 3600),
    concurrency_group VARCHAR(50) NOT NULL DEFAULT 'DEFAULT',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
  );

  CREATE TABLE IF NOT EXISTS task_instance(
    id BIGSERIAL PRIMARY KEY,
    definition_id BIGINT NOT NULL REFERENCES task_definition(id) ON DELETE CASCADE,
    payload_json JSONB NOT NULL,
    idempotency_key VARCHAR(120),
    scheduled_at TIMESTAMP,
    priority INT NOT NULL DEFAULT 5 CHECK(priority BETWEEN 1 AND 10),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
  );

-- Idempotencia simple por definición + clave:
CREATE UNIQUE INDEX IF NOT EXISTS uq_instance_def_idem
ON task_instance(definition_id, idempotency_key)
WHERE idempotency_key IS NOT NULL;
-- Indices de uso frecuente:
CREATE INDEX IF NOT EXISTS idx_instance_status ON task_instance(status);
CREATE INDEX IF NOT EXISTS idx_instance_scheduled_at ON task_instance(scheduled_at);
CREATE INDEX IF NOT EXISTS idx_instance_priority ON task_instance(priority);

