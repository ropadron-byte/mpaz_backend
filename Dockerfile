# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# Ajuste para servidores pequeños: evita que Maven y javac agoten la RAM.
ENV MAVEN_OPTS="-Xmx512m -XX:MaxMetaspaceSize=192m -XX:+UseSerialGC"

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src ./src
RUN --mount=type=cache,id=s/093566f8-f6e8-4d71-a698-3a9af43c01e0-/root/.m2,target=/root/.m2 \
    --mount=type=cache,id=s/093566f8-f6e8-4d71-a698-3a9af43c01e0-/build/target,target=/build/target \
    ./mvnw -B -q package -DskipTests && \
    cp target/mpaz-backend-*.jar /build/app.jar

# ---------- Etapa 2: imagen final (solo JRE) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuario sin privilegios dentro del contenedor.
RUN addgroup -S -g 1000 app && adduser -S -u 1000 -G app app

COPY --from=build --chown=app:app /build/app.jar app.jar

USER app

ENV SPRING_PROFILES_ACTIVE=prod \
    TZ=America/Santiago \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
