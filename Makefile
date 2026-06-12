# ──────────────────────────────────────────────────────────────────────────────
# FinTrack — developer shortcuts
# Usage: make <target>
# ──────────────────────────────────────────────────────────────────────────────

.PHONY: up down build logs ps clean nuke

## Start the entire stack (builds images if missing)
up:
	docker compose up -d

## Start and force-rebuild all images (use after code changes)
build:
	docker compose up -d --build

## Stop all containers (data volumes are preserved)
down:
	docker compose down

## Stop and delete all containers AND volumes (full reset)
nuke:
	docker compose down -v --remove-orphans

## Tail logs for all services
logs:
	docker compose logs -f

## Tail logs for a specific service: make logs-user
logs-%:
	docker compose logs -f $*

## Show running containers and their health status
ps:
	docker compose ps

## Remove dangling images (free up disk space after many builds)
clean:
	docker image prune -f

## Quick smoke-test: hit each service's health endpoint
health:
	@echo "--- Infrastructure ---"
	@curl -sf http://localhost:8761/actuator/health | python3 -m json.tool 2>/dev/null || echo "eureka:  DOWN"
	@curl -sf http://localhost:8080/actuator/health | python3 -m json.tool 2>/dev/null || echo "gateway: DOWN"
	@echo "--- Microservices ---"
	@curl -sf http://localhost:8081/actuator/health | python3 -m json.tool 2>/dev/null || echo "user:         DOWN"
	@curl -sf http://localhost:8082/actuator/health | python3 -m json.tool 2>/dev/null || echo "transaction:  DOWN"
	@curl -sf http://localhost:8083/actuator/health | python3 -m json.tool 2>/dev/null || echo "budget:       DOWN"
	@curl -sf http://localhost:8084/actuator/health | python3 -m json.tool 2>/dev/null || echo "notification: DOWN"
	@echo "--- Auth ---"
	@curl -sf http://localhost:8180/realms/fintrack | python3 -m json.tool 2>/dev/null || echo "keycloak: DOWN"
