#!/usr/bin/env bash
set -euo pipefail
docker compose -f docker/docker-compose.dev.yml up -d
docker compose -f docker/docker-compose.dev.yml ps
