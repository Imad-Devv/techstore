# 🏗️ TechStore - Architecture détaillée

Ce document décrit en profondeur l'architecture de la plateforme TechStore.

---

## Table des matières

- [Vue d'ensemble](#vue-densemble)
- [Principes architecturaux](#principes-architecturaux)
- [Architecture Hexagonale](#architecture-hexagonale)
- [Domain-Driven Design](#domain-driven-design)
- [Event-Driven Architecture](#event-driven-architecture)
- [Communication inter-services](#communication-inter-services)
- [Patterns appliqués](#patterns-appliqués)
- [Schémas détaillés](#schémas-détaillés)

---

## Vue d'ensemble

TechStore est construit sur une architecture microservices qui suit les principes de :
- **Hexagonal Architecture** (Ports & Adapters)
- **Domain-Driven Design** (DDD)
- **Event-Driven Architecture** (EDA)
- **CQRS** (partial implementation)

### Objectifs architecturaux

1. **Séparation des préoccupations** : Chaque service a une responsabilité claire
2. **Indépendance** : Services déployables et scalables indépendamment
3. **Résilience** : Fail-fast avec circuit breakers
4. **Observabilité** : Monitoring et tracing complets
5. **Évolutivité** : Architecture extensible

---

## Principes architecturaux

### 1. Single Responsibility Principle (SRP)

Chaque microservice a une seule raison de changer :
- **Product Service** : Gestion du catalogue
- **Order Service** : Gestion des commandes
- **Billing Service** : Facturation

### 2. Bounded Context (DDD)

Chaque service définit son propre modèle de domaine :

```
Product Context          Order Context           Billing Context
├─ Product              ├─ Order                ├─ Invoice
├─ Category             ├─ OrderItem            ├─ InvoiceItem
├─ Stock                └─ Customer (ref)       └─ Customer (ref)
└─ Price
```

**Pas de modèle partagé** entre contextes → évite le couplage.

### 3. Database per Service

Chaque service possède sa propre base de données :

```
product-service  → techstore_products (PostgreSQL 5432)
order-service    → techstore_orders (PostgreSQL 5433)
billing-service  → techstore_billing (PostgreSQL 5434)
```

**Avantages** :
- ✅ Indépendance des schémas
- ✅ Pas de contention
- ✅ Scalabilité indépendante
- ✅ Choix technologique flexible

**Inconvénients** :
- ❌ Pas de transactions distribuées (compensées par saga pattern)
- ❌ Duplication de données (acceptée pour l'autonomie)

### 4. API First

Chaque service expose une API REST claire et versionnée :

```
/api/v1/products
/api/v1/orders
/api/v1/invoices
```

**Versioning** : Permet l'évolution sans casser les clients existants.

### 5. Asynchronous Communication

Communication via événements Kafka pour :
- ✅ Découplage temporel
- ✅ Résilience (retry automatique)
- ✅ Audit trail (historique des événements)

---

## Architecture Hexagonale

### Principes

L'architecture hexagonale (Ports & Adapters) isole la logique métier :

```
        ┌─────────────────────────────────┐
        │        BOOTSTRAP LAYER          │
        │   • Configuration               │
        │   • Dependency Injection        │
        └────────────┬────────────────────┘
                     │
        ┌────────────▼────────────────────┐
        │     INFRASTRUCTURE LAYER        │
        │   • REST Controllers (input)    │
        │   • JPA Repositories (output)   │
        │   • Kafka Publishers (output)   │
        │   • WebClient (output)          │
        └────────────┬────────────────────┘
                     │
        ┌────────────▼────────────────────┐
        │     APPLICATION LAYER           │
        │   • Use Cases                   │
        │   • DTOs                        │
        │   • Mappers                     │
        └────────────┬────────────────────┘
                     │
        ┌────────────▼────────────────────┐
        │        DOMAIN LAYER             │
        │   • Entities (Aggregates)       │
        │   • Value Objects               │
        │   • Domain Events               │
        │   • Business Rules              │
        │   • Ports (Interfaces)          │
        └─────────────────────────────────┘
```

### Couches

#### 1. Domain Layer (Cœur)

**Responsabilité** : Logique métier pure

**Contenu** :
- **Entities** : Objets avec identité (Product, Order, Invoice)
- **Value Objects** : Objets immuables sans identité (Money, Address)
- **Domain Events** : Faits métier (ProductCreated, OrderDelivered)
- **Ports** : Interfaces définissant les contrats
- **Business Rules** : Validations, invariants

**Exemple (Product)** :
```java
// domain/entity/Product.java
public class Product extends BaseEntity {
    private String name;
    private Money price;
    private Integer stock;
    
    // Business rule
    public void decrementStock(int quantity) {
        if (this.stock < quantity) {
            throw new InsufficientStockException();
        }
        this.stock -= quantity;
        registerEvent(new ProductStockUpdatedEvent(this.id, this.stock));
    }
}

// domain/port/ProductRepositoryPort.java
public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(UUID id);
}
```

**Dépendances** : AUCUNE (ni Spring, ni JPA, ni Kafka)

#### 2. Application Layer

**Responsabilité** : Orchestration des use cases

**Contenu** :
- **Use Cases** : Scénarios métier (CreateProductUseCase)
- **DTOs** : Objets de transfert
- **Mappers** : Conversions Domain ↔ DTO

**Exemple** :
```java
// application/usecase/CreateProductUseCase.java
@Service
@RequiredArgsConstructor
public class CreateProductUseCase implements UseCase<CreateProductCommand, ProductResponse> {
    
    private final ProductRepositoryPort repository;
    private final EventPublisherPort eventPublisher;
    private final ProductMapper mapper;
    
    @Override
    @Transactional
    public ProductResponse execute(CreateProductCommand command) {
        // 1. Créer l'entité Domain
        Product product = new Product(
            command.name(),
            Money.of(command.price(), "EUR"),
            command.stock(),
            command.categoryId()
        );
        
        // 2. Sauvegarder via le port
        Product saved = repository.save(product);
        
        // 3. Publier les événements
        saved.getDomainEvents().forEach(eventPublisher::publish);
        saved.clearDomainEvents();
        
        // 4. Retourner le DTO
        return mapper.toResponse(saved);
    }
}
```

**Dépendances** : Domain Layer uniquement

#### 3. Infrastructure Layer

**Responsabilité** : Implémentation des ports (adapters)

**Contenu** :
- **Input Adapters** : REST Controllers, Kafka Consumers
- **Output Adapters** : JPA Repositories, Kafka Producers, HTTP Clients

**Exemple** :
```java
// infrastructure/persistence/adapter/ProductRepositoryAdapter.java
@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    
    private final ProductJpaRepository jpaRepository;
    private final ProductJpaMapper jpaMapper;
    
    @Override
    public Product save(Product product) {
        ProductJpaEntity jpaEntity = jpaMapper.toJpaEntity(product);
        ProductJpaEntity saved = jpaRepository.save(jpaEntity);
        return jpaMapper.toDomain(saved);
    }
}

// infrastructure/rest/controller/ProductController.java
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final CreateProductUseCase createProductUseCase;
    
    @PostMapping
    public ResponseEntity<ProductResponse> create(@RequestBody ProductRequest request) {
        ProductResponse response = createProductUseCase.execute(
            new CreateProductCommand(request.name(), request.price(), ...)
        );
        return ResponseEntity.status(201).body(response);
    }
}
```

**Dépendances** : Domain, Application, frameworks (Spring, JPA, Kafka)

#### 4. Bootstrap Layer

**Responsabilité** : Configuration et wiring

**Contenu** :
- **Main Application** : Point d'entrée Spring Boot
- **Configuration Beans** : Injection des dépendances

**Exemple** :
```java
// bootstrap/ProductServiceApplication.java
@SpringBootApplication
@EnableDiscoveryClient
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}

// bootstrap/config/UseCaseConfiguration.java
@Configuration
public class UseCaseConfiguration {
    
    @Bean
    public CreateProductUseCase createProductUseCase(
            ProductRepositoryPort repository,
            EventPublisherPort eventPublisher,
            ProductMapper mapper) {
        return new CreateProductUseCase(repository, eventPublisher, mapper);
    }
}
```

### Avantages de l'hexagonale

1. **Testabilité** : Domain testable sans infrastructure
2. **Indépendance technologique** : Changer de DB/framework sans toucher au métier
3. **Clarté** : Séparation nette des responsabilités
4. **Évolutivité** : Ajout facile de nouveaux adapters

---

## Domain-Driven Design

### Tactical Patterns

#### 1. Aggregates

**Définition** : Cluster d'objets traités comme une unité

**Exemples** :
```
Order (Aggregate Root)
  ├─ OrderItem (Entity)
  ├─ OrderItem (Entity)
  └─ ...

Product (Aggregate Root)
  └─ (pas d'enfants)

Invoice (Aggregate Root)
  ├─ InvoiceItem (Entity)
  ├─ InvoiceItem (Entity)
  └─ ...
```

**Règles** :
- ✅ Accès externe uniquement via l'Aggregate Root
- ✅ Modifications atomiques (transaction)
- ✅ Identité unique pour le Root

**Exemple** :
```java
public class Order extends BaseEntity {
    private List<OrderItem> items;  // Enfants de l'agrégat
    
    // Ajout d'item : passe par le root
    public void addItem(Product product, int quantity) {
        OrderItem item = new OrderItem(product.getId(), quantity, product.getPrice());
        this.items.add(item);
        recalculateTotal();
    }
    
    // Invariant : total doit être cohérent
    private void recalculateTotal() {
        this.totalAmount = items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.ZERO, Money::add);
    }
}
```

#### 2. Value Objects

**Définition** : Objets immuables sans identité

**Exemple Money** :
```java
@Embeddable
public record Money(
    @NotNull BigDecimal amount,
    @NotNull Currency currency
) {
    public static final Money ZERO = new Money(BigDecimal.ZERO, Currency.getInstance("EUR"));
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Different currencies");
        }
        return new Money(
            this.amount.add(other.amount),
            this.currency
        );
    }
    
    public Money multiply(int factor) {
        return new Money(
            this.amount.multiply(BigDecimal.valueOf(factor)),
            this.currency
        );
    }
}
```

**Avantages** :
- ✅ Immuabilité → thread-safe
- ✅ Égalité par valeur
- ✅ Logique métier encapsulée

#### 3. Domain Events

**Définition** : Faits métier qui se sont produits

**Exemple** :
```java
public record ProductCreatedEvent(
    UUID productId,
    String name,
    Money price,
    UUID categoryId,
    Instant occurredAt
) implements DomainEvent {}

public record OrderDeliveredEvent(
    UUID orderId,
    UUID customerId,
    Instant deliveredAt
) implements DomainEvent {}
```

**Utilisation** :
```java
public class Order extends BaseEntity {
    
    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new BusinessRuleViolationException("Only SHIPPED orders can be delivered");
        }
        this.status = OrderStatus.DELIVERED;
        
        // Enregistrer l'événement
        registerEvent(new OrderDeliveredEvent(this.id, this.customerId, Instant.now()));
    }
}
```

**Publication** :
```java
// Dans le Use Case
Order delivered = order.deliver();
Order saved = repository.save(delivered);

// Publier les événements
saved.getDomainEvents().forEach(eventPublisher::publish);
saved.clearDomainEvents();
```

#### 4. Repositories

**Définition** : Abstraction pour accéder aux Aggregates

**Port (interface)** :
```java
public interface OrderRepositoryPort {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    List<Order> findByCustomerId(UUID customerId);
    List<Order> findByStatus(OrderStatus status);
}
```

**Adapter (implémentation)** :
```java
@Component
public class OrderRepositoryAdapter implements OrderRepositoryPort {
    
    private final OrderJpaRepository jpaRepository;
    
    @Override
    public Order save(Order order) {
        OrderJpaEntity jpaEntity;
        
        if (order.getVersion() == null || order.getVersion() == 0) {
            // CREATE
            jpaEntity = mapper.toJpaEntity(order);
        } else {
            // UPDATE
            jpaEntity = jpaRepository.findById(order.getId())
                .orElseThrow();
            jpaEntity.setStatus(order.getStatus());
            // ...
        }
        
        return mapper.toDomain(jpaRepository.save(jpaEntity));
    }
}
```

### Strategic Patterns

#### Bounded Contexts

Chaque microservice = un bounded context :

```
┌──────────────────────┐
│   Product Context    │
│  ┌────────────────┐  │
│  │ Product        │  │
│  │ Category       │  │
│  │ Stock          │  │
│  └────────────────┘  │
└──────────────────────┘

┌──────────────────────┐
│    Order Context     │
│  ┌────────────────┐  │
│  │ Order          │  │
│  │ OrderItem      │  │
│  │ Customer (ID)  │  │
│  └────────────────┘  │
└──────────────────────┘

┌──────────────────────┐
│   Billing Context    │
│  ┌────────────────┐  │
│  │ Invoice        │  │
│  │ InvoiceItem    │  │
│  │ Order (ID)     │  │
│  └────────────────┘  │
└──────────────────────┘
```

**Context Mapping** :
- Order → Product : **Customer/Supplier** (Order appelle Product)
- Billing → Order : **Customer/Supplier** (Billing appelle Order)
- Product → Order : **Publisher/Subscriber** (via Kafka)

#### Ubiquitous Language

Langage commun dans chaque contexte :

**Product Context** :
- Product, Category, Stock, Price, Inventory

**Order Context** :
- Order, OrderItem, Customer, Status (PENDING, CONFIRMED, SHIPPED, DELIVERED)

**Billing Context** :
- Invoice, InvoiceItem, TaxAmount, DueDate, InvoiceNumber

---

## Event-Driven Architecture

### Architecture

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│   Product   │      │    Order    │      │   Billing   │
│   Service   │      │   Service   │      │   Service   │
└──────┬──────┘      └──────┬──────┘      └──────┬──────┘
       │                    │                    │
       │ ProductCreated     │ OrderDelivered     │ InvoiceCreated
       ▼                    ▼                    ▼
┌────────────────────────────────────────────────────────┐
│                     KAFKA                               │
│  Topics:                                                │
│  • product-events (3 partitions)                       │
│  • product-stock-events (3 partitions)                 │
│  • order-events (5 partitions)                         │
│  • order-status-events (3 partitions)                  │
│  • invoice-events (3 partitions)                       │
└────────────────────────────────────────────────────────┘
       │                    │                    │
       ▼                    ▼                    ▼
   Consumers          Consumers             Consumers
```

### Topics et événements

#### product-events
```json
{
  "eventType": "ProductCreated",
  "productId": "uuid",
  "name": "MacBook Pro",
  "price": 2499.99,
  "categoryId": "uuid",
  "occurredAt": "2025-12-30T10:00:00Z"
}
```

#### product-stock-events
```json
{
  "eventType": "ProductStockUpdated",
  "productId": "uuid",
  "oldStock": 10,
  "newStock": 8,
  "reason": "ORDER_RESERVED",
  "orderId": "uuid",
  "occurredAt": "2025-12-30T10:05:00Z"
}
```

#### order-events
```json
{
  "eventType": "OrderDelivered",
  "orderId": "uuid",
  "customerId": "uuid",
  "totalAmount": 4999.98,
  "deliveredAt": "2025-12-30T15:00:00Z"
}
```

#### invoice-events
```json
{
  "eventType": "InvoiceCreated",
  "invoiceId": "uuid",
  "invoiceNumber": "INV-2025-00001",
  "orderId": "uuid",
  "totalWithTax": 5999.97,
  "createdAt": "2025-12-30T16:00:00Z"
}
```

### Patterns Event-Driven

#### 1. Event Notification

**Usage** : Informer d'un changement d'état

**Exemple** : ProductCreatedEvent notifie tous les services intéressés

**Avantages** :
- ✅ Découplage complet
- ✅ Scalabilité

**Inconvénients** :
- ❌ Pas de garantie de traitement
- ❌ Debugging complexe

#### 2. Event-Carried State Transfer

**Usage** : Événement contient toutes les données nécessaires

**Exemple** :
```json
{
  "eventType": "OrderDelivered",
  "orderId": "uuid",
  "customerId": "uuid",
  "items": [
    {
      "productId": "uuid",
      "productName": "MacBook Pro",
      "quantity": 1,
      "unitPrice": 2499.99
    }
  ],
  "totalAmount": 2499.99
}
```

**Avantages** :
- ✅ Consommateur autonome (pas d'appel REST)
- ✅ Résilience

**Inconvénients** :
- ❌ Taille des messages
- ❌ Duplication de données

#### 3. Event Sourcing (partiel)

Tous les événements métier sont stockés :

```
product-events topic (retention: 30 days)
  ├─ ProductCreated (t0)
  ├─ ProductUpdated (t1)
  ├─ ProductStockDecremented (t2)
  └─ ProductStockIncremented (t3)
```

**Avantages** :
- ✅ Audit trail complet
- ✅ Replay possible
- ✅ Debug facilité

---

## Communication inter-services

### 1. Communication synchrone (REST)

**Usage** : Validation immédiate nécessaire

**Exemple** : Order Service → Product Service

```java
// Order Service appelle Product Service pour valider le stock
@Component
@RequiredArgsConstructor
public class ProductServiceClient {
    
    private final WebClient.Builder webClientBuilder;
    
    public ProductInfo getProduct(UUID productId) {
        return webClientBuilder.build()
            .get()
            .uri("lb://product-service/api/products/{id}", productId)
            .retrieve()
            .bodyToMono(ProductInfo.class)
            .timeout(Duration.ofSeconds(5))
            .block();
    }
}
```

**Caractéristiques** :
- ✅ Load balancing automatique (`lb://`)
- ✅ Timeout configuré
- ✅ Eureka pour discovery
- ❌ Couplage temporel
- ❌ Point de défaillance

### 2. Communication asynchrone (Kafka)

**Usage** : Notification d'événements métier

**Exemple** : Billing Service consomme OrderDelivered

```java
@Component
@RequiredArgsConstructor
public class OrderItemReader implements ItemReader<OrderInfo> {
    
    private final OrderServicePort orderServicePort;
    
    @Override
    public OrderInfo read() {
        List<OrderInfo> orders = orderServicePort.getDeliveredOrdersWithoutInvoice();
        // ...
    }
}
```

**Caractéristiques** :
- ✅ Découplage temporel
- ✅ Résilience (retry automatique)
- ✅ Scalabilité
- ❌ Complexité accrue
- ❌ Eventual consistency

### 3. API Gateway (Routing)

**Usage** : Point d'entrée unique pour clients externes

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: product-service
          uri: lb://product-service
          predicates:
            - Path=/api/products/**
```

**Caractéristiques** :
- ✅ Centralisation
- ✅ Load balancing
- ✅ Circuit breaker
- ✅ Rate limiting
- ❌ SPOF (Single Point of Failure)

---

## Patterns appliqués

### 1. Repository Pattern

**Objectif** : Abstraire l'accès aux données

**Implémentation** :
```java
// Port (interface)
public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(UUID id);
}

// Adapter (implémentation)
@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    // JPA implementation
}

// Usage dans Use Case
@RequiredArgsConstructor
public class CreateProductUseCase {
    private final ProductRepositoryPort repository;
    
    public ProductResponse execute(CreateProductCommand command) {
        Product product = new Product(...);
        Product saved = repository.save(product);
        return mapper.toResponse(saved);
    }
}
```

### 2. Circuit Breaker Pattern

**Objectif** : Éviter la propagation des pannes

**Implémentation** (API Gateway) :
```yaml
resilience4j:
  circuitbreaker:
    configs:
      default:
        sliding-window-size: 10
        failure-rate-threshold: 50%
        wait-duration-in-open-state: 10s
```

**États** :
```
CLOSED (normal) → OPEN (panne détectée) → HALF_OPEN (test) → CLOSED
```

### 3. Saga Pattern (Choreography)

**Objectif** : Gérer les transactions distribuées

**Exemple** : Création de commande

```
1. Order Service : Créer Order (PENDING)
   ↓ Event: OrderCreated
2. Product Service : Réserver Stock
   ↓ Event: StockReserved
3. Order Service : Confirmer Order (CONFIRMED)

Si échec :
   ↓ Event: StockReservationFailed
   Order Service : Annuler Order → Libérer Stock
```

### 4. CQRS (partiel)

**Command** : Modifier l'état
```java
CreateProductUseCase
UpdateStockUseCase
ConfirmOrderUseCase
```

**Query** : Lire l'état
```java
GetProductByIdUseCase
GetAllProductsUseCase
GetOrdersByCustomerIdUseCase
```

**Séparation** :
- Commands modifient et émettent des événements
- Queries lisent sans modification
- Pas de read model séparé (simplification)

### 5. Adapter Pattern

**Objectif** : Découpler le domaine des frameworks

```
Domain (Product) ←→ ProductRepositoryAdapter ←→ JPA (ProductJpaEntity)
                ←→ ProductMapper ←→ REST (ProductResponse)
```

### 6. Factory Pattern

**Objectif** : Créer des objets complexes

```java
public class OrderFactory {
    
    public static Order createFrom(CreateOrderCommand command, List<Product> products) {
        List<OrderItem> items = command.items().stream()
            .map(item -> {
                Product product = products.stream()
                    .filter(p -> p.getId().equals(item.productId()))
                    .findFirst()
                    .orElseThrow();
                
                return new OrderItem(
                    product.getId(),
                    product.getName(),
                    item.quantity(),
                    product.getPrice()
                );
            })
            .toList();
        
        return new Order(command.customerId(), items);
    }
}
```

### 7. Observer Pattern (Domain Events)

**Objectif** : Notifier des changements d'état

```java
public abstract class BaseEntity {
    private List<DomainEvent> domainEvents = new ArrayList<>();
    
    protected void registerEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }
    
    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }
    
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}
```

---

## Schémas détaillés

### Flux complet : Commande → Facture

```
1. CLIENT
   POST /api/orders
   ↓
2. API GATEWAY
   Circuit Breaker, Routing
   ↓
3. ORDER SERVICE
   ├─ CreateOrderUseCase
   │   ├─ Valider commande
   │   ├─ Appeler Product Service (stock)
   │   ├─ Créer Order (PENDING)
   │   ├─ Sauvegarder Order
   │   └─ Publier OrderCreatedEvent
   ↓
4. KAFKA (order-events)
   OrderCreatedEvent
   ↓
5. PRODUCT SERVICE
   Consumer reçoit OrderCreatedEvent
   ├─ Réserver stock
   └─ Publier StockReservedEvent
   ↓
6. CLIENT (async)
   PUT /api/orders/{id}/confirm
   PUT /api/orders/{id}/ship
   PUT /api/orders/{id}/deliver
   ↓
7. ORDER SERVICE
   DeliverOrderUseCase
   ├─ Order.deliver() → DELIVERED
   ├─ Sauvegarder Order
   └─ Publier OrderDeliveredEvent
   ↓
8. KAFKA (order-events)
   OrderDeliveredEvent
   ↓
9. BILLING SERVICE (Batch)
   @Scheduled (2h du matin)
   ├─ OrderItemReader
   │   └─ Récupère orders DELIVERED
   ├─ InvoiceItemProcessor
   │   └─ Valide orders
   ├─ InvoiceItemWriter
   │   ├─ Créer Invoice
   │   ├─ Calculer TVA (20%)
   │   ├─ Générer numéro (INV-2025-XXXXX)
   │   ├─ Sauvegarder Invoice
   │   └─ Publier InvoiceCreatedEvent
   ↓
10. KAFKA (invoice-events)
    InvoiceCreatedEvent
    ↓
11. (Futur) NOTIFICATION SERVICE
    Consumer reçoit InvoiceCreatedEvent
    └─ Envoyer email client
```

### Architecture de déploiement

```
┌────────────────────────────────────────────┐
│            KUBERNETES CLUSTER              │
│                                            │
│  ┌──────────────────────────────────────┐ │
│  │         INGRESS CONTROLLER           │ │
│  │         (NGINX / Traefik)            │ │
│  └────────────┬─────────────────────────┘ │
│               │                            │
│  ┌────────────▼─────────────────────────┐ │
│  │          API GATEWAY POD             │ │
│  │          (3 replicas)                │ │
│  └────────────┬─────────────────────────┘ │
│               │                            │
│      ┌────────┼────────┬─────────┐        │
│      ▼        ▼        ▼         ▼        │
│  ┌───────┐┌───────┐┌───────┐┌────────┐   │
│  │Product││Order  ││Billing││Eureka  │   │
│  │PODs   ││PODs   ││PODs   ││POD     │   │
│  │(3x)   ││(2x)   ││(2x)   ││(1x)    │   │
│  └───┬───┘└───┬───┘└───┬───┘└────────┘   │
│      │        │        │                  │
│      └────────┼────────┘                  │
│               │                            │
│  ┌────────────▼─────────────────────────┐ │
│  │      PERSISTENT VOLUMES              │ │
│  │  • PostgreSQL (RDS / StatefulSet)    │ │
│  │  • Redis (ElastiCache / StatefulSet) │ │
│  │  • Kafka (MSK / StatefulSet)         │ │
│  └──────────────────────────────────────┘ │
│                                            │
│  ┌──────────────────────────────────────┐ │
│  │         MONITORING STACK             │ │
│  │  • Prometheus (metrics)              │ │
│  │  • Grafana (dashboards)              │ │
│  │  • Zipkin (tracing)                  │ │
│  └──────────────────────────────────────┘ │
└────────────────────────────────────────────┘
```

---

**[⬆ Retour en haut](#-techstore---architecture-détaillée)**