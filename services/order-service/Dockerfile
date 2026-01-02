# services/order-service/Dockerfile
# Context: Project root (.)
# Includes shared modules + proper parent POM installation

FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# 1. Copy root pom.xml (techstore-backend)
COPY pom.xml ./

# 2. Install root POM as techstore-backend in local Maven repo
RUN mvn -N install

# 3. Copy shared modules
COPY shared/pom.xml ./shared/
COPY shared/common-domain/pom.xml ./shared/common-domain/
COPY shared/common-application/pom.xml ./shared/common-application/
COPY shared/common-infrastructure/pom.xml ./shared/common-infrastructure/

# 4. Copy shared source code
COPY shared/common-domain/src ./shared/common-domain/src/
COPY shared/common-application/src ./shared/common-application/src/
COPY shared/common-infrastructure/src ./shared/common-infrastructure/src/

# 5. Build and install shared modules
RUN mvn -f shared/pom.xml clean install -DskipTests

# 6. Copy order-service parent pom and all modules
COPY services/order-service/pom.xml ./services/order-service/
COPY services/order-service/order-domain/pom.xml ./services/order-service/order-domain/
COPY services/order-service/order-application/pom.xml ./services/order-service/order-application/
COPY services/order-service/order-infrastructure/pom.xml ./services/order-service/order-infrastructure/
COPY services/order-service/order-bootstrap/pom.xml ./services/order-service/order-bootstrap/

# 7. Download order-service dependencies
RUN mvn -f services/order-service/pom.xml dependency:resolve || true

# 8. Copy order-service source code
COPY services/order-service/order-domain/src ./services/order-service/order-domain/src/
COPY services/order-service/order-application/src ./services/order-service/order-application/src/
COPY services/order-service/order-infrastructure/src ./services/order-service/order-infrastructure/src/
COPY services/order-service/order-bootstrap/src ./services/order-service/order-bootstrap/src/

# 9. Build order-service
RUN mvn -f services/order-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

LABEL maintainer="TechStore Team"
LABEL service="order-service"

WORKDIR /app

COPY --from=build /app/services/order-service/order-bootstrap/target/*.jar app.jar

EXPOSE 8082

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=90s \
  CMD curl -f http://localhost:8082/actuator/health || exit 1

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
