# services/billing-service/Dockerfile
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

# 6. Copy billing-service parent pom and all modules
COPY services/billing-service/pom.xml ./services/billing-service/
COPY services/billing-service/billing-domain/pom.xml ./services/billing-service/billing-domain/
COPY services/billing-service/billing-application/pom.xml ./services/billing-service/billing-application/
COPY services/billing-service/billing-infrastructure/pom.xml ./services/billing-service/billing-infrastructure/
COPY services/billing-service/billing-bootstrap/pom.xml ./services/billing-service/billing-bootstrap/

# 7. Download billing-service dependencies
RUN mvn -f services/billing-service/pom.xml dependency:resolve || true

# 8. Copy billing-service source code
COPY services/billing-service/billing-domain/src ./services/billing-service/billing-domain/src/
COPY services/billing-service/billing-application/src ./services/billing-service/billing-application/src/
COPY services/billing-service/billing-infrastructure/src ./services/billing-service/billing-infrastructure/src/
COPY services/billing-service/billing-bootstrap/src ./services/billing-service/billing-bootstrap/src/

# 9. Build billing-service
RUN mvn -f services/billing-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

LABEL maintainer="TechStore Team"
LABEL service="billing-service"

WORKDIR /app

COPY --from=build /app/services/billing-service/billing-bootstrap/target/*.jar app.jar

EXPOSE 8083

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=90s \
  CMD curl -f http://localhost:8083/actuator/health || exit 1

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
