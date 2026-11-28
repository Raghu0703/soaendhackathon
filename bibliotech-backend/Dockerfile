# syntax=docker/dockerfile:1.7

FROM maven:3.9.9-eclipse-temurin-17 AS build

ARG SERVICE_DIR
WORKDIR /workspace
COPY maven-settings.xml /root/.m2/settings.xml
COPY ${SERVICE_DIR}/pom.xml ./pom.xml
COPY ${SERVICE_DIR}/src ./src
RUN --mount=type=cache,target=/root/.m2/repository,sharing=locked mvn -s /root/.m2/settings.xml -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy

ARG SERVER_PORT
ENV SERVER_PORT=${SERVER_PORT}
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /workspace/target/*.jar /app/app.jar
EXPOSE ${SERVER_PORT}
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=5 CMD curl --fail --silent "http://127.0.0.1:$SERVER_PORT/actuator/health" > /dev/null || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]