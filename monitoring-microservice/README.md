# Monitoring Microservice

> The Device Management Microservice is a Spring Boot application responsible for monitoring devices within the system.
It interacts with a PostgreSQL database to persist hourly consumption values and **synchronizes with the Device Microservice** to stay updated with device creation/updates/deletion. It also **consumes real‑time measurement data** from the Device Data Simulator.


## Contents

## Project structure
```
demo/
├── .mvn
│   └── wrapper
│       └── maven-wrapper.properties
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── demo
│   │   │               ├── config        
│   │   │               │   ├── MeasurementQueueConfig.java
│   │   │               │   ├── OverconsumptionRabbitConfig.java
│   │   │               │   ├── RabbitPublisher.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   ├── RabbitMQSyncConfig.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── controllers
│   │   │               │   └── HourlyConsumptionController.java
│   │   │               ├── dtos
│   │   │               │   ├── builders
│   │   │               │   │   ├── DeviceBuilder.java
│   │   │               │   │   └── HourlyConsumptionBuilder.java
│   │   │               │   ├── MeasurementDTO.java
│   │   │               │   ├── DeviceEventDTO.java
│   │   │               │   ├── OverconsmptionAlert.java
│   │   │               │   └── HourlyConsumptionDTO.java
│   │   │               ├── entities
│   │   │               │   ├── HourlyConsumption.java
│   │   │               │   └── Device.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── listeners
│   │   │               │   ├── MeasurementListener.java
│   │   │               │   └── SyncListener.java
│   │   │               ├── repositories
│   │   │               │   ├── HourlyConsumptionRepository.java
│   │   │               │   └── DeviceRepository.java
│   │   │               ├── services
│   │   │               │   ├── HourlyConsumptionService.java
│   │   │               │   └── DeviceService.java
│   │   │               └── DemoApplication.java
│   │   └── resources
│   │       ├── static
│   │       ├── templates
│   │       └── application.properties
│   └── test
│       └── java
│           └── com
│               └── example
│                   └── demo
│                       └── DemoApplicationTests.java
├── .gitattributes
├── .gitignore
├── Dockerfile
├── HELP.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

- `src/main/...` — SpringBoot source
- `src/main/resources/application.properties` — app configuration
- `pom.xml` — Maven project wht Spring Boot 3.5.6-SNAPSHOT and Java 21

## Prerequisites
- **Java JDK 21**
- **PostgreSQL** server accessible from the app (can be changed to any other db from application.properties)
- **Postman** account to import & run the test collection
- **RabbitMQ** (AMQPS/AMQP)

## Database (PostgreSQL)
The app expects a PostgreSQL database to already exist. Default connection values:
```
DB_IP=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASSWORD=postgre
DB_DBNAME=monitoring-db
```

> Note: Hibernate is set to `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run

## Configuration
All important settings are in `src/main/resources/application.properties`. You can override them via environment variables:

| Purpose           | Property | Env var | Default                        |
|-------------------|---|---|--------------------------------|
| DB host           | `database.ip` | `DB_IP` | `localhost`                    |
| DB port           | `database.port` | `DB_PORT` | `5432`                         |
| DB user           | `database.user` | `DB_USER` | `postgres`                     |
| DB password       | `database.password` | `DB_PASSWORD` | `postgre`                      |
| DB name           | `database.name` | `DB_DBNAME` | `monitoring-db`                |
| HTTP port         | `server.port` | `PORT` | `8083`                         |
| RabbitMQ URI      | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |

Effective JDBC URL:
```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```
---

# RabbitMQ Synchronization

The Monitoring Microservice participates in **two synchronization flows**:

---

## Device Sync (Consume Events from Device Microservice)

The Monitoring service stays updated about device lifecycle events.

### Consumed Events

* `DEVICE_CREATED`
* `DEVICE_UPDATED`
* `DEVICE_DELETED`

### Exchange & Queue

```
Exchange: sync.devices.exchange (topic)
Queue: monitoring.sync.queue
Routing key: #
```

### Binding

``` java
BindingBuilder.bind(monitoringSyncQueue())
    .to(syncExchange())
    .with("#");
```

### Listener

``` java
@RabbitListener(queues = RabbitMQSyncConfig.MONITORING_SYNC_QUEUE)
public void onSyncMessage(String json) {
    // Insert / update / delete device
}
```

---

## Measurement Data Sync (Consume Live Data from Device Simulator)

The Monitoring service receives **real‑time device measurements**.

### Exchange & Queue

```
Exchange: data.exchange (direct)
Queue: device.data.queue
Routing key: device.data
```

### Listener

```java
@RabbitListener(queues = RabbitMQDataConfig.DATA_QUEUE)
public void onMeasurementMessage(String json) {
    monitoringService.processMeasurement(dto);
}
```

### Measurements Payload (`MeasurementDTO`)

* deviceId
* timestamp
* measurementValue
---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export DB_IP=localhost
export DB_PORT=5432
export DB_USER=postgres
export DB_PASSWORD=postgre
export DB_DBNAME=monitoring-db
export PORT=8083
export RABBIT_URI=amqps://user:pass@host/vhost

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8083** (unless you changed `PORT`).

## API quick peek
The included Postman collection targets the **hourly consumption** resource defined by the **HourlyConsumption** entity.
Examples once the app is running:
- `GET /consumption` — list all
- `GET /consumption/device/{deviceId}?date={date}` — fetch monitoring data by deviceId and date

## Where it runs
By default, the app binds to `PORT` (default **8083**) on your machine

# Monitoring Microservice – Docker

This microservice is a **Java Spring Boot** application containerized with a **multi-stage Dockerfile** to separate the build and runtime phases.

---

## Dockerfile Structure

* **Stage 1 (Build)**
  Uses `maven:3.9` to compile the project and generate the `.jar` file:

  ```bash
  mvn clean install -DskipTests
  ```

* **Stage 2 (Runtime)**
  Runs the application on a lightweight Java 21 image (`eclipse-temurin:21-jdk`):

  ```bash
  CMD ["java", "-jar", "monitoring-microservice.jar"]
  ```

The exposed port is `8083`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* DB_IP=monitoring-db
* DB_PORT=5432
* DB_DBNAME=monitoring-db
* DB_USER=postgres
* DB_PASSWORD=root
* RABBIT_URI=amqps://user:pass@host/vhost

These can be stored in an **.env file** (e.g., monitoring-microservice.env) or passed via docker run.


```bash
docker build -t monitoring-microservice .
docker run -p 8084:8083 \
  --env-file monitoring-microservice.env \
  monitoring-microservice
```

The service will be available at:
`http://localhost:8084`

---