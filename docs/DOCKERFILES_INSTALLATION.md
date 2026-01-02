# 📦 Installation des Dockerfiles - TechStore

Guide pour copier les Dockerfiles dans chaque service.

---

## 📁 Structure des Dockerfiles

Vous avez reçu les Dockerfiles dans le dossier `dockerfiles/` :

```
dockerfiles/
├── eureka-server/
│   └── Dockerfile
├── api-gateway/
│   └── Dockerfile
├── product-service/
│   └── Dockerfile
├── order-service/
│   └── Dockerfile
└── billing-service/
    └── Dockerfile
```

---

## 📋 Copie manuelle des Dockerfiles

### 1. Eureka Server

```bash
cp dockerfiles/eureka-server/Dockerfile infrastructure/eureka-server/
```

**Emplacement final** : `infrastructure/eureka-server/Dockerfile`

---

### 2. API Gateway

```bash
cp dockerfiles/api-gateway/Dockerfile infrastructure/api-gateway/
```

**Emplacement final** : `infrastructure/api-gateway/Dockerfile`

---

### 3. Product Service

```bash
cp dockerfiles/product-service/Dockerfile services/product-service/
```

**Emplacement final** : `services/product-service/Dockerfile`

---

### 4. Order Service

```bash
cp dockerfiles/order-service/Dockerfile services/order-service/
```

**Emplacement final** : `services/order-service/Dockerfile`

---

### 5. Billing Service

```bash
cp dockerfiles/billing-service/Dockerfile services/billing-service/
```

**Emplacement final** : `services/billing-service/Dockerfile`

---

## ✅ Vérification

```bash
# Vérifier que tous les Dockerfiles sont en place
ls -la infrastructure/eureka-server/Dockerfile
ls -la infrastructure/api-gateway/Dockerfile
ls -la services/product-service/Dockerfile
ls -la services/order-service/Dockerfile
ls -la services/billing-service/Dockerfile
```

Tous doivent exister !

---

## 🔄 Alternative : Script automatique

Utilisez le script `setup-docker.sh` qui fait tout automatiquement :

```bash
chmod +x setup-docker.sh
./setup-docker.sh
```

Le script :
1. ✅ Copie tous les Dockerfiles
2. ✅ Crée tous les application-docker.yml
3. ✅ Build les images
4. ✅ Démarre les services

---

## 📝 Contenu des Dockerfiles

Tous les Dockerfiles utilisent :
- **Base image** : `eclipse-temurin:21-jre`
- **Build** : Maven avec cache des dépendances
- **Health checks** : Via `/actuator/health`
- **JVM optimization** : `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`

### Eureka Server (Dockerfile simple)

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B
COPY src/ ./src/
RUN ./mvnw clean package -DskipTests
RUN cp target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Services multi-modules (Product, Order, Billing)

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy structure
COPY pom.xml ./
COPY *-domain/pom.xml ./*-domain/
COPY *-application/pom.xml ./*-application/
COPY *-infrastructure/pom.xml ./*-infrastructure/
COPY *-bootstrap/pom.xml ./*-bootstrap/

# Maven
COPY .mvn/ .mvn/
COPY mvnw ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Source
COPY *-domain/src/ ./*-domain/src/
COPY *-application/src/ ./*-application/src/
COPY *-infrastructure/src/ ./*-infrastructure/src/
COPY *-bootstrap/src/ ./*-bootstrap/src/

# Build
RUN ./mvnw clean package -DskipTests
RUN cp *-bootstrap/target/*.jar app.jar

EXPOSE 808X
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

---

## 🚀 Prochaines étapes

Après avoir copié les Dockerfiles :

1. ✅ Créer les fichiers `application-docker.yml` (voir DOCKER_DEPLOYMENT_GUIDE.md)
2. ✅ Copier `docker-compose.yml` à la racine
3. ✅ Lancer : `docker-compose up --build -d`

---

**Ou simplement utiliser le script automatique !** 🎉
