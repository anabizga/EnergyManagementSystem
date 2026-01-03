FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /monitoring-microservice/pom.xml
WORKDIR /monitoring-microservice
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /monitoring-microservice/src
WORKDIR /monitoring-microservice
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /monitoring-microservice
COPY --from=build /monitoring-microservice/target/monitoring-microservice-0.0.1-SNAPSHOT.jar /monitoring-microservice/monitoring-microservice.jar
EXPOSE 8083
CMD ["java", "-jar", "monitoring-microservice.jar"]
