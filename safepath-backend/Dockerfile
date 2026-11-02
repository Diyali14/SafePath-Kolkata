# Build stage
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

# Copy Maven wrapper and pom
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Resolve dependencies for caching layer
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Create non-root application user
RUN groupadd -r safepath && useradd -r -g safepath -m -s /bin/bash safepath

# Create uploads directory for attachment storage provider
RUN mkdir -p /app/uploads && chown -R safepath:safepath /app

USER safepath

# Copy jar from build stage
COPY --from=build --chown=safepath:safepath /app/target/safepath-kolkata-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
