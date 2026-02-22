# Authorization Service

> The Authorization Microservice is a Spring Boot application responsible for managing user credentials and authentication across the system.
It provides secure endpoints for user registration, login, password and role management, and JWT token validation.
This service interacts with a PostgreSQL database to store credential data and publishes RabbitMQ sync events whenever credentials are created, updated, or deleted, ensuring credential data is synchronized with the User Microservice.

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
│   │   │               │   ├── JwtUtil.java
│   │   │               │   ├── PasswordConfig.java
│   │   │               │   ├── RestTemplateConfig.java
│   │   │               │   ├── CredentialSyncRabbitConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   ├── RabbitPublisher.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── controllers
│   │   │               │   └── CredentialController.java
│   │   │               ├── dtos
│   │   │               │   ├── builders
│   │   │               │   │   └── CredentialBuilder.java
│   │   │               │   ├── validators
│   │   │               │   │   ├── annotation
│   │   │               │   │   │   └── ValidPassword.java
│   │   │               │   │   └── PasswordValidator.java
│   │   │               │   ├── ChangePasswordDTO.java
│   │   │               │   ├── CredentialDTO.java
│   │   │               │   ├── CredentialEventDTO.java
│   │   │               │   ├── LoginequestDTO.java
│   │   │               │   ├── RegisterUserDTO.java
│   │   │               │   ├── TokenResponse.java
│   │   │               │   ├── UpdateUserRoleDTO.java
│   │   │               │   └── UserDTO.java
│   │   │               ├── entities
│   │   │               │   ├── Credential.java
│   │   │               │   └── UserRole.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       ├── ExternalServiceException.java
│   │   │               │   │       ├── InvalidCredentialsException.java
│   │   │               │   │       ├── UserAlreadyExistsException.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── repositories
│   │   │               │   └── CredentialRepository.java
│   │   │               ├── services
│   │   │               │   └── CredentialService.java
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
- **RabbitMQ** instance (AMQPS/AMQP)

## Database (PostgreSQL)
The app expects a PostgreSQL database to already exist. Default connection values:
```
DB_IP=localhost
DB_PORT=5432
DB_USER=postgres
DB_PASSWORD=postgre
DB_DBNAME=credential-db
```

> Note: Hibernate is set to `spring.jpa.hibernate.ddl-auto=update`, so tables will be created/updated automatically on first run

## Configuration
All important settings are in `src/main/resources/application.properties`. You can override them via environment variables:

| Purpose        | Property | Env var                 | Default                 |
|----------------|-------|-------------------------|-------------------------|
| DB host        | `database.ip` | `DB_IP`                 | `localhost`             |
| DB port        | `database.port` | `DB_PORT`               | `5432`                  |
| DB user        | `database.user` | `DB_USER`               | `postgres`              |
| DB password    | `database.password` | `DB_PASSWORD`           | `postgre`               |
| DB name        | `database.name` | `DB_DBNAME`             | `credential-db`         |
| HTTP port      | `server.port` | `PORT`                  | `8081`                  |
| RabbitMQ URI   | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |
| JWT Secret Key | `jwt.secret` | `JWT_SECRET`            | `--`                    |

Effective JDBC URL:
```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```

## RabbitMQ Synchronization

This service **publishes sync events** whenever a credential is:

* **Created** (register)
* **Updated** (password/role changes)
* **Deleted**

These events are consumed by the **User Microservice** to stay synchronized.

### Exchange

| Exchange              | Type  | Durable | Routing Key       |
| --------------------- | ----- | ------- | ----------------- |
| `credential.exchange` | topic | true    | `credential.sync` |

### Publisher Component (`RabbitPublisher`)

This component is responsible for **sending synchronization events** to the RabbitMQ exchange:

``` java
rabbitTemplate.convertAndSend(
    CredentialSyncRabbitConfig.SYNC_EXCHANGE,
    "credential.sync",
    event
);
```

It publishes messages with:

* **Exchange:** `credential.exchange`
* **Routing Key:** `credential.sync`
* **Payload:** `CredentialEventDTO`

Each time a credential is created, updated, or deleted, the publisher logs:

```
[CREDENTIALSYNC] Published event: <EVENT_TYPE> for credential <ID>
```

### Event Payload (`CredentialEventDTO`) includes:

* credentialId
* username
* role
* eventType (`CREDENTIAL_CREATED`, `CREDENTIAL_UPDATED`, `CREDENTIAL_DELETED`)

---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export DB_IP=localhost
export DB_PORT=5432
export DB_USER=postgres
export DB_PASSWORD=postgre
export DB_DBNAME=credential-db
export PORT=8081
export RABBIT_URI=amqps://user:pass@host/vhost
expose JWT_SECRET=supersecretkey

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8081** (unless you changed `PORT`).

## API quick peek
The microservice exposes RESTful endpoints for managing the **credentials** resource defined by the **Credential** entity, providing full CRUD operations as well as authentication features such as **login**, **register**, and **JWT validation**.
Examples once the app is running:
- `GET /auth/credentials` — list all
- `GET /auth/credentials/{id}` — fetch one
- `POST /auth/register` — create (body: JSON registerUserDto)
- `POST /auth/login` — user login 
- `GET /auth/validate` - validate JWT token
- `PATCH /auth/credentials/{id}/role` — update user role
- `PATCH /auth/credentials/{id}/password` — change user password
- `DELETE /auth/credentials/{id}` — delete

## Where it runs
By default the app binds to `PORT` (default **8081**) on your machine

# Authorization Microservice – Docker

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
  CMD ["java", "-jar", "authorization-service.jar"]
  ```

The exposed port is `8081`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* DB_IP=credential-db
* DB_PORT=5432
* DB_DBNAME=credential-db
* DB_USER=postgres
* DB_PASSWORD=root
* RABBIT_URI=amqps://user:pass@host/vhost
* JWT_SECRET=supersecretkey


These can be stored in an **.env file** (e.g., authorization-service.env) or passed via docker run.


```bash
docker build -t authorization-service .
docker run -p 8082:8081 \
  --env-file authorization-service.env \
  authorization-service
```

The service will be available at:
`http://localhost:8082`

---