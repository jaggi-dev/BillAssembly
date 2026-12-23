COMPOSE = docker compose -f infra/compose/docker-compose.yml

.PHONY: up down logs psql health

up:
	$(COMPOSE) up -d --build --wait

down:
	$(COMPOSE) down

logs:
	$(COMPOSE) logs -f --tail=100 $(s)

psql:
	$(COMPOSE) exec postgres psql -U postgres -d billassembly

health:
	@$(COMPOSE) ps --format 'table {{.Service}}\t{{.Status}}'
	@echo
	@fail=0; \
	check() { name=$$1; shift; if "$$@" >/dev/null 2>&1; then echo "OK    $$name"; else echo "FAIL  $$name"; fail=1; fi; }; \
	check postgres $(COMPOSE) exec -T postgres pg_isready -U postgres -d billassembly; \
	check redis    $(COMPOSE) exec -T redis redis-cli ping; \
	check kafka    $(COMPOSE) exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list; \
	check kafka-ui curl -fsS http://localhost:8080/actuator/health; \
	check adminer  curl -fsS http://localhost:8088; \
	check merchant-service curl -fsS http://localhost:8081/actuator/health; \
	check payment-service curl -fsS http://localhost:8082/actuator/health; \
	check admin-console curl -fsS http://localhost:3000; \
	exit $$fail
