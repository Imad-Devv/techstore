# infrastructure/eureka-server/Dockerfile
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

# 4. Copy eureka-server pom
COPY infrastructure/eureka-server/pom.xml ./infrastructure/eureka-server/

# 5. Download dependencies (cached layer)
RUN mvn -f infrastructure/eureka-server/pom.xml dependency:resolve || true

# 6. Copy source code
COPY infrastructure/eureka-server/src ./infrastructure/eureka-server/src/

# 7. Build
RUN mvn -f infrastructure/eureka-server/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

LABEL maintainer="TechStore Team"
LABEL service="eureka-server"

WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/infrastructure/eureka-server/target/*.jar app.jar

EXPOSE 8761

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=60s \
  CMD curl -f http://localhost:8761/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
