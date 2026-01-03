FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /device-management-microservice/pom.xml
WORKDIR /device-management-microservice
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /device-management-microservice/src
WORKDIR /device-management-microservice
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /device-management-microservice
COPY --from=build /device-management-microservice/target/device-management-microservice-0.0.1-SNAPSHOT.jar /device-management-microservice/device-management-microservice.jar
EXPOSE 8082
CMD ["java", "-jar", "device-management-microservice.jar"]
