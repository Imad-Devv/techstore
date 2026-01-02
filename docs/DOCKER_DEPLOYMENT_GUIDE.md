# 🐳 Guide de Déploiement Docker - TechStore

Guide complet pour conteneuriser et déployer tous les services TechStore avec Docker.

---

## 📋 Table des matières

- [Prérequis](#prérequis)
- [Structure du projet](#structure-du-projet)
- [Installation des Dockerfiles](#installation-des-dockerfiles)
- [Configuration](#configuration)
- [Build et démarrage](#build-et-démarrage)
- [Vérification](#vérification)
- [Commandes utiles](#commandes-utiles)
- [Troubleshooting](#troubleshooting)

---

## 🔧 Prérequis

### Docker & Docker Compose

```bash
# Vérifier Docker
docker --version
# Docker version 24.0.0 ou supérieur

# Vérifier Docker Compose
docker-compose --version
# Docker Compose version 2.20.0 ou supérieur
```

### Resources recommandées

- **CPU** : 4 cores minimum
- **RAM** : 8 GB minimum (12 GB recommandé)
- **Disk** : 20 GB d'espace libre

---

## 📁 Structure du projet

```
techstore/
├── docker-compose.yml                    # ← Fichier principal
│
├── infrastructure/
│   ├── eureka-server/
│   │   ├── Dockerfile                    # ← À créer
│   │   ├── pom.xml
│   │   ├── src/
│   │   └── .mvn/
│   │
│   └── api-gateway/
│       ├── Dockerfile                    # ← À créer
│       ├── pom.xml
│       ├── src/
│       └── .mvn/
│
├── services/
│   ├── product-service/
│   │   ├── Dockerfile                    # ← À créer
│   │   ├── pom.xml
│   │   ├── product-domain/
│   │   ├── product-application/
│   │   ├── product-infrastructure/
│   │   ├── product-bootstrap/
│   │   └── .mvn/
│   │
│   ├── order-service/
│   │   ├── Dockerfile                    # ← À créer
│   │   ├── pom.xml
│   │   ├── order-domain/
│   │   ├── order-application/
│   │   ├── order-infrastructure/
│   │   ├── order-bootstrap/
│   │   └── .mvn/
│   │
│   └── billing-service/
│       ├── Dockerfile                    # ← À créer
│       ├── pom.xml
│       ├── billing-domain/
│       ├── billing-application/
│       ├── billing-infrastructure/
│       ├── billing-bootstrap/
│       └── .mvn/
│
└── docker/
    ├── postgres/
    ├── prometheus/
    └── grafana/
```

---

## 📦 Installation des Dockerfiles

### 1. Copier les Dockerfiles

Copier chaque Dockerfile dans le répertoire correspondant :

```bash
# Eureka Server
cp dockerfiles/eureka-server/Dockerfile infrastructure/eureka-server/

# API Gateway
cp dockerfiles/api-gateway/Dockerfile infrastructure/api-gateway/

# Product Service
cp dockerfiles/product-service/Dockerfile services/product-service/

# Order Service
cp dockerfiles/order-service/Dockerfile services/order-service/

# Billing Service
cp dockerfiles/billing-service/Dockerfile services/billing-service/
```

### 2. Créer les fichiers application-docker.yml

Créer `src/main/resources/application-docker.yml` dans chaque service :

**Product Service** :
```bash
cat > services/product-service/product-bootstrap/src/main/resources/application-docker.yml << 'EOF'
spring:
  application:
    name: product-service
  
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://postgres-product:5432/techstore_products}
    username: ${SPRING_DATASOURCE_USERNAME:techstore}
    password: ${SPRING_DATASOURCE_PASSWORD:techstore}
  
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST:redis}
      port: ${SPRING_DATA_REDIS_PORT:6379}
  
  kafka:
    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS:techstore-kafka:29092}

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE:http://eureka-server:8761/eureka/}

server:
  port: 8081

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
EOF
```

**Order Service** :
```bash
cat > services/order-service/order-bootstrap/src/main/resources/application-docker.yml << 'EOF'
spring:
  application:
    name: order-service
  
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://postgres-order:5432/techstore_orders}
    username: ${SPRING_DATASOURCE_USERNAME:techstore}
    password: ${SPRING_DATASOURCE_PASSWORD:techstore}
  
  kafka:
    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS:techstore-kafka:29092}

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE:http://eureka-server:8761/eureka/}

server:
  port: 8082

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
EOF
```

**Billing Service** :
```bash
cat > services/billing-service/billing-bootstrap/src/main/resources/application-docker.yml << 'EOF'
spring:
  application:
    name: billing-service
  
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://postgres-billing:5432/techstore_billing}
    username: ${SPRING_DATASOURCE_USERNAME:techstore}
    password: ${SPRING_DATASOURCE_PASSWORD:techstore}
  
  kafka:
    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS:techstore-kafka:29092}

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE:http://eureka-server:8761/eureka/}

server:
  port: 8083

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
EOF
```

**Eureka Server** :
```bash
cat > infrastructure/eureka-server/src/main/resources/application-docker.yml << 'EOF'
spring:
  application:
    name: eureka-server

server:
  port: 8761

eureka:
  instance:
    hostname: eureka-server
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://eureka-server:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: health,info
EOF
```

**API Gateway** :
```bash
cat > infrastructure/api-gateway/src/main/resources/application-docker.yml << 'EOF'
spring:
  application:
    name: api-gateway
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true

server:
  port: 8080

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE:http://eureka-server:8761/eureka/}

management:
  endpoints:
    web:
      exposure:
        include: health,info,gateway
EOF
```

---

## 🚀 Build et démarrage

### Option 1 : Démarrage complet (recommandé)

```bash
# Build et démarrer tous les services
docker-compose up --build -d

# Logs en temps réel
docker-compose logs -f
```

### Option 2 : Démarrage par étapes

```bash
# 1. Infrastructure d'abord
docker-compose up -d postgres-product postgres-order postgres-billing redis zookeeper kafka

# Attendre 30 secondes
sleep 30

# 2. Eureka Server
docker-compose up -d eureka-server

# Attendre 30 secondes
sleep 30

# 3. Services métier
docker-compose up -d product-service order-service billing-service

# Attendre 30 secondes
sleep 30

# 4. API Gateway
docker-compose up -d api-gateway

# 5. Monitoring (optionnel)
docker-compose up -d prometheus grafana kafka-ui
```

### Temps de démarrage estimé

- **Infrastructure** : ~30 secondes
- **Eureka** : ~60 secondes
- **Services** : ~90 secondes chacun
- **Total** : ~5-7 minutes

---

## ✅ Vérification

### 1. Vérifier que tous les conteneurs sont UP

```bash
docker-compose ps
```

**Résultat attendu** :
```
NAME                          STATUS              PORTS
techstore-api-gateway         Up (healthy)        0.0.0.0:8080->8080/tcp
techstore-billing-service     Up (healthy)        0.0.0.0:8083->8083/tcp
techstore-eureka              Up (healthy)        0.0.0.0:8761->8761/tcp
techstore-kafka               Up (healthy)        0.0.0.0:9092->9092/tcp
techstore-order-service       Up (healthy)        0.0.0.0:8082->8082/tcp
techstore-postgres-billing    Up (healthy)        0.0.0.0:5434->5432/tcp
techstore-postgres-order      Up (healthy)        0.0.0.0:5433->5432/tcp
techstore-postgres-product    Up (healthy)        0.0.0.0:5432->5432/tcp
techstore-product-service     Up (healthy)        0.0.0.0:8081->8081/tcp
techstore-redis               Up (healthy)        0.0.0.0:6379->6379/tcp
```

### 2. Tester les endpoints

```bash
# Eureka Dashboard
curl http://localhost:8761

# Product Service Health
curl http://localhost:8081/actuator/health

# Order Service Health
curl http://localhost:8082/actuator/health

# Billing Service Health
curl http://localhost:8083/actuator/health

# API Gateway Health
curl http://localhost:8080/actuator/health

# Test API via Gateway
curl http://localhost:8080/api/categories
curl http://localhost:8080/api/products
```

### 3. Vérifier Eureka

Ouvrir : http://localhost:8761

Vous devriez voir tous les services enregistrés :
- PRODUCT-SERVICE
- ORDER-SERVICE
- BILLING-SERVICE
- API-GATEWAY

### 4. Interfaces web

- **Eureka** : http://localhost:8761
- **Kafka UI** : http://localhost:8090
- **Prometheus** : http://localhost:9090
- **Grafana** : http://localhost:3001 (admin/admin)

---

## 🔧 Commandes utiles

### Logs

```bash
# Tous les services
docker-compose logs -f

# Service spécifique
docker-compose logs -f product-service
docker-compose logs -f api-gateway

# 100 dernières lignes
docker-compose logs --tail=100 product-service
```

### Redémarrage

```bash
# Redémarrer un service
docker-compose restart product-service

# Redémarrer tous les services
docker-compose restart
```

### Rebuild

```bash
# Rebuild un service spécifique
docker-compose up -d --build product-service

# Rebuild tous les services
docker-compose up -d --build
```

### Nettoyage

```bash
# Arrêter tous les services
docker-compose down

# Arrêter et supprimer les volumes (⚠️ perte de données)
docker-compose down -v

# Supprimer les images
docker-compose down --rmi all

# Nettoyage complet
docker-compose down -v --rmi all
docker system prune -a
```

### Inspections

```bash
# État des conteneurs
docker-compose ps

# Ressources utilisées
docker stats

# Inspect un conteneur
docker inspect techstore-product-service

# Entrer dans un conteneur
docker exec -it techstore-product-service sh

# Vérifier les réseaux
docker network ls
docker network inspect techstore-network
```

---

## 🐛 Troubleshooting

### Problème : Service ne démarre pas

**1. Vérifier les logs**
```bash
docker-compose logs service-name
```

**2. Vérifier la santé**
```bash
docker-compose ps
docker inspect --format='{{.State.Health.Status}}' techstore-product-service
```

**3. Rebuild**
```bash
docker-compose up -d --build service-name
```

### Problème : "Connection refused" entre services

**Cause** : Services essaient de se connecter avant que les dépendances soient prêtes.

**Solution** : Les healthchecks et `depends_on` avec `condition: service_healthy` gèrent ça automatiquement.

**Vérifier** :
```bash
# Vérifier que Eureka est UP avant les autres
docker-compose ps eureka-server

# Attendre que tous soient healthy
watch -n 2 docker-compose ps
```

### Problème : Port déjà utilisé

**Erreur** : `Bind for 0.0.0.0:8080 failed: port is already allocated`

**Solution** :
```bash
# Trouver le processus qui utilise le port
lsof -i :8080
# ou
netstat -tuln | grep 8080

# Tuer le processus
kill -9 <PID>

# Ou changer le port dans docker-compose.yml
ports:
  - "8090:8080"  # Host:Container
```

### Problème : Out of memory

**Symptôme** : Conteneur redémarre continuellement

**Solution** :
```bash
# Augmenter la mémoire Docker
# Docker Desktop → Settings → Resources → Memory: 8GB

# Ou limiter la mémoire par service
services:
  product-service:
    deploy:
      resources:
        limits:
          memory: 1G
```

### Problème : Build échoue

**Erreur Maven** : `Could not resolve dependencies`

**Solution** :
```bash
# Nettoyer le cache Maven local
rm -rf ~/.m2/repository

# Rebuild sans cache
docker-compose build --no-cache product-service
```

### Problème : Kafka ne démarre pas

**Solution** :
```bash
# Augmenter le start_period du healthcheck
healthcheck:
  start_period: 120s  # Au lieu de 60s

# Ou démarrer manuellement
docker-compose up -d zookeeper
sleep 30
docker-compose up -d kafka
```

---

## 📊 Monitoring

### Prometheus Targets

Ouvrir : http://localhost:9090/targets

Vérifier que tous les services sont UP :
- eureka-server:8761
- product-service:8081
- order-service:8082
- billing-service:8083
- api-gateway:8080

### Grafana Dashboards

1. Ouvrir : http://localhost:3001
2. Login : admin/admin
3. Ajouter Prometheus datasource :
   - URL : http://prometheus:9090
4. Importer dashboards JVM

---

## 🚀 Déploiement en production

### 1. Utiliser des secrets

Ne pas mettre les mots de passe en dur :

```yaml
environment:
  - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
```

```bash
# .env file
POSTGRES_PASSWORD=super_secure_password
```

### 2. Utiliser des images pré-buildées

Build les images séparément :

```bash
# Build
docker build -t techstore/product-service:1.0.0 services/product-service

# Push vers registry
docker push techstore/product-service:1.0.0

# Dans docker-compose.yml
services:
  product-service:
    image: techstore/product-service:1.0.0
```

### 3. Activer HTTPS

Utiliser Nginx ou Traefik comme reverse proxy.

---

## ✅ Checklist de déploiement

```bash
☐ Dockerfiles copiés dans chaque service
☐ application-docker.yml créés
☐ docker-compose.yml à la racine
☐ Docker et Docker Compose installés
☐ Mémoire suffisante (8GB minimum)
☐ Ports disponibles (8080-8083, 8761, 5432-5434, 6379, 9092)
☐ Build réussi (docker-compose build)
☐ Services démarrés (docker-compose up -d)
☐ Tous les conteneurs healthy (docker-compose ps)
☐ Services enregistrés sur Eureka
☐ API accessible via Gateway (curl http://localhost:8080/api/products)
```

---

## 🎉 Félicitations !

Vos services TechStore sont maintenant complètement conteneurisés ! 🐳

**Commande pour tout démarrer** :
```bash
docker-compose up -d
```

**Commande pour tout arrêter** :
```bash
docker-compose down
```

**Temps de démarrage** : ~5-7 minutes  
**URL principale** : http://localhost:8080
