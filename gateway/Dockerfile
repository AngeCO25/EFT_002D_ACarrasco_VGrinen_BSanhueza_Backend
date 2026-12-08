# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar (Maven + JDK 21) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q clean package -DskipTests

# ---------- Etapa 2: imagen final (solo JRE 21) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S comprasegura && adduser -S comprasegura -G comprasegura

# El jar se llama portal-0.0.1-SNAPSHOT.jar (artifactId + version del pom.xml)
COPY --from=build /build/target/portal-0.0.1-SNAPSHOT.jar app.jar

ENV GATEWAY_PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

USER comprasegura
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
