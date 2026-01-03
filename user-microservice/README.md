# User Microservice 

> The UserInfo Management Microservice is a Spring Boot application responsible for managing user information within the system.
It handles operations such as creating, updating, retrieving, and deleting user data, interacting with a PostgreSQL database. It also **synchronizes with the Authorization Microservice** through RabbitMQ to stay updated with credential changes and **publishes user events** to the Device Microservice for further synchronization.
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
│   │   │               │   ├── CredentialSyncRabbitConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   ├── RabbitPublisher.java
│   │   │               │   ├── UserSyncRabbitConfig.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── controllers
│   │   │               │   └── UserController.java
│   │   │               ├── dtos
│   │   │               │   ├── builders
│   │   │               │   │   └── UserBuilder.java
│   │   │               │   ├── validators
│   │   │               │   │   ├── annotation
│   │   │               │   │   │   ├── AgeLimit.java
│   │   │               │   │   │   └── ValidEmail.java
│   │   │               │   │   ├── AgeValidator.java
│   │   │               │   │   └── EmailValidator.java
│   │   │               │   ├── UserEventDTO.java
│   │   │               │   ├── CredentialEventDTO.java
│   │   │               │   ├── UserDTO.java
│   │   │               │   └── UserInfoDTO.java
│   │   │               ├── entities
│   │   │               │   ├── Credential.java
│   │   │               │   └── User.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       ├── ExternalServiceException.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── listeners
│   │   │               │   └── CredentialSyncListener.java
│   │   │               ├── repositories
│   │   │               │   ├── CredentialRepository.java
│   │   │               │   └── UserRepository.java
│   │   │               ├── services
│   │   │               │   └── UserService.java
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
DB_DBNAME=user-db
```

> Note: Hibernate is set to `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run

## Configuration
All important settings are in `src/main/resources/application.properties`. You can override them via environment variables:

| Purpose               | Property | Env var | Default                 |
|-----------------------|---|---|-------------------------|
| DB host               | `database.ip` | `DB_IP` | `localhost`             |
| DB port               | `database.port` | `DB_PORT` | `5432`                  |
| DB user               | `database.user` | `DB_USER` | `postgres`              |
| DB password           | `database.password` | `DB_PASSWORD` | `postgre`               |
| DB name               | `database.name` | `DB_DBNAME` | `user-db`               |
| HTTP port             | `server.port` | `PORT` | `8080`                  |
| RabbitMQ URI   | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |

Effective JDBC URL:
```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```
---

# RabbitMQ Synchronization

The microservice uses **two synchronization channels**:

---

## Sync WITH Authorization Microservice (Consume Events)

The User Microservice listens to **credential changes** via RabbitMQ.

### Consumed Events

* `CREDENTIAL_CREATED` → creates credential entry
* `CREDENTIAL_UPDATED` → updates credential info
* `CREDENTIAL_DELETED` → deletes credential entry

### Queue Binding

```
credential.user.sync.queue
Routing key: credential.*
Exchange: credential.exchange (topic, durable)
```

### Listener Example

```java
@RabbitListener(queues = CredentialSyncRabbitConfig.CREDENTIAL_SYNC_QUEUE)
public void handleUserSync(CredentialEventDTO event) {
    // insert / update / delete user based on event
}
```

---

## Sync TO Device Microservice (Publish Events)

Whenever a user is added, updated, or deleted, the User Microservice **publishes a new user event**.

### Published Events

* User created
* User updated
* User deleted

### Exchange Table

| Exchange        | Type  | Durable | Routing Key |
| --------------- | ----- | ------- | ----------- |
| `user.exchange` | topic | true    | `user.sync` |

### Publisher Example

``` java
rabbitTemplate.convertAndSend(
    UserSyncRabbitConfig.SYNC_EXCHANGE,
    "user.sync",
    event
);
```

Logs:

```
[USERSYNC] Published event: <EVENT_TYPE> for user <ID>
```

### Payload (`UserEventDTO`) includes:

* userId
* name
* eventType (`USER_CREATED`, `USER_UPDATED`, `USER_DELETED`)

---
## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export DB_IP=localhost
export DB_PORT=5432
export DB_USER=postgres
export DB_PASSWORD=postgre
export DB_DBNAME=user-db
export PORT=8080
export RABBIT_URI=amqps://user:pass@host/vhost

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8080** (unless you changed `PORT`).

## API quick peek
The included Postman collection targets the **users** resource defined by the **User** entity.
Examples once the app is running:
- `GET /users` — list all
- `POST /users` — create (body: JSON user)
- `GET /users/{id}` — fetch one
- `PUT /users/{id}` — update
- `DELETE /users/{id}` — delete
- `GET /users/byCredential/{credentialId}` — fetch user by CredentialId

## Where it runs
By default the app binds to `PORT` (default **8080**) on your machine

# UserInfo Management Microservice – Docker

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
  CMD ["java", "-jar", "userinfo-management-microservice.jar"]
  ```

The exposed port is `8080`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* DB_IP=user-info-db
* DB_PORT=5432
* DB_DBNAME=user-db
* DB_USER=postgres
* DB_PASSWORD=root
* RABBIT_URI=amqps://user:pass@host/vhost


These can be stored in an **.env file** (e.g., userinfo-microservice.env) or passed via docker run.


```bash
docker build -t userinfo-management-microservice .
docker run -p 8081:8080 \
  --env-file userinfo-microservice.env \
  userinfo-management-microservice
```

The service will be available at:
`http://localhost:8081`

---