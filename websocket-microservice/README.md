# Websocket Microservice

## WebSocket Microservice

The **WebSocket Microservice** is responsible for all **real-time communication** between the platform and the frontend interface.  
It exposes **STOMP-over-WebSocket** endpoints and listens to several **RabbitMQ queues** to deliver live updates to clients and administrators.

### Responsibilities
This service handles three categories of real-time events:

- **AI-generated chatbot replies** — forwarded instantly to the user interface
- **User ↔ Admin customer support messages** — enabling live bidirectional chat
- **Device overconsumption alerts** — notifying users when a device exceeds its configured threshold

### How It Works
When the WebSocket microservice receives a message from RabbitMQ, it immediately forwards it to the appropriate WebSocket destination  
(e.g., `/topic/chat/{userId}` or `/topic/overconsumption/user/{id}`).

This keeps the delivery **low-latency**, while all business logic remains isolated in the other microservices.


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
│   │   │               │   ├── AdminChatRabbitConfig.java
│   │   │               │   ├── ChatWebsocketRabbitConfig.java
│   │   │               │   ├── OverconsumptionRabbitConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   ├── WebSocketConfig.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── dtos
│   │   │               │   ├── AdminClientMessage.java
│   │   │               │   ├── ChatMessageResponse.java
│   │   │               │   └── OverconsumptionAlert.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── listeners
│   │   │               │   ├── AdminChatListener.java
│   │   │               │   ├── ChatResponseListener.java
│   │   │               │   └── OverconsumptionListener.java
│   │   │               ├── services
│   │   │               │   ├── ChatService.java
│   │   │               │   └── OverconsumptionService.java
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
- **Postman** account to import & run the test collection
- **RabbitMQ** (AMQPS/AMQP)

## Configuration
All important settings are in `src/main/resources/application.properties`. You can override them via environment variables:

| Purpose           | Property | Env var | Default                        |
|-------------------|---|---|--------------------------------|
| RabbitMQ URI      | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |

---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export PORT=8084
export RABBIT_URI=amqps://user:pass@host/vhost

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8084** (unless you changed `PORT`).

## Where it runs
By default, the app binds to `PORT` (default **8084**) on your machine

# WebSocket Microservice – Docker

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
  CMD ["java", "-jar", "websocket-microservice.jar"]
  ```

The exposed port is `8084`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* RABBIT_URI=amqps://user:pass@host/vhost

These can be stored in an **.env file** (e.g., websocket-microservice.env) or passed via docker run.


```bash
docker build -t websocket-microservice .
docker run -p 8085:8084 \
  --env-file websocket-microservice.env \
  websocket-microservice
```

The service will be available at:
`http://localhost:8085`

---