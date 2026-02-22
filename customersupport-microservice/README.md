# Customer Support Microservice

> The Customer Support Microservice handles all communication between users, the admin, and the AI assistant.
It receives chat messages from the frontend, processes them using a rule-based system or an integrated LLM (Gemini), and forwards the responses asynchronously through RabbitMQ.
The service also routes real-time conversations between users and the admin, attaching the correct user identifier to every message.
This microservice does not handle WebSocket delivery directly but acts as the central message broker and logic layer for all support interactions.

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
│   │   │               │   ├── AdminChatPublisher.java
│   │   │               │   ├── AdminChatRabbitConfig.java
│   │   │               │   ├── ChatRabbitConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   └── ChatResponsePublisher.java     
│   │   │               ├── controllers
│   │   │               │   └── ChatController.java
│   │   │               ├── dtos
│   │   │               │   ├── AdminClientMessage.java
│   │   │               │   └── ChatMessageResponse.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── services
│   │   │               │   ├── CustomerSupportService.java
│   │   │               │   ├── GeminiAIService.java
│   │   │               │   └── RuleBasedService.java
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

| Purpose            | Property              | Env var      | Default                        |
|--------------------|-----------------------|--------------|--------------------------------|
| HTTP port          | `server.port`         | `PORT`       | `8085`                         |
| RabbitMQ URI       | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |
| Gemini API Key URI | `gemini.api.key`      | `API_KEY`    | `KEY`                          |
---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export PORT=8085
export RABBIT_URI=amqps://user:pass@host/vhost
export API_KEY=KEY

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8085** (unless you changed `PORT`).

## API quick peek
The included Postman collection targets the **hourly consumption** resource defined by the **HourlyConsumption** entity.
Examples once the app is running:
- `POST /chat/send` — receives the message for the AI driven customer support
- `POST /chat/forward` — forwards the messages between client and admin

## Where it runs
By default, the app binds to `PORT` (default **8085**) on your machine

# CustomerSupport Microservice – Docker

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
  CMD ["java", "-jar", "customersupport-microservice.jar"]
  ```

The exposed port is `8085`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* RABBIT_URI=amqps://user:pass@host/vhost
* API_KEY=KEY

These can be stored in an **.env file** (e.g., customersupport-microservice.env) or passed via docker run.


```bash
docker build -t customersupport-microservice .
docker run -p 8085:8085 \
  --env-file customersupport-microservice.env \
  customersupport-microservice
```

The service will be available at:
`http://localhost:8086`

---