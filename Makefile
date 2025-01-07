compose-up:
	@echo "mulai"
	docker compose up -d --force-recreate
	@echo "ok"

compose-down:
	@echo "mulai"
	docker compose down
	@echo "ok"

clean-install-mvnw:
	@echo "mulai"
	./mvnw clean install
	@echo "ok"
run-sb-mvnw:
	@echo "mulai"
	./mvnw spring-boot:run
	@echo "ok"

flyway-migrate-mvnw:
	@echo "mulai"
	./mvnw flyway:migrate -Dflyway.configFiles=flyway.conf
	@echo "ok"