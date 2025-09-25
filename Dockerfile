FROM maven:3.9.4-eclipse-temurin-21-alpine as builder

WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN mvn clean package

FROM openjdk:21-jdk-slim as production
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080

ENV JAVA_TOOL_OPTIONS -XX:+ExitOnOutOfMemoryError -XX:MaxRAMPercentage=80.0
ENTRYPOINT [ "java", "-jar", "app.jar"]
