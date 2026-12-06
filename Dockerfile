# ============================================
# Stage 1: Build application
# ============================================
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

# Install system dependencies required by Node.js
# downloaded through frontend-maven-plugin.
RUN apt-get update \
    && apt-get install -y --no-install-recommends libatomic1 \
    && rm -rf /var/lib/apt/lists/*

# Copy project sources
COPY . .

# Build frontend, run tests and package Spring Boot application
RUN chmod +x mvnw \
    && ./mvnw --batch-mode --no-transfer-progress clean verify


# ============================================
# Stage 2: Runtime image
# ============================================
FROM eclipse-temurin:25-jre AS runtime

WORKDIR /app

# Runtime configuration
ENV SPRING_PROFILES_ACTIVE=demo \
    SERVER_ADDRESS=0.0.0.0 \
    SERVER_PORT=8080

# Create dedicated non-root application user
RUN useradd --system --uid 10001 appuser

# Copy packaged Spring Boot application
COPY --from=build --chown=appuser:appuser /app/target/*.jar app.jar

# Run application without root privileges
USER appuser

# Application port
EXPOSE 8080

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
