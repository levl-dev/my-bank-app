# My Bank App

Multi-module Spring Boot application for a simple online bank (accounts, cash operations, transfers, notifications).

Project modules:

- notification-api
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
- Apache Kafka
- Spring Kafka
- Spring Boot Actuator
- Micrometer Tracing
- Prometheus
- Grafana
- Zipkin
- ELK
- Keycloak
- Spring Cloud Contract
- Testcontainers
- Maven
- Docker Compose
- Kubernetes
- Helm

## Kafka Notifications

Notifications are sent without REST through Kafka topic `bank.notifications`; failed poison records are retried and then published to `bank.notifications.DLT`:

`Accounts/Cash/Transfer -> outbox -> bank.notifications -> Notifications -> PostgreSQL`

Accounts, Cash and Transfer publish `NotificationMessage` JSON with `recipientLogin`, `type` and `message` fields. The Notifications service consumes messages with `@KafkaListener` and consumer group `notifications-service`. The main Kafka settings are `SPRING_KAFKA_BOOTSTRAP_SERVERS` and `APP_KAFKA_NOTIFICATION_TOPIC`.

Kafka interaction uses at-least-once delivery. Notifications continues from the committed Kafka offset after restart; duplicate processing is theoretically possible.

## Build

```bash
mvn clean package
```

Executable jars will be generated in module target directories.

## Requirements

- Java 21
- Maven
- Docker Desktop
- kubectl
- Helm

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
- postgres :5433 (host) -> 5432 (container)
- keycloak :8089 (host) -> 8080 (container)

PostgreSQL schemas: accounts, cash, transfer, notifications.

Keycloak realm: my-bank (imported from docker/keycloak/realm).

## Run with Kubernetes and Helm

Kubernetes deployment is located in `helm/my-bank`.

Subcharts:

- postgres
- kafka
- keycloak
- accounts-service
- cash-service
- transfer-service
- notifications-service
- gateway-service
- front-ui
- zipkin
- prometheus
- grafana
- elk

In Kubernetes, config-server and discovery-server are not started. Kubernetes Services/DNS are used instead of Eureka, ConfigMaps and Secrets are used instead of Spring Cloud Config.

The umbrella chart deploys a single-node Kafka 3.9.1 broker in KRaft mode. Kafka data is stored on a persistent volume, so topic messages remain available after the Kafka pod is restarted. The `bank.notifications` and `bank.notifications.DLT` topics are created during Helm install or upgrade. Notifications exposes Actuator liveness and Kafka-aware readiness probes directly on its pod port.

Build application and images:

```bash
mvn clean package

docker build -t my-bank/accounts-service:latest ./accounts-service
docker build -t my-bank/cash-service:latest ./cash-service
docker build -t my-bank/transfer-service:latest ./transfer-service
docker build -t my-bank/notifications-service:latest ./notifications-service
docker build -t my-bank/gateway-service:latest ./gateway-service
docker build -t my-bank/front-ui:latest ./front-ui
```

Check chart:

```bash
helm lint helm/my-bank
helm template my-bank helm/my-bank
```

Install:

```bash
helm install my-bank helm/my-bank -n my-bank --create-namespace
```

Check:

```bash
kubectl get pods -n my-bank
kubectl get svc -n my-bank

kubectl exec -n my-bank kafka-0 -- /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:9092 --list
```

The topic list must contain `bank.notifications` and `bank.notifications.DLT`.

Access front-ui and Keycloak:

```bash
kubectl port-forward -n my-bank svc/front-ui 30080:8080
kubectl port-forward -n my-bank svc/keycloak 30089:8080
```

URLs:

- front-ui: http://localhost:30080
- Keycloak: http://localhost:30089

## Observability

Tracing is enabled for six applications: accounts-service, cash-service, transfer-service, notifications-service, gateway-service and front-ui. HTTP calls, JDBC calls and Kafka producer/consumer calls are traced, and `traceId`/`spanId` are included in application logs.

Open Zipkin:

```bash
kubectl port-forward -n my-bank svc/zipkin 9411:9411
```

URL: http://localhost:9411

Search traces by service or span and check request chains between services.

Prometheus scrapes `/actuator/prometheus` from the same six applications. Standard HTTP/JVM metrics are available, plus business metrics:

- `bank_cash_withdrawal_failed_total` with `login`
- `bank_transfer_failed_total` with `sender` and `recipient`
- `bank_notification_failed_total` with `login`

Open Prometheus:

```bash
kubectl port-forward -n my-bank svc/prometheus 9090:9090
```

URL: http://localhost:9090

Use PromQL queries or open Alerts. Configured alerts:

- `MyBankHighHttp5xxRate` - high HTTP 5xx ratio
- `MyBankHighHttpP95Latency` - high HTTP p95 latency
- `MyBankFailedCashWithdrawals` - at least 3 failed withdrawals since application instance start
- `MyBankFailedTransfers` - at least 3 failed transfers since application instance start
- `MyBankNotificationProcessingFailures` - at least one final notification processing failure since application instance start

Open Grafana:

```bash
kubectl port-forward -n my-bank svc/grafana 3000:3000
```

URL: http://localhost:3000

Credentials: admin / admin

Dashboards are provisioned from Helm:

- My Bank HTTP Overview (`my-bank-http`): RPS, 4xx, 5xx, p50, p95, p99
- My Bank JVM Overview (`my-bank-jvm`): heap, threads, process/system CPU, GC pause activity
- My Bank Business Metrics (`my-bank-business`): failed withdrawals by login, failed transfers by sender/recipient, notification failures by login

Applications write JSON logs to Logstash. Elasticsearch index pattern:

`my-bank-logs-*`

Logs contain `service`, `level`, `logger`, `thread`, `message`, `traceId` and `spanId`.

Open Kibana:

```bash
kubectl port-forward -n my-bank svc/kibana 5601:5601
```

URL: http://localhost:5601

For Discover, create a Data View:

- Name: My Bank Logs
- Index pattern: `my-bank-logs-*`
- Timestamp field: `@timestamp`

The same `traceId` can be searched in Zipkin and Kibana.

Applications expose `/actuator/health` and `/actuator/prometheus`. notifications-service keeps Kubernetes liveness/readiness health groups, with Kafka included in readiness.

Run Helm tests:

```bash
helm test my-bank -n my-bank
```

Check accounts data:

```bash
kubectl exec -n my-bank -it postgres-0 -- psql -U admin -d my_bank -c "select id, login, full_name, birth_date, balance from accounts.accounts;"
```

Uninstall:

```bash
helm uninstall my-bank -n my-bank
kubectl delete namespace my-bank
```

## Run Locally from IDE

PostgreSQL, Keycloak and Kafka must be available.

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
- Testcontainers: CashOutboxDispatcher producer integration test with Kafka
- Testcontainers: Notifications Kafka listener integration test with Kafka and PostgreSQL
- NotificationMessage JSON serialization/schema test
- Helm tests: PostgreSQL, Keycloak and service availability in Kubernetes

Run Helm tests after Kubernetes deployment:

```bash
helm test my-bank -n my-bank
```
