# Load Balancer Service

> The Load Balancer Microservice receives measurement data from RabbitMQ and distributes it evenly across all Monitoring microservice replicas. It applies a simple load-balancing algorithm (e.g., round-robin) to forward each incoming measurement to the appropriate ingest-* queue. This ensures parallel processing, prevents overload on a single instance, and allows the monitoring pipeline to scale horizontally.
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
│   │   │               │   ├── RabbitMQDataConfig.java
│   │   │               │   ├── RabbitMQConnectionConfig.java
│   │   │               │   └── SwaggerConfig.java     
│   │   │               ├── dtos
│   │   │               │   └── MeasurementDTO.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── listeners
│   │   │               │   └── MeasurementListener.java
│   │   │               ├── services
│   │   │               │   └── LoadBalancingService.java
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
| HTTP port          | `server.port`         | `PORT`       | `8086`                         |
| RabbitMQ URI       | `spring.rabbitmq.uri` | `RABBIT_URI` | `amqps://user:pass@host/vhost` |
---

## How to run (local)
From the project root (`demo/`), run with the Maven Wrapper:

```bash
# 1) export env vars if you need non-defaults
export PORT=8086
export RABBIT_URI=amqps://user:pass@host/vhost

# 2) start the app
./mvnw spring-boot:run
```

The app will start on: **http://localhost:8086** (unless you changed `PORT`).

## Where it runs
By default, the app binds to `PORT` (default **8086**) on your machine

# Load Balancer Service – Docker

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
  CMD ["java", "-jar", "loadbalancer-service.jar"]
  ```

The exposed port is `8086`.

---

## Build & Run

## Required Environment Variables
When running in Docker, set the following environment variables:
* RABBIT_URI=amqps://user:pass@host/vhost
* API_KEY=KEY

These can be stored in an **.env file** (e.g., loadbalancer-service.env) or passed via docker run.


```bash
docker build -t loadbalancer-service .
docker run -p 8087:8086 \
  --env-file loadbalancer-service.env \
  loadbalancer-service
```

The service will be available at:
`http://localhost:8087`

---