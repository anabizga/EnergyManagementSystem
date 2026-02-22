FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /userinfo-management-microservice/pom.xml
WORKDIR /userinfo-management-microservice
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /userinfo-management-microservice/src
WORKDIR /userinfo-management-microservice
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /userinfo-management-microservice
COPY --from=build /userinfo-management-microservice/target/userinfo-management-microservice-0.0.1-SNAPSHOT.jar /userinfo-management-microservice/userinfo-management-microservice.jar
EXPOSE 8080
CMD ["java", "-jar", "userinfo-management-microservice.jar"]
