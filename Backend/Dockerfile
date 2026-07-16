# syntax=docker/dockerfile:1.7

# =========================
# Build stage
# =========================
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /workspace

# Copy Maven configuration separately to improve layer caching.
COPY pom.xml ./

# Resolve dependencies before copying source code.
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline --batch-mode

COPY src ./src

# Build the application and normalize the output JAR filename.
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package \
    --batch-mode \
    --no-transfer-progress \
    -DskipTests \
    && JAR_FILE="$(find target \
    -maxdepth 1 \
    -type f \
    -name '*.jar' \
    ! -name '*.original' \
    ! -name '*-plain.jar' \
    -print \
    -quit)" \
    && test -n "$JAR_FILE" \
    && cp "$JAR_FILE" /workspace/application.jar


# =========================
# Runtime stage
# =========================
FROM eclipse-temurin:17-jre-jammy AS runtime

# Install curl for health check and clean package-manager cache
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*

WORKDIR /app

RUN groupadd --system --gid 10001 appgroup \
    && useradd \
    --system \
    --uid 10001 \
    --gid appgroup \
    --home-dir /app \
    --shell /usr/sbin/nologin \
    appuser

COPY --from=builder \
    --chown=appuser:appgroup \
    /workspace/application.jar \
    /app/application.jar

USER appuser:appgroup

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/application.jar"]