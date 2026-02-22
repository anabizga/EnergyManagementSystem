FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /websocket-microservice/pom.xml
WORKDIR /websocket-microservice
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /websocket-microservice/src
WORKDIR /websocket-microservice
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /websocket-microservice
COPY --from=build /websocket-microservice/target/websocket-microservice-0.0.1-SNAPSHOT.jar /websocket-microservice/websocket-microservice.jar
EXPOSE 8084
CMD ["java", "-jar", "websocket-microservice.jar"]
