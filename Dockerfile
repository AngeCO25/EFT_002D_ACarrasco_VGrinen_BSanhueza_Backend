# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar (Maven + JDK 17) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Primero solo el pom: las dependencias (Spring Boot, JPA, JWT, Swagger, MySQL...) quedan en una
# capa de cache y no se vuelven a descargar mientras el pom.xml no cambie.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

# Luego el codigo fuente
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q clean package -DskipTests

# ---------- Etapa 2: imagen final (solo JRE 17) ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios
RUN addgroup -S comprasegura && adduser -S comprasegura -G comprasegura

# El jar se llama comprasegura-api.jar (finalName del pom.xml)
COPY --from=build /build/target/comprasegura-api.jar app.jar

# Dentro del contenedor la API debe escuchar en todas las interfaces (el pom/properties usan
# 127.0.0.1 por defecto). Quien decide que puertos salen al exterior es docker-compose.
ENV PORT=8081 \
    SERVER_ADDRESS=0.0.0.0 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

USER comprasegura
EXPOSE 8081

HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
  CMD wget -qO- http://127.0.0.1:${PORT}/api/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
