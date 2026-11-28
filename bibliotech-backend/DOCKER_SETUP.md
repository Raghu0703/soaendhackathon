# Docker Compose Setup

## Start the stack

Run these commands from `bibliotech-backend` in Command Prompt or PowerShell:

```cmd
copy .env.example .env
docker compose up --build -d
docker compose ps
```

Wait until all services show `healthy` in `docker compose ps`. The MySQL data is kept in the named `mysql_data` volume when containers are stopped.

The example `.env` values are for local development only. Change the MySQL password and JWT secret before using this setup outside a trusted local machine. The same JWT secret is passed to Auth Service and the API Gateway.

## Browser URLs

Compose publishes on alternate host ports so it can coexist with locally running services:

| Service | Health | API documentation / dashboard |
| --- | --- | --- |
| Eureka | http://localhost:18761/actuator/health | http://localhost:18761 |
| Auth | http://localhost:18081/actuator/health | http://localhost:18081/swagger-ui.html |
| Books | http://localhost:18082/actuator/health | http://localhost:18082/swagger-ui.html |
| Rentals | http://localhost:18083/actuator/health | http://localhost:18083/swagger-ui.html |
| Fines | http://localhost:18084/actuator/health | http://localhost:18084/swagger-ui.html |
| Notifications | http://localhost:18085/actuator/health | http://localhost:18085/swagger-ui.html |
| API Gateway | http://localhost:18088/actuator/health | Routes API requests to the services |

Open the Eureka dashboard to see registered service instances. Each business service has its own Swagger UI and OpenAPI document at `/v3/api-docs` on its listed port.

## Command-line API checks

From Command Prompt, run:

```cmd
api-tests.cmd
```

This checks all seven health endpoints, the five OpenAPI documents, registration and login through the gateway, and an authenticated books request. It prints a `[PASS]` or `[FAIL]` for each check and returns a non-zero exit code if any check fails.

To inspect logs or stop the stack:

```cmd
docker compose logs -f
docker compose down
```

`docker compose down -v` also deletes the persistent MySQL data volume; use it only when you intend to reset the local databases.