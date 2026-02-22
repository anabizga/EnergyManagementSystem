FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /customersupport-microservice/pom.xml
WORKDIR /customersupport-microservice
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /customersupport-microservice/src
WORKDIR /customersupport-microservice
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /customersupport-microservice
COPY --from=build /customersupport-microservice/target/customersupport-microservice-0.0.1-SNAPSHOT.jar /customersupport-microservice/customersupport-microservice.jar
EXPOSE 8085
CMD ["java", "-jar", "customersupport-microservice.jar"]
