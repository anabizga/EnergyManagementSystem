# Device Microservice

> The Device Management Microservice is a Spring Boot application responsible for managing devices within the system.
It handles operations such as creating, updating, retrieving, and deleting device data, interacting with a PostgreSQL database.
Additionally, it **synchronizes with the User Microservice** (to update device ownership when a user is created/updated/deleted) and **publishes device events** to the Monitoring Microservice.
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
│   │   │               │   ├── DeviceSyncRabbitConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   ├── RabbitPublisher.java
│   │   │               │   ├── UserSyncRabbitConfig.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── controllers
│   │   │               │   └── DeviceController.java
│   │   │               ├── dtos
│   │   │               │   ├── builders
│   │   │               │   │   └── DeviceBuilder.java
│   │   │               │   ├── UserEventDTO.java
│   │   │               │   ├── DeviceEventDTO.java
│   │   │               │   └── DeviceDTO.java
│   │   │               ├── entities
│   │   │               │   ├── User.java
│   │   │               │   └── Device.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── listeners
│   │   │               │   └── UserSyncListener.java
│   │   │               ├── repositories
│   │   │               │   ├── UserRepository.java
│   │   │               │   └── DeviceRepository.java
│   │   │               ├── services
│   │   │               │   ├── UserService.java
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

## Database (PostgreSQL)
The app expects a PostgreSQL database to already exist. Default connection values:
```
DB_IP=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASSWORD=postgre
DB_DBNAME=device-db
```

> Note: Hibernate is set to `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run

## Configuration
All important settings are in `src/main/resources/application.properties`. You can override them via environment variables:

| Purpose           | Property | Env var | Default                 |
|-------------------|---|---|-------------------------|
| DB host           | `database.ip` | `DB_IP` | `localhost`             |
| DB port           | `database.port` | `DB_PORT` | `5432`                  |
| DB user           | `database.user` | `DB_USER` | `postgres`              |
| DB password       | `database.password` | `DB_PASSWORD` | `postgre`               |
| DB name           | `database.name` | `DB_DBNAME` | `device-db`             |
| HTTP port         | `server.port` | `PORT` | `8082`                  |
| RabbitMQ URI      | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |

Effective JDBC URL:
```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```
---

# RabbitMQ Synchronization

The Device Microservice participates in **two synchronization flows**:

---

## Sync WITH User Microservice (Consume Events)

The Device Microservice listens for **user-related changes**, such as:

* `USER_CREATED`
* `USER_UPDATED`
* `USER_DELETED`

These events ensure device ownership stays consistent when user data changes.

### Queue Binding

```
Queue: device.user.sync.queue
Exchange: user.exchange (topic)
Routing key: user.*
```

### Listener Example

``` java
@RabbitListener(queues = UserSyncRabbitConfig.USER_SYNC_QUEUE)
public void handleUserSync(UserEventDTO event) {
    // insert / update / delete user inside device service
}
```

---

## Sync TO Monitoring Microservice (Publish Events)

When devices are created, updated, or deleted, events are published for monitoring/analytics.

### Published Events

* `DEVICE_CREATED`
* `DEVICE_UPDATED`
* `DEVICE_DELETED`

### Exchange Table

| Exchange                | Type  | Durable | Routing Key   |
| ----------------------- | ----- | ------- | ------------- |
| `sync.devices.exchange` | topic | true    | `device.sync` |

### Publisher Example

``` java
rabbitTemplate.convertAndSend(
    DeviceSyncRabbitConfig.SYNC_EXCHANGE,
    "device.sync",
    event
);
```

Log format:

```
[DEVICESYNC] Published event: <EVENT_TYPE> for device <ID>
```

### Payload (`DeviceEventDTO`) includes:

* id
* max_consumption
* eventType (`DEVICE_CREATED`, `DEVICE_UPDATED`, `DEVICE_DELETED`)

---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export DB_IP=localhost
export DB_PORT=5432
export DB_USER=postgres
export DB_PASSWORD=postgre
export DB_DBNAME=device-db
export PORT=8082
export RABBIT_URI=amqps://user:pass@host/vhost

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8082** (unless you changed `PORT`).

## API quick peek
The included Postman collection targets the **devices** resource defined by the **Device** entity.
Examples once the app is running:
- `GET /devices` — list all
- `POST /devices` — create (body: JSON device)
- `GET /devices/{id}` — fetch one
- `PUT /devices/{id}` — update
- `PATCH /devices/{id}/user` — assign a device to a user
- `DELETE /devices/{id}` — delete
- `GET /devices/byUserId/{userId}` — fetch device by UserId
- `DELETE /devices/byUserId/{userId}` — delete devices by UserId

## Where it runs
By default, the app binds to `PORT` (default **8082**) on your machine

# Device Management Microservice – Docker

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
  CMD ["java", "-jar", "device-management-microservice.jar"]
  ```

The exposed port is `8082`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* DB_IP=device-db
* DB_PORT=5432
* DB_DBNAME=device-db
* DB_USER=postgres
* DB_PASSWORD=root
* RABBIT_URI=amqps://user:pass@host/vhost

These can be stored in an **.env file** (e.g., device-microservice.env) or passed via docker run.


```bash
docker build -t device-management-microservice .
docker run -p 8083:8082 \
  --env-file device-microservice.env \
  device-management-microservice
```

The service will be available at:
`http://localhost:8083`

---