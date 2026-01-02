# services/product-service/Dockerfile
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

# 6. Copy product-service parent pom and all modules
COPY services/product-service/pom.xml ./services/product-service/
COPY services/product-service/product-domain/pom.xml ./services/product-service/product-domain/
COPY services/product-service/product-application/pom.xml ./services/product-service/product-application/
COPY services/product-service/product-infrastructure/pom.xml ./services/product-service/product-infrastructure/
COPY services/product-service/product-bootstrap/pom.xml ./services/product-service/product-bootstrap/

# 7. Download product-service dependencies
RUN mvn -f services/product-service/pom.xml dependency:resolve || true

# 8. Copy product-service source code
COPY services/product-service/product-domain/src ./services/product-service/product-domain/src/
COPY services/product-service/product-application/src ./services/product-service/product-application/src/
COPY services/product-service/product-infrastructure/src ./services/product-service/product-infrastructure/src/
COPY services/product-service/product-bootstrap/src ./services/product-service/product-bootstrap/src/

# 9. Build product-service
RUN mvn -f services/product-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

LABEL maintainer="TechStore Team"
LABEL service="product-service"

WORKDIR /app

COPY --from=build /app/services/product-service/product-bootstrap/target/*.jar app.jar

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=90s \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
