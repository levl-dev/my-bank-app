# My Bank App

Multi-module Spring Boot application for a simple online bank (accounts, cash operations, transfers, notifications).

Project modules:
- config-server
- discovery-server
- gateway-service
- front-ui
- accounts-service
- cash-service
- transfer-service
- notifications-service

## Tech Stack

- Java 21
- Spring Boot 3.3.5
- Spring Cloud Config
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Security
- OAuth2 Client
- OAuth2 Resource Server
- JWT
- Thymeleaf
- Spring Data JPA
- PostgreSQL
- Keycloak
- Spring Cloud Contract
- Testcontainers
- Maven
- Docker Compose

## Build

```bash
mvn clean package
```

Executable jars will be generated in module target directories.

## Requirements

- Java 21
- Maven
- Docker Desktop (for Docker run)

## Run with Docker

Build and start all services:

```bash
mvn clean package
docker compose up --build
```

Stop:

```bash
docker compose down
```

Remove containers and volumes (PostgreSQL data):

```bash
docker compose down -v
```

Services and ports:
- config-server :8888
- discovery-server (Eureka) :8761
- gateway-service :8085
- front-ui :8080
- accounts-service :8081
- cash-service :8082
- transfer-service :8083
- notifications-service :8084
- postgres :5433 (host) -> 5432 (container)
- keycloak :8089 (host) -> 8080 (container)

PostgreSQL schemas: accounts, cash, transfer, notifications.

Keycloak realm: my-bank (imported from docker/keycloak/realm).

## Run Locally from IDE

PostgreSQL and Keycloak must be available.

Start order:
1. config-server
2. discovery-server
3. accounts-service
4. cash-service
5. transfer-service
6. notifications-service
7. gateway-service
8. front-ui

## URLs

- front-ui: http://localhost:8080
- Eureka: http://localhost:8761
- Keycloak: http://localhost:8089
- gateway: http://localhost:8085
- config-server: http://localhost:8888

Keycloak admin console: http://localhost:8089/admin

## Credentials

Application users (realm my-bank):
- ivan / password
- petr / password
- anna / password

Keycloak admin:
- admin / admin

PostgreSQL (Docker):
- user: admin
- password: 123456
- database: my_bank

## Tests

```bash
mvn clean package
```

Run tests per module:

```bash
mvn -pl accounts-service test
mvn -pl cash-service test
mvn -pl transfer-service test
mvn -pl notifications-service test
```

Test types:
- unit tests (JUnit 5, Mockito)
- Spring Cloud Contract: cash-service consumer vs accounts-service provider (deposit contract)
- Testcontainers: accounts-service integration test with PostgreSQL
