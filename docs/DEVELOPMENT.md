# 💻 TechStore - Guide développeur

Guide complet pour développer et contribuer au projet TechStore.

---

## Table des matières

- [Setup développement](#setup-développement)
- [Architecture du code](#architecture-du-code)
- [Standards et conventions](#standards-et-conventions)
- [Créer un nouveau service](#créer-un-nouveau-service)
- [Testing](#testing)
- [Debugging](#debugging)
- [Git Workflow](#git-workflow)
- [Bonnes pratiques](#bonnes-pratiques)

---

## Setup développement

### 1. Installation des outils

**Obligatoire** :
- [Java 21 JDK](https://adoptium.net/)
- [Maven 3.9+](https://maven.apache.org/download.cgi)
- [Docker Desktop](https://www.docker.com/products/docker-desktop)
- [Git](https://git-scm.com/downloads)

**Recommandé** :
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) (Ultimate ou Community)
- [VS Code](https://code.visualstudio.com/) avec extensions Java
- [Postman](https://www.postman.com/downloads/) ou [HTTPie](https://httpie.io/)
- [Docker Compose](https://docs.docker.com/compose/install/)

**Plugins IntelliJ recommandés** :
- Lombok
- MapStruct Support
- Spring Boot Assistant
- Docker
- Database Navigator

### 2. Cloner et setup

```bash
# Cloner le repository
git clone https://github.com/votre-username/techstore.git
cd techstore

# Créer la branche de développement
git checkout -b develop

# Build initial
mvn clean install

# Démarrer l'infrastructure Docker
docker-compose up -d

# Vérifier
docker-compose ps
```

### 3. Configuration IDE

#### IntelliJ IDEA

**1. Import du projet** :
- File → Open → Sélectionner `pom.xml` racine
- Import as Maven project
- Attendre l'indexation

**2. Configuration Java** :
- File → Project Structure
- Project SDK: Java 21
- Project language level: 21

**3. Enable Annotation Processing** :
- File → Settings → Build → Compiler → Annotation Processors
- ✅ Enable annotation processing

**4. Code Style** :
- File → Settings → Editor → Code Style → Java
- Importer : `config/intellij-code-style.xml`

**5. Run Configurations** :

**Eureka Server** :
```
Main class: com.techstore.eureka.EurekaServerApplication
VM options: -Dspring.profiles.active=dev
Working directory: $MODULE_WORKING_DIR$
Use classpath of module: eureka-server
```

**Product Service** :
```
Main class: com.techstore.product.ProductServiceApplication
VM options: -Dspring.profiles.active=dev
Working directory: $MODULE_WORKING_DIR$
Use classpath of module: product-bootstrap
```

#### VS Code

**Extensions** :
```json
{
  "recommendations": [
    "vscjava.vscode-java-pack",
    "vscjava.vscode-spring-boot-dashboard",
    "pivotal.vscode-spring-boot",
    "ms-azuretools.vscode-docker",
    "rangav.vscode-thunder-client"
  ]
}
```

### 4. Variables d'environnement

Créer `.env.dev` :
```bash
# Database
POSTGRES_USER=techstore
POSTGRES_PASSWORD=techstore

# Redis
REDIS_PASSWORD=

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Logging
LOG_LEVEL=DEBUG
```

---

## Architecture du code

### Structure d'un microservice

```
service-name/
├── pom.xml                          # Parent POM
│
├── service-domain/                  # Couche Domaine
│   ├── src/main/java/.../domain/
│   │   ├── entity/                  # Entities (Aggregates)
│   │   │   └── EntityName.java
│   │   ├── event/                   # Domain Events
│   │   │   └── EntityCreatedEvent.java
│   │   ├── exception/               # Domain Exceptions
│   │   │   └── BusinessRuleException.java
│   │   └── port/                    # Ports (Interfaces)
│   │       ├── RepositoryPort.java
│   │       └── EventPublisherPort.java
│   └── pom.xml
│
├── service-application/             # Couche Application
│   ├── src/main/java/.../application/
│   │   ├── dto/                     # DTOs
│   │   │   ├── request/
│   │   │   │   └── CreateEntityRequest.java
│   │   │   └── response/
│   │   │       └── EntityResponse.java
│   │   ├── mapper/                  # Mappers
│   │   │   └── EntityMapper.java
│   │   └── usecase/                 # Use Cases
│   │       └── CreateEntityUseCase.java
│   └── pom.xml
│
├── service-infrastructure/          # Couche Infrastructure
│   ├── src/main/java/.../infrastructure/
│   │   ├── persistence/             # Persistence
│   │   │   ├── jpa/
│   │   │   │   ├── entity/
│   │   │   │   │   └── EntityJpaEntity.java
│   │   │   │   ├── repository/
│   │   │   │   │   └── EntityJpaRepository.java
│   │   │   │   └── mapper/
│   │   │   │       └── EntityJpaMapper.java
│   │   │   └── adapter/
│   │   │       └── RepositoryAdapter.java
│   │   ├── messaging/               # Messaging
│   │   │   ├── kafka/
│   │   │   │   └── KafkaEventPublisher.java
│   │   │   └── config/
│   │   │       └── KafkaConfig.java
│   │   └── rest/                    # REST API
│   │       ├── controller/
│   │       │   └── EntityController.java
│   │       └── exception/
│   │           └── RestExceptionHandler.java
│   └── pom.xml
│
└── service-bootstrap/               # Couche Bootstrap
    ├── src/main/java/.../bootstrap/
    │   ├── ServiceApplication.java  # Main
    │   └── config/
    │       ├── UseCaseConfiguration.java
    │       └── DatabaseConfiguration.java
    ├── src/main/resources/
    │   ├── application.yml
    │   ├── application-dev.yml
    │   ├── application-prod.yml
    │   └── db/migration/
    │       └── V1__initial_schema.sql
    └── pom.xml
```

### Flux de données

```
HTTP Request
    ↓
Controller (infrastructure/rest)
    ↓
Use Case (application)
    ↓
Domain Entity (domain)
    ↓
Repository Port (domain)
    ↓
Repository Adapter (infrastructure/persistence)
    ↓
JPA Repository
    ↓
Database
```

### Dépendances entre couches

```
Bootstrap → Infrastructure → Application → Domain
                ↑                            ↑
                └────────────────────────────┘
                        (via Ports)
```

**Règle d'or** : Domain ne dépend de RIEN.

---

## Standards et conventions

### Nommage

**Classes** :
- Entity : `Product`, `Order`, `Invoice`
- Use Case : `CreateProductUseCase`, `GetProductByIdUseCase`
- Repository : `ProductRepositoryPort` (interface), `ProductRepositoryAdapter` (impl)
- Controller : `ProductController`, `OrderController`
- DTO Request : `CreateProductRequest`, `UpdateOrderRequest`
- DTO Response : `ProductResponse`, `OrderResponse`
- Event : `ProductCreatedEvent`, `OrderDeliveredEvent`

**Packages** :
```
com.techstore.<service>.domain.entity
com.techstore.<service>.domain.event
com.techstore.<service>.domain.port
com.techstore.<service>.application.usecase
com.techstore.<service>.application.dto
com.techstore.<service>.application.mapper
com.techstore.<service>.infrastructure.persistence.jpa
com.techstore.<service>.infrastructure.rest.controller
```

**Variables** :
- camelCase : `productId`, `totalAmount`
- Constants : `MAX_RETRY_ATTEMPTS`, `DEFAULT_PAGE_SIZE`

**Methods** :
- Getters : `getName()`, `getPrice()`
- Setters : `setName()`, `setPrice()`
- Booleans : `isActive()`, `hasStock()`
- Actions : `createProduct()`, `updateStock()`

### Code Style

**Google Java Style Guide** :
- Indentation : 2 spaces
- Line length : 100 characters
- Imports : wildcard after 5 imports
- Braces : always use, even for single line

**Exemple** :
```java
public class ProductService {
  
  private static final int MAX_STOCK = 10000;
  
  private final ProductRepository repository;
  
  public ProductService(ProductRepository repository) {
    this.repository = repository;
  }
  
  public Product createProduct(CreateProductRequest request) {
    if (request.price().compareTo(BigDecimal.ZERO) <= 0) {
      throw new InvalidPriceException("Price must be positive");
    }
    
    Product product = new Product(
        request.name(),
        Money.of(request.price(), Currency.getInstance("EUR")),
        request.stock()
    );
    
    return repository.save(product);
  }
}
```

### Annotations

**Spring** :
- `@Service` : Use cases
- `@Repository` : Repository adapters
- `@RestController` : Controllers
- `@Component` : Other beans
- `@Configuration` : Config classes

**Lombok** :
- `@RequiredArgsConstructor` : Constructor injection
- `@Getter` / `@Setter` : Accessors
- `@Builder` : Builder pattern
- `@Slf4j` : Logger

**Validation** :
- `@NotNull`, `@NotBlank`, `@NotEmpty`
- `@Min`, `@Max`, `@DecimalMin`, `@DecimalMax`
- `@Email`, `@Pattern`

**MapStruct** :
- `@Mapper(componentModel = "spring")`

### Gestion des exceptions

**Hiérarchie** :
```
RuntimeException
    ↓
DomainException
    ├── BusinessRuleException
    │   ├── InsufficientStockException
    │   ├── InvalidPriceException
    │   └── ...
    └── NotFoundException
        ├── ProductNotFoundException
        ├── OrderNotFoundException
        └── ...
```

**Exemple** :
```java
// Domain exception
public class InsufficientStockException extends BusinessRuleException {
  public InsufficientStockException(String productName, int available, int requested) {
    super(String.format(
        "Insufficient stock for product: %s. Available: %d, Requested: %d",
        productName, available, requested
    ));
  }
}

// Handler
@RestControllerAdvice
public class GlobalExceptionHandler {
  
  @ExceptionHandler(BusinessRuleException.class)
  public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex) {
    ErrorResponse error = new ErrorResponse(
        HttpStatus.CONFLICT.value(),
        "Business Rule Violation",
        ex.getMessage(),
        LocalDateTime.now()
    );
    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
  }
}
```

### Logging

**Niveaux** :
- `ERROR` : Erreurs nécessitant intervention
- `WARN` : Situations anormales mais gérables
- `INFO` : Événements importants (startup, shutdown, events)
- `DEBUG` : Informations détaillées (dev only)
- `TRACE` : Très détaillé (rarement utilisé)

**Exemple** :
```java
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateProductUseCase {
  
  private final ProductRepositoryPort repository;
  
  public ProductResponse execute(CreateProductCommand command) {
    log.info("Creating product: {}", command.name());
    
    try {
      Product product = new Product(command.name(), command.price(), command.stock());
      Product saved = repository.save(product);
      
      log.info("Product created with id: {}", saved.getId());
      return mapper.toResponse(saved);
      
    } catch (Exception ex) {
      log.error("Failed to create product: {}", command.name(), ex);
      throw new ProductCreationException("Failed to create product", ex);
    }
  }
}
```

---

## Créer un nouveau service

### 1. Générer la structure

```bash
# Créer les modules
cd services
mkdir -p customer-service/{customer-domain,customer-application,customer-infrastructure,customer-bootstrap}

# Créer les POMs
touch customer-service/pom.xml
touch customer-service/customer-domain/pom.xml
touch customer-service/customer-application/pom.xml
touch customer-service/customer-infrastructure/pom.xml
touch customer-service/customer-bootstrap/pom.xml
```

### 2. POM parent (customer-service/pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.techstore</groupId>
        <artifactId>techstore</artifactId>
        <version>1.0.0</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>customer-service</artifactId>
    <packaging>pom</packaging>

    <modules>
        <module>customer-domain</module>
        <module>customer-application</module>
        <module>customer-infrastructure</module>
        <module>customer-bootstrap</module>
    </modules>
</project>
```

### 3. Domain Layer

**Entity** :
```java
// customer-domain/src/main/java/.../domain/entity/Customer.java
package com.techstore.customer.domain.entity;

import com.techstore.common.domain.BaseEntity;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Customer extends BaseEntity {
  
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
  
  // Constructor privé (factory pattern)
  private Customer() {}
  
  // Factory method
  public static Customer create(String firstName, String lastName, String email, String phone) {
    Customer customer = new Customer();
    customer.id = UUID.randomUUID();
    customer.firstName = firstName;
    customer.lastName = lastName;
    customer.email = email;
    customer.phone = phone;
    customer.validate();
    return customer;
  }
  
  private void validate() {
    if (firstName == null || firstName.isBlank()) {
      throw new IllegalArgumentException("First name is required");
    }
    if (email == null || !email.contains("@")) {
      throw new IllegalArgumentException("Valid email is required");
    }
  }
  
  // Business methods
  public void updateEmail(String newEmail) {
    if (newEmail == null || !newEmail.contains("@")) {
      throw new IllegalArgumentException("Valid email is required");
    }
    this.email = newEmail;
    registerEvent(new CustomerEmailUpdatedEvent(this.id, newEmail));
  }
}
```

**Repository Port** :
```java
// customer-domain/src/main/java/.../domain/port/CustomerRepositoryPort.java
package com.techstore.customer.domain.port;

import com.techstore.customer.domain.entity.Customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {
  Customer save(Customer customer);
  Optional<Customer> findById(UUID id);
  Optional<Customer> findByEmail(String email);
}
```

### 4. Application Layer

**Use Case** :
```java
// customer-application/src/main/java/.../application/usecase/CreateCustomerUseCase.java
package com.techstore.customer.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.customer.application.dto.request.CreateCustomerRequest;
import com.techstore.customer.application.dto.response.CustomerResponse;
import com.techstore.customer.application.mapper.CustomerMapper;
import com.techstore.customer.domain.entity.Customer;
import com.techstore.customer.domain.port.CustomerRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCustomerUseCase implements UseCase<CreateCustomerRequest, CustomerResponse> {
  
  private final CustomerRepositoryPort repository;
  private final CustomerMapper mapper;
  
  @Override
  @Transactional
  public CustomerResponse execute(CreateCustomerRequest request) {
    // Vérifier email unique
    repository.findByEmail(request.email())
        .ifPresent(c -> {
          throw new EmailAlreadyExistsException(request.email());
        });
    
    // Créer customer
    Customer customer = Customer.create(
        request.firstName(),
        request.lastName(),
        request.email(),
        request.phone()
    );
    
    // Sauvegarder
    Customer saved = repository.save(customer);
    
    return mapper.toResponse(saved);
  }
}
```

### 5. Infrastructure Layer

**JPA Entity** :
```java
// customer-infrastructure/src/main/java/.../infrastructure/persistence/jpa/entity/CustomerJpaEntity.java
package com.techstore.customer.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customers")
@Data
public class CustomerJpaEntity {
  
  @Id
  private UUID id;
  
  @Column(nullable = false)
  private String firstName;
  
  @Column(nullable = false)
  private String lastName;
  
  @Column(nullable = false, unique = true)
  private String email;
  
  private String phone;
  
  @Column(nullable = false)
  private LocalDateTime createdAt;
  
  @Column(nullable = false)
  private LocalDateTime updatedAt;
  
  @Version
  private Long version;
}
```

**Controller** :
```java
// customer-infrastructure/src/main/java/.../infrastructure/rest/controller/CustomerController.java
package com.techstore.customer.infrastructure.rest.controller;

import com.techstore.customer.application.dto.request.CreateCustomerRequest;
import com.techstore.customer.application.dto.response.CustomerResponse;
import com.techstore.customer.application.usecase.CreateCustomerUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
  
  private final CreateCustomerUseCase createCustomerUseCase;
  
  @PostMapping
  public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
    CustomerResponse response = createCustomerUseCase.execute(request);
    return ResponseEntity.created(URI.create("/api/customers/" + response.id())).body(response);
  }
}
```

### 6. Bootstrap Layer

**Application** :
```java
// customer-bootstrap/src/main/java/.../bootstrap/CustomerServiceApplication.java
package com.techstore.customer.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.techstore.customer")
@EnableDiscoveryClient
public class CustomerServiceApplication {
  
  public static void main(String[] args) {
    SpringApplication.run(CustomerServiceApplication.class, args);
  }
}
```

### 7. Configuration

**application.yml** :
```yaml
server:
  port: 8084

spring:
  application:
    name: customer-service
  
  datasource:
    url: jdbc:postgresql://localhost:5435/techstore_customers
    username: techstore
    password: techstore
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

### 8. Migration Flyway

```sql
-- customer-bootstrap/src/main/resources/db/migration/V1__initial_schema.sql
CREATE TABLE customers (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_customer_email ON customers(email);
```

---

## Testing

### Structure des tests

```
src/test/java/.../
├── domain/                  # Tests unitaires Domain
│   ├── entity/
│   │   └── CustomerTest.java
│   └── ...
├── application/             # Tests Use Cases
│   └── usecase/
│       └── CreateCustomerUseCaseTest.java
└── infrastructure/          # Tests d'intégration
    ├── persistence/
    │   └── CustomerRepositoryAdapterTest.java
    └── rest/
        └── CustomerControllerTest.java
```

### Tests unitaires (Domain)

```java
@DisplayName("Customer Domain Tests")
class CustomerTest {
  
  @Test
  @DisplayName("Should create valid customer")
  void shouldCreateValidCustomer() {
    // Given
    String firstName = "John";
    String lastName = "Doe";
    String email = "john@example.com";
    String phone = "+1234567890";
    
    // When
    Customer customer = Customer.create(firstName, lastName, email, phone);
    
    // Then
    assertNotNull(customer.getId());
    assertEquals(firstName, customer.getFirstName());
    assertEquals(email, customer.getEmail());
  }
  
  @Test
  @DisplayName("Should throw exception for invalid email")
  void shouldThrowExceptionForInvalidEmail() {
    // Given
    String invalidEmail = "invalid";
    
    // When & Then
    assertThrows(IllegalArgumentException.class, () -> {
      Customer.create("John", "Doe", invalidEmail, "+123");
    });
  }
  
  @Test
  @DisplayName("Should emit event when email updated")
  void shouldEmitEventWhenEmailUpdated() {
    // Given
    Customer customer = Customer.create("John", "Doe", "john@example.com", "+123");
    String newEmail = "newemail@example.com";
    
    // When
    customer.updateEmail(newEmail);
    
    // Then
    assertEquals(newEmail, customer.getEmail());
    assertEquals(1, customer.getDomainEvents().size());
    assertTrue(customer.getDomainEvents().get(0) instanceof CustomerEmailUpdatedEvent);
  }
}
```

### Tests Use Case (Application)

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("Create Customer Use Case Tests")
class CreateCustomerUseCaseTest {
  
  @Mock
  private CustomerRepositoryPort repository;
  
  @Mock
  private CustomerMapper mapper;
  
  @InjectMocks
  private CreateCustomerUseCase useCase;
  
  @Test
  @DisplayName("Should create customer successfully")
  void shouldCreateCustomerSuccessfully() {
    // Given
    CreateCustomerRequest request = new CreateCustomerRequest(
        "John", "Doe", "john@example.com", "+123"
    );
    
    Customer customer = Customer.create(
        request.firstName(),
        request.lastName(),
        request.email(),
        request.phone()
    );
    
    CustomerResponse expectedResponse = new CustomerResponse(
        customer.getId(),
        "John",
        "Doe",
        "john@example.com",
        "+123"
    );
    
    when(repository.findByEmail(request.email())).thenReturn(Optional.empty());
    when(repository.save(any(Customer.class))).thenReturn(customer);
    when(mapper.toResponse(customer)).thenReturn(expectedResponse);
    
    // When
    CustomerResponse response = useCase.execute(request);
    
    // Then
    assertNotNull(response);
    assertEquals("John", response.firstName());
    assertEquals("john@example.com", response.email());
    
    verify(repository).findByEmail(request.email());
    verify(repository).save(any(Customer.class));
    verify(mapper).toResponse(any(Customer.class));
  }
  
  @Test
  @DisplayName("Should throw exception when email already exists")
  void shouldThrowExceptionWhenEmailExists() {
    // Given
    CreateCustomerRequest request = new CreateCustomerRequest(
        "John", "Doe", "existing@example.com", "+123"
    );
    
    Customer existingCustomer = Customer.create(
        "Jane", "Doe", "existing@example.com", "+456"
    );
    
    when(repository.findByEmail(request.email())).thenReturn(Optional.of(existingCustomer));
    
    // When & Then
    assertThrows(EmailAlreadyExistsException.class, () -> {
      useCase.execute(request);
    });
    
    verify(repository).findByEmail(request.email());
    verify(repository, never()).save(any(Customer.class));
  }
}
```

### Tests d'intégration (Infrastructure)

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@DisplayName("Customer Repository Adapter Integration Tests")
class CustomerRepositoryAdapterTest {
  
  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
      .withDatabaseName("test")
      .withUsername("test")
      .withPassword("test");
  
  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }
  
  @Autowired
  private CustomerRepositoryPort repository;
  
  @Test
  @DisplayName("Should save and retrieve customer")
  void shouldSaveAndRetrieveCustomer() {
    // Given
    Customer customer = Customer.create("John", "Doe", "john@example.com", "+123");
    
    // When
    Customer saved = repository.save(customer);
    Optional<Customer> retrieved = repository.findById(saved.getId());
    
    // Then
    assertTrue(retrieved.isPresent());
    assertEquals("John", retrieved.get().getFirstName());
    assertEquals("john@example.com", retrieved.get().getEmail());
  }
}
```

### Tests REST (Controller)

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DisplayName("Customer Controller Integration Tests")
class CustomerControllerTest {
  
  @Autowired
  private MockMvc mockMvc;
  
  @Autowired
  private ObjectMapper objectMapper;
  
  @Test
  @DisplayName("Should create customer via REST API")
  void shouldCreateCustomerViaRestApi() throws Exception {
    // Given
    CreateCustomerRequest request = new CreateCustomerRequest(
        "John", "Doe", "john@example.com", "+123"
    );
    
    // When & Then
    mockMvc.perform(post("/api/customers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.firstName").value("John"))
        .andExpect(jsonPath("$.email").value("john@example.com"));
  }
  
  @Test
  @DisplayName("Should return 400 for invalid request")
  void shouldReturn400ForInvalidRequest() throws Exception {
    // Given
    CreateCustomerRequest request = new CreateCustomerRequest(
        "", "Doe", "invalid-email", "+123"
    );
    
    // When & Then
    mockMvc.perform(post("/api/customers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }
}
```

### Lancer les tests

```bash
# Tous les tests
mvn test

# Tests d'un service
cd services/customer-service
mvn test

# Tests unitaires uniquement
mvn test -DskipITs

# Tests d'intégration uniquement
mvn verify -DskipUTs

# Avec couverture
mvn test jacoco:report
# Rapport : target/site/jacoco/index.html

# Test spécifique
mvn test -Dtest=CustomerTest

# Mode debug
mvn test -Dmaven.surefire.debug
```

---

## Debugging

### IntelliJ IDEA

**1. Debug un service** :
- Clic droit sur Run Configuration → Debug
- Ou : Icône debug à côté de la class main

**2. Breakpoints** :
- Clic gauche dans la marge
- Breakpoint conditionnel : Clic droit → Condition

**3. Debug REST endpoints** :
- HTTP Client intégré : Tools → HTTP Client
- Créer fichier `.http` :

```http
### Create Customer
POST http://localhost:8084/api/customers
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phone": "+123"
}
```

### Remote Debugging

```bash
# Démarrer avec remote debug
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -jar app.jar

# Dans IntelliJ : Run → Edit Configurations → + → Remote JVM Debug
# Host: localhost, Port: 5005
```

### Logs

**Augmenter le niveau de log** :
```yaml
# application-dev.yml
logging:
  level:
    com.techstore: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### Docker Debugging

```bash
# Logs d'un container
docker logs -f techstore-product

# Exec dans un container
docker exec -it techstore-product /bin/sh

# Inspecter un container
docker inspect techstore-product
```

---

## Git Workflow

### Branches

```
main (production)
  └── develop (intégration)
       ├── feature/customer-service
       ├── feature/payment-service
       ├── bugfix/order-validation
       └── hotfix/security-patch
```

### Workflow

```bash
# 1. Créer une branche feature
git checkout develop
git pull
git checkout -b feature/customer-service

# 2. Développer
# ... code ...

# 3. Commit (Conventional Commits)
git add .
git commit -m "feat(customer): add customer service with CRUD operations"

# 4. Push
git push origin feature/customer-service

# 5. Pull Request vers develop
# Via GitHub / GitLab UI

# 6. Après merge : supprimer la branche
git checkout develop
git pull
git branch -d feature/customer-service
```

### Conventional Commits

```
<type>(<scope>): <subject>

Types:
- feat: nouvelle fonctionnalité
- fix: correction de bug
- docs: documentation
- style: formatage
- refactor: refactoring
- test: ajout/modification tests
- chore: tâches maintenance
```

**Exemples** :
```bash
git commit -m "feat(customer): add customer registration endpoint"
git commit -m "fix(order): resolve stock validation bug"
git commit -m "docs(readme): update installation instructions"
git commit -m "test(product): add unit tests for Product entity"
git commit -m "refactor(billing): simplify invoice generation logic"
```

---

## Bonnes pratiques

### Domain-Driven Design

1. **Aggregate boundaries** : Garder les aggregates petits
2. **Ubiquitous language** : Utiliser le vocabulaire métier
3. **Bounded contexts** : Chaque service = un contexte

### Architecture Hexagonale

1. **Domain first** : Commencer par le domaine
2. **Ports before adapters** : Définir les interfaces avant implémentation
3. **No frameworks in domain** : Domain pur Java

### SOLID Principles

- **S**ingle Responsibility : Une classe = une responsabilité
- **O**pen/Closed : Ouvert extension, fermé modification
- **L**iskov Substitution : Substitution sans casser
- **I**nterface Segregation : Petites interfaces spécifiques
- **D**ependency Inversion : Dépendre d'abstractions

### Clean Code

```java
// ❌ Bad
public void process(String d) {
  if(d!=null&&d.length()>0){
    System.out.println(d);
  }
}

// ✅ Good
public void processData(String data) {
  if (isValid(data)) {
    logger.info("Processing data: {}", data);
  }
}

private boolean isValid(String data) {
  return data != null && !data.isEmpty();
}
```

### Performance

1. **Connection pooling** : HikariCP configuré
2. **Caching** : Redis pour données fréquentes
3. **Batch processing** : Spring Batch pour volumes
4. **Indexes** : Sur colonnes fréquemment requêtées
5. **Lazy loading** : JPA fetch type LAZY

### Sécurité

1. **Input validation** : Bean Validation sur DTOs
2. **SQL injection** : PreparedStatements (JPA)
3. **Secrets** : Jamais dans le code
4. **Logging** : Ne pas logger passwords/tokens
5. **Dependencies** : Scanner vulnerabilités

---

**[⬆ Retour en haut](#-techstore---guide-développeur)**
