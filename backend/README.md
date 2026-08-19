# Backend

Spring Boot 4.1 API (`com.cityroute`). Java 21. MySQL 8.4 comes from the
Compose file in the repository root.

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
cd ..
docker compose up -d
cd backend
./mvnw spring-boot:run
```

Listens on http://localhost:8080. Flyway needs
`spring-boot-flyway` as well as `flyway-core` (Boot 4 will not migrate
with the core jar alone).

Env and ports: [docs/configuration.md](../docs/configuration.md).
How to test: [docs/testing.md](../docs/testing.md).
Packages: [docs/architecture.md](../docs/architecture.md).
Cloud VM: [docs/deploy.md](../docs/deploy.md).
