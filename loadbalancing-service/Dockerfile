FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /loadbalancer-service/pom.xml
WORKDIR /loadbalancer-service
RUN mvn -q -B -e dependency:go-offline
COPY ./src/ /loadbalancer-service/src
WORKDIR /loadbalancer-service
RUN mvn -q -B -e clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /loadbalancer-service
COPY --from=build /loadbalancer-service/target/loadbalancer-service-0.0.1-SNAPSHOT.jar /loadbalancer-service/loadbalancer-service.jar
EXPOSE 8086
CMD ["java", "-jar", "loadbalancer-service.jar"]
