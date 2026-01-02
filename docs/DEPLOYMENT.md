# 🚀 TechStore - Guide de déploiement

Guide complet pour déployer TechStore en production.

---

## Table des matières

- [Vue d'ensemble](#vue-densemble)
- [Prérequis production](#prérequis-production)
- [Déploiement Docker](#déploiement-docker)
- [Déploiement Kubernetes](#déploiement-kubernetes)
- [Déploiement Cloud](#déploiement-cloud)
- [Configuration production](#configuration-production)
- [Monitoring production](#monitoring-production)
- [Maintenance](#maintenance)

---

## Vue d'ensemble

### Environnements

| Environnement | Usage | URL |
|---------------|-------|-----|
| **Development** | Développement local | localhost |
| **Staging** | Tests pré-production | staging.techstore.com |
| **Production** | Production live | api.techstore.com |

### Architecture de déploiement

```
┌───────────────────────────────────────┐
│           Load Balancer               │
│        (ALB / NGINX / Traefik)        │
└────────────┬──────────────────────────┘
             │
    ┌────────┼────────┬─────────┐
    ▼        ▼        ▼         ▼
┌─────────┐┌─────────┐┌─────────┐┌─────────┐
│Gateway  ││Product  ││Order    ││Billing  │
│3 pods   ││3 pods   ││2 pods   ││2 pods   │
└────┬────┘└────┬────┘└────┬────┘└────┬────┘
     │          │          │          │
     └──────────┼──────────┴──────────┘
                │
       ┌────────┴────────┐
       ▼                 ▼
┌─────────────┐   ┌─────────────┐
│  Databases  │   │  Messaging  │
│• PostgreSQL │   │• Kafka      │
│• Redis      │   │• Zookeeper  │
└─────────────┘   └─────────────┘
```

---

## Prérequis production

### Infrastructure

**Minimum** :
- **CPU** : 8 cores (16 recommandé)
- **RAM** : 16 GB (32 GB recommandé)
- **Disque** : 100 GB SSD
- **Réseau** : 1 Gbps

**Services requis** :
- PostgreSQL 16 (ou RDS Aurora)
- Redis 7 (ou ElastiCache)
- Kafka 3.6 (ou Amazon MSK)
- Load Balancer (ALB, NGINX, etc.)

### Logiciels

- Docker 24+
- Kubernetes 1.28+ (si K8s)
- kubectl
- Helm 3+ (optionnel)

### Secrets

- **Databases credentials** (PostgreSQL)
- **Redis password**
- **Kafka certificates** (si SSL)
- **JWT secret keys** (pour authentification)
- **SSL/TLS certificates**

---

## Déploiement Docker

### 1. Build des images

#### Créer les Dockerfiles

**Product Service** (`services/product-service/Dockerfile`) :
```dockerfile
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy Maven files
COPY pom.xml .
COPY product-domain/pom.xml product-domain/
COPY product-application/pom.xml product-application/
COPY product-infrastructure/pom.xml product-infrastructure/
COPY product-bootstrap/pom.xml product-bootstrap/

# Download dependencies
RUN apk add --no-cache maven
RUN mvn dependency:go-offline

# Copy source code
COPY product-domain product-domain/
COPY product-application product-application/
COPY product-infrastructure product-infrastructure/
COPY product-bootstrap product-bootstrap/

# Build
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy JAR
COPY --from=builder /app/product-bootstrap/target/*.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8081/actuator/health || exit 1

# Expose port
EXPOSE 8081

# Run
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
```

**Répéter pour** : Order Service, Billing Service, API Gateway

#### Build et tag

```bash
# Product Service
cd services/product-service
docker build -t techstore/product-service:1.0.0 .
docker tag techstore/product-service:1.0.0 techstore/product-service:latest

# Order Service
cd ../order-service
docker build -t techstore/order-service:1.0.0 .
docker tag techstore/order-service:1.0.0 techstore/order-service:latest

# Billing Service
cd ../billing-service
docker build -t techstore/billing-service:1.0.0 .
docker tag techstore/billing-service:1.0.0 techstore/billing-service:latest

# API Gateway
cd ../../infrastructure/api-gateway
docker build -t techstore/api-gateway:1.0.0 .
docker tag techstore/api-gateway:1.0.0 techstore/api-gateway:latest

# Eureka Server
cd ../eureka-server
docker build -t techstore/eureka-server:1.0.0 .
docker tag techstore/eureka-server:1.0.0 techstore/eureka-server:latest
```

### 2. Push vers Registry

```bash
# Login vers Docker Hub
docker login

# Ou vers un registry privé
docker login registry.techstore.com

# Push des images
docker push techstore/product-service:1.0.0
docker push techstore/product-service:latest
docker push techstore/order-service:1.0.0
docker push techstore/order-service:latest
docker push techstore/billing-service:1.0.0
docker push techstore/billing-service:latest
docker push techstore/api-gateway:1.0.0
docker push techstore/api-gateway:latest
docker push techstore/eureka-server:1.0.0
docker push techstore/eureka-server:latest
```

### 3. Docker Compose Production

**docker-compose.prod.yml** :
```yaml
version: '3.8'

services:
  # Eureka Server
  eureka-server:
    image: techstore/eureka-server:1.0.0
    container_name: eureka-prod
    ports:
      - "8761:8761"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    networks:
      - techstore-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  # Product Service
  product-service:
    image: techstore/product-service:1.0.0
    deploy:
      replicas: 3
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-product:5432/techstore_products
      - SPRING_DATASOURCE_USERNAME=${POSTGRES_USER}
      - SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD}
      - SPRING_DATA_REDIS_HOST=redis
      - SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
    networks:
      - techstore-network
    depends_on:
      - postgres-product
      - redis
      - kafka
      - eureka-server
    restart: unless-stopped

  # Order Service
  order-service:
    image: techstore/order-service:1.0.0
    deploy:
      replicas: 2
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-order:5432/techstore_orders
      - SPRING_DATASOURCE_USERNAME=${POSTGRES_USER}
      - SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD}
      - SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
    networks:
      - techstore-network
    depends_on:
      - postgres-order
      - kafka
      - eureka-server
    restart: unless-stopped

  # Billing Service
  billing-service:
    image: techstore/billing-service:1.0.0
    deploy:
      replicas: 2
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-billing:5432/techstore_billing
      - SPRING_DATASOURCE_USERNAME=${POSTGRES_USER}
      - SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD}
      - SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
    networks:
      - techstore-network
    depends_on:
      - postgres-billing
      - kafka
      - eureka-server
    restart: unless-stopped

  # API Gateway
  api-gateway:
    image: techstore/api-gateway:1.0.0
    deploy:
      replicas: 3
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
    networks:
      - techstore-network
    depends_on:
      - eureka-server
    restart: unless-stopped

  # PostgreSQL Product
  postgres-product:
    image: postgres:16-alpine
    environment:
      - POSTGRES_DB=techstore_products
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - postgres-product-data:/var/lib/postgresql/data
    networks:
      - techstore-network
    restart: unless-stopped

  # PostgreSQL Order
  postgres-order:
    image: postgres:16-alpine
    environment:
      - POSTGRES_DB=techstore_orders
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - postgres-order-data:/var/lib/postgresql/data
    networks:
      - techstore-network
    restart: unless-stopped

  # PostgreSQL Billing
  postgres-billing:
    image: postgres:16-alpine
    environment:
      - POSTGRES_DB=techstore_billing
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - postgres-billing-data:/var/lib/postgresql/data
    networks:
      - techstore-network
    restart: unless-stopped

  # Redis
  redis:
    image: redis:7-alpine
    command: redis-server --requirepass ${REDIS_PASSWORD}
    volumes:
      - redis-data:/data
    networks:
      - techstore-network
    restart: unless-stopped

  # Kafka
  kafka:
    image: confluentinc/cp-kafka:7.5.0
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
    volumes:
      - kafka-data:/var/lib/kafka/data
    networks:
      - techstore-network
    depends_on:
      - zookeeper
    restart: unless-stopped

  # Zookeeper
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
    volumes:
      - zookeeper-data:/var/lib/zookeeper
    networks:
      - techstore-network
    restart: unless-stopped

  # Prometheus
  prometheus:
    image: prom/prometheus:latest
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus/prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus-data:/prometheus
    networks:
      - techstore-network
    restart: unless-stopped

  # Grafana
  grafana:
    image: grafana/grafana:latest
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_USER=${GRAFANA_ADMIN_USER}
      - GF_SECURITY_ADMIN_PASSWORD=${GRAFANA_ADMIN_PASSWORD}
    volumes:
      - ./grafana:/etc/grafana/provisioning
      - grafana-data:/var/lib/grafana
    networks:
      - techstore-network
    restart: unless-stopped

networks:
  techstore-network:
    driver: bridge

volumes:
  postgres-product-data:
  postgres-order-data:
  postgres-billing-data:
  redis-data:
  kafka-data:
  zookeeper-data:
  prometheus-data:
  grafana-data:
```

### 4. Déployer

```bash
# Créer .env.prod
cat > .env.prod << EOF
POSTGRES_USER=techstore
POSTGRES_PASSWORD=secure_password_here
REDIS_PASSWORD=secure_redis_password
GRAFANA_ADMIN_USER=admin
GRAFANA_ADMIN_PASSWORD=secure_grafana_password
EOF

# Déployer
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d

# Vérifier
docker-compose -f docker-compose.prod.yml ps
```

---

## Déploiement Kubernetes

### 1. Créer les manifests

**Namespace** :
```yaml
# k8s/namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: techstore
```

**Product Service Deployment** :
```yaml
# k8s/product-service-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: product-service
  namespace: techstore
  labels:
    app: product-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: product-service
  template:
    metadata:
      labels:
        app: product-service
    spec:
      containers:
      - name: product-service
        image: techstore/product-service:1.0.0
        ports:
        - containerPort: 8081
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: product-url
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: password
        - name: SPRING_DATA_REDIS_HOST
          value: "redis-service"
        - name: SPRING_KAFKA_BOOTSTRAP_SERVERS
          value: "kafka-service:9092"
        - name: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
          value: "http://eureka-service:8761/eureka/"
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8081
          initialDelaySeconds: 60
          periodSeconds: 10
          timeoutSeconds: 5
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8081
          initialDelaySeconds: 30
          periodSeconds: 5
          timeoutSeconds: 3
---
apiVersion: v1
kind: Service
metadata:
  name: product-service
  namespace: techstore
spec:
  selector:
    app: product-service
  ports:
  - port: 8081
    targetPort: 8081
  type: ClusterIP
```

**Secrets** :
```yaml
# k8s/secrets.yaml
apiVersion: v1
kind: Secret
metadata:
  name: postgres-secret
  namespace: techstore
type: Opaque
stringData:
  username: techstore
  password: secure_password_here
  product-url: jdbc:postgresql://postgres-product:5432/techstore_products
  order-url: jdbc:postgresql://postgres-order:5432/techstore_orders
  billing-url: jdbc:postgresql://postgres-billing:5432/techstore_billing
```

**ConfigMap** :
```yaml
# k8s/configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
  namespace: techstore
data:
  application.yaml: |
    spring:
      profiles:
        active: prod
    eureka:
      client:
        serviceUrl:
          defaultZone: http://eureka-service:8761/eureka/
```

**Ingress** :
```yaml
# k8s/ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: techstore-ingress
  namespace: techstore
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
spec:
  tls:
  - hosts:
    - api.techstore.com
    secretName: techstore-tls
  rules:
  - host: api.techstore.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: api-gateway
            port:
              number: 8080
```

### 2. Déployer sur K8s

```bash
# Créer namespace
kubectl apply -f k8s/namespace.yaml

# Créer secrets
kubectl apply -f k8s/secrets.yaml

# Déployer services
kubectl apply -f k8s/

# Vérifier
kubectl get pods -n techstore
kubectl get services -n techstore
kubectl get ingress -n techstore

# Logs
kubectl logs -f deployment/product-service -n techstore
```

### 3. Helm Chart (optionnel)

```bash
# Créer un Helm chart
helm create techstore

# Structure
techstore/
├── Chart.yaml
├── values.yaml
├── templates/
│   ├── deployment.yaml
│   ├── service.yaml
│   ├── ingress.yaml
│   └── ...

# Installer
helm install techstore ./techstore -n techstore --create-namespace

# Upgrader
helm upgrade techstore ./techstore -n techstore

# Rollback
helm rollback techstore -n techstore
```

---

## Déploiement Cloud

### AWS ECS Fargate

**Architecture** :
```
CloudFront → ALB → ECS Tasks (Fargate)
                  ├─ Product Service (3 tasks)
                  ├─ Order Service (2 tasks)
                  ├─ Billing Service (2 tasks)
                  └─ API Gateway (3 tasks)
                          │
                  ┌───────┴───────┐
                  ▼               ▼
              RDS Aurora      Amazon MSK
             (PostgreSQL)       (Kafka)
```

**Étapes** :

1. **Créer Task Definitions**
```json
{
  "family": "product-service",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "containerDefinitions": [
    {
      "name": "product-service",
      "image": "techstore/product-service:1.0.0",
      "portMappings": [
        {
          "containerPort": 8081,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_PROFILES_ACTIVE",
          "value": "prod"
        }
      ],
      "secrets": [
        {
          "name": "SPRING_DATASOURCE_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:..."
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/product-service",
          "awslogs-region": "us-east-1",
          "awslogs-stream-prefix": "ecs"
        }
      }
    }
  ]
}
```

2. **Créer ECS Service**
```bash
aws ecs create-service \
  --cluster techstore-cluster \
  --service-name product-service \
  --task-definition product-service:1 \
  --desired-count 3 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxx],securityGroups=[sg-xxx],assignPublicIp=ENABLED}"
```

3. **Configurer ALB**
```bash
# Créer Target Group
aws elbv2 create-target-group \
  --name product-service-tg \
  --protocol HTTP \
  --port 8081 \
  --vpc-id vpc-xxx \
  --target-type ip \
  --health-check-path /actuator/health

# Associer au service
aws ecs update-service \
  --cluster techstore-cluster \
  --service product-service \
  --load-balancers targetGroupArn=arn:aws:elasticloadbalancing:...,containerName=product-service,containerPort=8081
```

### GCP Cloud Run

```bash
# Build et push vers GCR
gcloud builds submit --tag gcr.io/PROJECT_ID/product-service:1.0.0

# Déployer
gcloud run deploy product-service \
  --image gcr.io/PROJECT_ID/product-service:1.0.0 \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars "SPRING_PROFILES_ACTIVE=prod" \
  --set-secrets "DB_PASSWORD=db-password:latest" \
  --min-instances 1 \
  --max-instances 10 \
  --cpu 2 \
  --memory 2Gi
```

---

## Configuration production

### application-prod.yml

```yaml
# Product Service - application-prod.yml
server:
  port: 8081
  shutdown: graceful

spring:
  application:
    name: product-service
  
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: false
        jdbc:
          batch_size: 20
  
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST}
      port: 6379
      password: ${SPRING_DATA_REDIS_PASSWORD:}
      timeout: 2000ms
  
  kafka:
    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS}
    producer:
      retries: 3
      acks: all
      compression-type: snappy

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_CLIENT_SERVICEURL_DEFAULTZONE}
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      probes:
        enabled: true
      show-details: when-authorized
  metrics:
    export:
      prometheus:
        enabled: true

logging:
  level:
    root: INFO
    com.techstore: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### Variables d'environnement

```bash
# Database
export SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db:5432/techstore_products
export SPRING_DATASOURCE_USERNAME=techstore
export SPRING_DATASOURCE_PASSWORD=secure_password

# Redis
export SPRING_DATA_REDIS_HOST=prod-redis.cache.amazonaws.com
export SPRING_DATA_REDIS_PASSWORD=secure_redis_password

# Kafka
export SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka-prod:9092

# Eureka
export EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-prod:8761/eureka/

# Logging
export LOGGING_LEVEL_ROOT=INFO
export LOGGING_LEVEL_COM_TECHSTORE=INFO
```

---

## Monitoring production

### Prometheus Production

```yaml
# prometheus/prometheus.yml
global:
  scrape_interval: 15s
  evaluation_interval: 15s
  external_labels:
    cluster: 'production'
    environment: 'prod'

scrape_configs:
  - job_name: 'product-service'
    kubernetes_sd_configs:
      - role: pod
        namespaces:
          names:
            - techstore
    relabel_configs:
      - source_labels: [__meta_kubernetes_pod_label_app]
        action: keep
        regex: product-service
      - source_labels: [__meta_kubernetes_pod_ip]
        target_label: __address__
        replacement: $1:8081
      - source_labels: [__meta_kubernetes_pod_name]
        target_label: pod_name

# Alerting rules
rule_files:
  - /etc/prometheus/alerts/*.yml
```

### Alertes Prometheus

```yaml
# prometheus/alerts/services.yml
groups:
  - name: services
    interval: 30s
    rules:
      - alert: ServiceDown
        expr: up{job=~".*-service"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Service {{ $labels.job }} is down"
          description: "{{ $labels.job }} has been down for more than 1 minute"
      
      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.05
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High error rate on {{ $labels.application }}"
          description: "Error rate is {{ $value }} for {{ $labels.application }}"
      
      - alert: HighLatency
        expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 2
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High latency on {{ $labels.application }}"
          description: "P95 latency is {{ $value }}s for {{ $labels.application }}"
```

### Grafana Production

```yaml
# grafana/datasources.yml
apiVersion: 1

datasources:
  - name: Prometheus
    type: prometheus
    access: proxy
    url: http://prometheus:9090
    isDefault: true
    editable: false
```

---

## Maintenance

### Backup

**Bases de données** :
```bash
# Backup PostgreSQL
pg_dump -h prod-db -U techstore techstore_products > backup_products_$(date +%Y%m%d).sql
pg_dump -h prod-db -U techstore techstore_orders > backup_orders_$(date +%Y%m%d).sql
pg_dump -h prod-db -U techstore techstore_billing > backup_billing_$(date +%Y%m%d).sql

# Backup Redis (si persistence activée)
redis-cli --rdb /backup/dump.rdb
```

**Automatisation** :
```bash
# Cron job (tous les jours à 3h du matin)
0 3 * * * /scripts/backup-databases.sh
```

### Restore

```bash
# Restore PostgreSQL
psql -h prod-db -U techstore techstore_products < backup_products_20251230.sql

# Restore Redis
redis-cli --rdb /backup/dump.rdb
```

### Rolling Updates

**Kubernetes** :
```bash
# Update image
kubectl set image deployment/product-service product-service=techstore/product-service:1.1.0 -n techstore

# Rollout status
kubectl rollout status deployment/product-service -n techstore

# Rollback si problème
kubectl rollout undo deployment/product-service -n techstore
```

**Docker Compose** :
```bash
# Pull nouvelle image
docker-compose -f docker-compose.prod.yml pull product-service

# Recreate avec zero downtime
docker-compose -f docker-compose.prod.yml up -d --no-deps product-service
```

### Scaling

**Kubernetes** :
```bash
# Scale manuellement
kubectl scale deployment/product-service --replicas=5 -n techstore

# Horizontal Pod Autoscaler
kubectl autoscale deployment product-service \
  --cpu-percent=70 \
  --min=3 \
  --max=10 \
  -n techstore
```

**Docker Swarm** :
```bash
docker service scale techstore_product-service=5
```

### Logs

**Kubernetes** :
```bash
# Logs d'un pod
kubectl logs -f pod/product-service-xxx -n techstore

# Logs de tous les pods du deployment
kubectl logs -f deployment/product-service -n techstore

# Logs des 100 dernières lignes
kubectl logs --tail=100 pod/product-service-xxx -n techstore
```

**Centralisés (ELK)** :
```bash
# Elasticsearch query
curl -X GET "localhost:9200/techstore-logs-*/_search?pretty" -H 'Content-Type: application/json' -d'
{
  "query": {
    "match": {
      "level": "ERROR"
    }
  }
}
'
```

### Health Checks

```bash
# Check tous les services
for service in product order billing gateway; do
  echo "Checking $service..."
  curl -f http://prod-gateway.techstore.com/actuator/health || echo "$service FAIL"
done

# Check Prometheus targets
curl http://prometheus:9090/api/v1/targets | jq '.data.activeTargets[] | select(.health != "up")'

# Check Kafka
kafka-broker-api-versions --bootstrap-server kafka-prod:9092
```

---

**[⬆ Retour en haut](#-techstore---guide-de-déploiement)**
