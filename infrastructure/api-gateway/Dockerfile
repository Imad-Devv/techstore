# infrastructure/api-gateway/Dockerfile
# Context: Project root (.)
# Includes proper parent POM installation

FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# 1. Copy root pom.xml (techstore-backend)
COPY pom.xml ./

# 2. Install root POM as techstore-backend in local Maven repo
RUN mvn -N install

# 3. Copy infrastructure parent pom
COPY infrastructure/pom.xml ./infrastructure/

# 4. Copy api-gateway pom
COPY infrastructure/api-gateway/pom.xml ./infrastructure/api-gateway/

# 5. Download dependencies (cached layer)
RUN mvn -f infrastructure/api-gateway/pom.xml dependency:resolve || true

# 6. Copy source code
COPY infrastructure/api-gateway/src ./infrastructure/api-gateway/src/

# 7. Build
RUN mvn -f infrastructure/api-gateway/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

LABEL maintainer="TechStore Team"
LABEL service="api-gateway"

WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/infrastructure/api-gateway/target/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=90s \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
