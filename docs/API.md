# 📚 TechStore - Documentation API

Documentation complète de toutes les APIs REST de la plateforme TechStore.

---

## Table des matières

- [Vue d'ensemble](#vue-densemble)
- [Conventions](#conventions)
- [Authentification](#authentification)
- [Product Service API](#product-service-api)
- [Order Service API](#order-service-api)
- [Billing Service API](#billing-service-api)
- [Codes d'erreur](#codes-derreur)
- [Exemples complets](#exemples-complets)

---

## Vue d'ensemble

**Base URL** : `http://localhost:8080/api` (via API Gateway)

**Format** : JSON  
**Encoding** : UTF-8  
**Versioning** : `/api/v1` (futur)

### Points d'accès

| Service | Base Path | Port direct | Via Gateway |
|---------|-----------|-------------|-------------|
| Product Service | `/api` | 8081 | 8080 |
| Order Service | `/api` | 8082 | 8080 |
| Billing Service | `/api` | 8083 | 8080 |

**Recommandation** : Toujours utiliser le Gateway (port 8080) en production.

---

## Conventions

### HTTP Methods

| Method | Usage | Idempotent |
|--------|-------|------------|
| GET | Récupération de ressources | ✅ |
| POST | Création de ressources | ❌ |
| PUT | Mise à jour complète | ✅ |
| PATCH | Mise à jour partielle | ❌ |
| DELETE | Suppression de ressources | ✅ |

### Status Codes

| Code | Signification | Usage |
|------|---------------|-------|
| 200 | OK | Succès (GET, PUT) |
| 201 | Created | Ressource créée (POST) |
| 204 | No Content | Succès sans corps (DELETE) |
| 400 | Bad Request | Validation échouée |
| 404 | Not Found | Ressource inexistante |
| 409 | Conflict | Conflit (ex: stock insuffisant) |
| 500 | Internal Server Error | Erreur serveur |
| 503 | Service Unavailable | Service down (circuit breaker) |

### Headers

**Request Headers** :
```http
Content-Type: application/json
Accept: application/json
X-Request-ID: uuid (optionnel, pour traçabilité)
```

**Response Headers** :
```http
Content-Type: application/json
X-Gateway-Response: API-Gateway
X-Request-ID: uuid (si fourni dans request)
```

### Pagination

```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

**Query parameters** :
- `page` : Numéro de page (0-indexed)
- `size` : Taille de page (default: 20, max: 100)
- `sort` : Tri (ex: `name,asc` ou `createdAt,desc`)

---

## Authentification

**Statut actuel** : ❌ Pas d'authentification (développement uniquement)

**Production** : 🔒 JWT Bearer Token

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Product Service API

### Endpoints disponibles

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/products` | GET | Liste tous les produits |
| `/api/products` | POST | Créer un produit |
| `/api/products/{id}` | GET | Détails d'un produit |
| `/api/products/{id}` | PUT | Mettre à jour un produit |
| `/api/products/{id}` | DELETE | Supprimer un produit |
| `/api/products/{id}/stock` | PATCH | Ajuster le stock |
| `/api/categories` | GET | Liste toutes les catégories |
| `/api/categories` | POST | Créer une catégorie |
| `/api/categories/{id}` | GET | Détails d'une catégorie |

---

### GET /api/products

Récupère la liste de tous les produits.

**Request** :
```http
GET /api/products HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Query Parameters** :
- `categoryId` (optional) : Filtrer par catégorie
- `page` (optional) : Numéro de page (default: 0)
- `size` (optional) : Taille de page (default: 20)

**Response 200 OK** :
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "MacBook Pro M3",
    "description": "Latest MacBook with M3 chip, 16GB RAM, 512GB SSD",
    "price": 2499.99,
    "currency": "EUR",
    "stock": 10,
    "categoryId": "660e8400-e29b-41d4-a716-446655440001",
    "categoryName": "Electronics",
    "createdAt": "2025-12-30T10:00:00Z",
    "updatedAt": "2025-12-30T10:00:00Z"
  }
]
```

**Curl Example** :
```bash
curl http://localhost:8080/api/products | jq '.'
```

---

### POST /api/products

Crée un nouveau produit.

**Request** :
```http
POST /api/products HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "MacBook Pro M3",
  "description": "Latest MacBook with M3 chip",
  "price": 2499.99,
  "stock": 10,
  "categoryId": "660e8400-e29b-41d4-a716-446655440001"
}
```

**Request Body** :
```json
{
  "name": "string (required, 1-255 chars)",
  "description": "string (required, 1-2000 chars)",
  "price": "number (required, > 0)",
  "stock": "integer (required, >= 0)",
  "categoryId": "uuid (required)"
}
```

**Response 201 Created** :
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "MacBook Pro M3",
  "description": "Latest MacBook with M3 chip",
  "price": 2499.99,
  "currency": "EUR",
  "stock": 10,
  "categoryId": "660e8400-e29b-41d4-a716-446655440001",
  "categoryName": "Electronics",
  "createdAt": "2025-12-30T10:00:00Z",
  "updatedAt": "2025-12-30T10:00:00Z"
}
```

**Response 400 Bad Request** :
```json
{
  "timestamp": "2025-12-30T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "name",
      "message": "must not be blank"
    },
    {
      "field": "price",
      "message": "must be greater than 0"
    }
  ],
  "path": "/api/products"
}
```

**Curl Example** :
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "MacBook Pro M3",
    "description": "Latest MacBook with M3 chip",
    "price": 2499.99,
    "stock": 10,
    "categoryId": "660e8400-e29b-41d4-a716-446655440001"
  }' | jq '.'
```

---

### GET /api/products/{id}

Récupère les détails d'un produit spécifique.

**Request** :
```http
GET /api/products/550e8400-e29b-41d4-a716-446655440000 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response 200 OK** :
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "MacBook Pro M3",
  "description": "Latest MacBook with M3 chip",
  "price": 2499.99,
  "currency": "EUR",
  "stock": 10,
  "categoryId": "660e8400-e29b-41d4-a716-446655440001",
  "categoryName": "Electronics",
  "createdAt": "2025-12-30T10:00:00Z",
  "updatedAt": "2025-12-30T10:00:00Z"
}
```

**Response 404 Not Found** :
```json
{
  "timestamp": "2025-12-30T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/products/550e8400-e29b-41d4-a716-446655440000"
}
```

**Curl Example** :
```bash
curl http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000 | jq '.'
```

---

### PUT /api/products/{id}

Met à jour un produit existant.

**Request** :
```http
PUT /api/products/550e8400-e29b-41d4-a716-446655440000 HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "MacBook Pro M3 Max",
  "description": "Updated description",
  "price": 2999.99,
  "stock": 8,
  "categoryId": "660e8400-e29b-41d4-a716-446655440001"
}
```

**Response 200 OK** :
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "MacBook Pro M3 Max",
  "description": "Updated description",
  "price": 2999.99,
  "currency": "EUR",
  "stock": 8,
  "categoryId": "660e8400-e29b-41d4-a716-446655440001",
  "categoryName": "Electronics",
  "createdAt": "2025-12-30T10:00:00Z",
  "updatedAt": "2025-12-30T10:30:00Z"
}
```

---

### PATCH /api/products/{id}/stock

Ajuste le stock d'un produit (increment ou decrement).

**Request** :
```http
PATCH /api/products/550e8400-e29b-41d4-a716-446655440000/stock HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "quantity": -2,
  "operation": "DECREMENT"
}
```

**Request Body** :
```json
{
  "quantity": "integer (required, > 0)",
  "operation": "string (required, enum: INCREMENT, DECREMENT)"
}
```

**Response 200 OK** :
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "MacBook Pro M3",
  "stock": 8,
  "updatedAt": "2025-12-30T10:35:00Z"
}
```

**Response 409 Conflict** :
```json
{
  "timestamp": "2025-12-30T10:35:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock. Available: 8, Requested: 10",
  "path": "/api/products/550e8400-e29b-41d4-a716-446655440000/stock"
}
```

**Curl Example** :
```bash
# Décrementer le stock de 2
curl -X PATCH http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000/stock \
  -H "Content-Type: application/json" \
  -d '{"quantity": 2, "operation": "DECREMENT"}' | jq '.'

# Incrémenter le stock de 5
curl -X PATCH http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000/stock \
  -H "Content-Type: application/json" \
  -d '{"quantity": 5, "operation": "INCREMENT"}' | jq '.'
```

---

### DELETE /api/products/{id}

Supprime un produit.

**Request** :
```http
DELETE /api/products/550e8400-e29b-41d4-a716-446655440000 HTTP/1.1
Host: localhost:8080
```

**Response 204 No Content** :
(Pas de corps de réponse)

**Response 404 Not Found** :
```json
{
  "timestamp": "2025-12-30T10:40:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found",
  "path": "/api/products/550e8400-e29b-41d4-a716-446655440000"
}
```

**Curl Example** :
```bash
curl -X DELETE http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000
```

---

### GET /api/categories

Récupère la liste de toutes les catégories.

**Request** :
```http
GET /api/categories HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response 200 OK** :
```json
[
  {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "name": "Electronics",
    "description": "Electronic devices and accessories",
    "createdAt": "2025-12-30T09:00:00Z",
    "updatedAt": "2025-12-30T09:00:00Z"
  }
]
```

**Curl Example** :
```bash
curl http://localhost:8080/api/categories | jq '.'
```

---

### POST /api/categories

Crée une nouvelle catégorie.

**Request** :
```http
POST /api/categories HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "Electronics",
  "description": "Electronic devices and accessories"
}
```

**Request Body** :
```json
{
  "name": "string (required, 1-100 chars, unique)",
  "description": "string (required, 1-500 chars)"
}
```

**Response 201 Created** :
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "name": "Electronics",
  "description": "Electronic devices and accessories",
  "createdAt": "2025-12-30T09:00:00Z",
  "updatedAt": "2025-12-30T09:00:00Z"
}
```

**Curl Example** :
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices and accessories"
  }' | jq '.'
```

---

## Order Service API

### Endpoints disponibles

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/orders` | GET | Liste toutes les commandes |
| `/api/orders` | POST | Créer une commande |
| `/api/orders/{id}` | GET | Détails d'une commande |
| `/api/orders/{id}/confirm` | PUT | Confirmer une commande |
| `/api/orders/{id}/ship` | PUT | Expédier une commande |
| `/api/orders/{id}/deliver` | PUT | Livrer une commande |
| `/api/orders/{id}/cancel` | PUT | Annuler une commande |

---

### GET /api/orders

Récupère la liste de toutes les commandes.

**Request** :
```http
GET /api/orders HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Query Parameters** :
- `customerId` (optional) : Filtrer par client
- `status` (optional) : Filtrer par status (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)

**Response 200 OK** :
```json
[
  {
    "id": "770e8400-e29b-41d4-a716-446655440002",
    "customerId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "DELIVERED",
    "totalAmount": 4999.98,
    "currency": "EUR",
    "items": [
      {
        "id": "990e8400-e29b-41d4-a716-446655440004",
        "productId": "550e8400-e29b-41d4-a716-446655440000",
        "productName": "MacBook Pro M3",
        "quantity": 2,
        "unitPrice": 2499.99,
        "subtotal": 4999.98
      }
    ],
    "createdAt": "2025-12-30T10:10:00Z",
    "updatedAt": "2025-12-30T15:00:00Z"
  }
]
```

**Curl Example** :
```bash
# Toutes les commandes
curl http://localhost:8080/api/orders | jq '.'

# Commandes d'un client
curl "http://localhost:8080/api/orders?customerId=880e8400-e29b-41d4-a716-446655440003" | jq '.'

# Commandes livrées
curl "http://localhost:8080/api/orders?status=DELIVERED" | jq '.'
```

---

### POST /api/orders

Crée une nouvelle commande.

**Request** :
```http
POST /api/orders HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "customerId": "880e8400-e29b-41d4-a716-446655440003",
  "items": [
    {
      "productId": "550e8400-e29b-41d4-a716-446655440000",
      "quantity": 2
    }
  ]
}
```

**Request Body** :
```json
{
  "customerId": "uuid (required)",
  "items": [
    {
      "productId": "uuid (required)",
      "quantity": "integer (required, > 0)"
    }
  ]
}
```

**Response 201 Created** :
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "customerId": "880e8400-e29b-41d4-a716-446655440003",
  "status": "PENDING",
  "totalAmount": 4999.98,
  "currency": "EUR",
  "items": [
    {
      "id": "990e8400-e29b-41d4-a716-446655440004",
      "productId": "550e8400-e29b-41d4-a716-446655440000",
      "productName": "MacBook Pro M3",
      "quantity": 2,
      "unitPrice": 2499.99,
      "subtotal": 4999.98
    }
  ],
  "createdAt": "2025-12-30T10:10:00Z",
  "updatedAt": "2025-12-30T10:10:00Z"
}
```

**Response 409 Conflict** :
```json
{
  "timestamp": "2025-12-30T10:10:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock for product: MacBook Pro M3. Available: 1, Requested: 2",
  "path": "/api/orders"
}
```

**Curl Example** :
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "880e8400-e29b-41d4-a716-446655440003",
    "items": [
      {
        "productId": "550e8400-e29b-41d4-a716-446655440000",
        "quantity": 2
      }
    ]
  }' | jq '.'
```

---

### GET /api/orders/{id}

Récupère les détails d'une commande.

**Request** :
```http
GET /api/orders/770e8400-e29b-41d4-a716-446655440002 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response 200 OK** :
(Même format que POST response)

**Curl Example** :
```bash
curl http://localhost:8080/api/orders/770e8400-e29b-41d4-a716-446655440002 | jq '.'
```

---

### PUT /api/orders/{id}/confirm

Confirme une commande (PENDING → CONFIRMED).

**Request** :
```http
PUT /api/orders/770e8400-e29b-41d4-a716-446655440002/confirm HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "status": "CONFIRMED",
  "updatedAt": "2025-12-30T10:20:00Z"
}
```

**Response 400 Bad Request** :
```json
{
  "timestamp": "2025-12-30T10:20:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Cannot confirm order in status: CANCELLED",
  "path": "/api/orders/770e8400-e29b-41d4-a716-446655440002/confirm"
}
```

**Curl Example** :
```bash
curl -X PUT http://localhost:8080/api/orders/770e8400-e29b-41d4-a716-446655440002/confirm | jq '.'
```

---

### PUT /api/orders/{id}/ship

Expédie une commande (CONFIRMED → SHIPPED).

**Request** :
```http
PUT /api/orders/770e8400-e29b-41d4-a716-446655440002/ship HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "status": "SHIPPED",
  "updatedAt": "2025-12-30T11:00:00Z"
}
```

**Curl Example** :
```bash
curl -X PUT http://localhost:8080/api/orders/770e8400-e29b-41d4-a716-446655440002/ship | jq '.'
```

---

### PUT /api/orders/{id}/deliver

Livre une commande (SHIPPED → DELIVERED).

**Request** :
```http
PUT /api/orders/770e8400-e29b-41d4-a716-446655440002/deliver HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "status": "DELIVERED",
  "updatedAt": "2025-12-30T15:00:00Z"
}
```

**Curl Example** :
```bash
curl -X PUT http://localhost:8080/api/orders/770e8400-e29b-41d4-a716-446655440002/deliver | jq '.'
```

---

### PUT /api/orders/{id}/cancel

Annule une commande et libère le stock.

**Request** :
```http
PUT /api/orders/770e8400-e29b-41d4-a716-446655440002/cancel HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "status": "CANCELLED",
  "updatedAt": "2025-12-30T10:25:00Z"
}
```

**Curl Example** :
```bash
curl -X PUT http://localhost:8080/api/orders/770e8400-e29b-41d4-a716-446655440002/cancel | jq '.'
```

---

## Billing Service API

### Endpoints disponibles

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/invoices` | GET | Liste toutes les factures |
| `/api/invoices/{id}` | GET | Détails d'une facture |
| `/api/batch/billing/run` | POST | Lancer le batch manuellement |
| `/api/invoices/{id}/pay` | PUT | Marquer une facture comme payée |
| `/api/invoices/statistics` | GET | Statistiques de facturation |

---

### GET /api/invoices

Récupère la liste de toutes les factures.

**Request** :
```http
GET /api/invoices HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Query Parameters** :
- `customerId` (optional) : Filtrer par client
- `status` (optional) : Filtrer par status (DRAFT, ISSUED, PAID, CANCELLED, OVERDUE)
- `startDate` (optional) : Date de début (format: yyyy-MM-dd)
- `endDate` (optional) : Date de fin (format: yyyy-MM-dd)

**Response 200 OK** :
```json
[
  {
    "id": "aa0e8400-e29b-41d4-a716-446655440005",
    "invoiceNumber": "INV-2025-00001",
    "orderId": "770e8400-e29b-41d4-a716-446655440002",
    "customerId": "880e8400-e29b-41d4-a716-446655440003",
    "invoiceDate": "2025-12-30",
    "dueDate": "2026-01-29",
    "status": "ISSUED",
    "totalAmount": 4999.98,
    "taxAmount": 999.99,
    "totalWithTax": 5999.97,
    "currency": "EUR",
    "items": [
      {
        "productId": "550e8400-e29b-41d4-a716-446655440000",
        "productName": "MacBook Pro M3",
        "quantity": 2,
        "unitPrice": 2499.99,
        "subtotal": 4999.98
      }
    ],
    "createdAt": "2025-12-30T16:00:00Z"
  }
]
```

**Curl Example** :
```bash
# Toutes les factures
curl http://localhost:8080/api/invoices | jq '.'

# Factures d'un client
curl "http://localhost:8080/api/invoices?customerId=880e8400-e29b-41d4-a716-446655440003" | jq '.'

# Factures payées
curl "http://localhost:8080/api/invoices?status=PAID" | jq '.'

# Factures d'une période
curl "http://localhost:8080/api/invoices?startDate=2025-12-01&endDate=2025-12-31" | jq '.'
```

---

### GET /api/invoices/{id}

Récupère les détails d'une facture.

**Request** :
```http
GET /api/invoices/aa0e8400-e29b-41d4-a716-446655440005 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response 200 OK** :
(Même format que GET /api/invoices)

**Curl Example** :
```bash
curl http://localhost:8080/api/invoices/aa0e8400-e29b-41d4-a716-446655440005 | jq '.'
```

---

### POST /api/batch/billing/run

Lance le batch de génération de factures manuellement.

**Request** :
```http
POST /api/batch/billing/run HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "status": "success",
  "message": "Billing batch job started successfully",
  "jobExecutionId": 1,
  "startedAt": "2025-12-30T16:00:00Z"
}
```

**Response 500 Internal Server Error** :
```json
{
  "timestamp": "2025-12-30T16:00:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Failed to start billing job: Job already running",
  "path": "/api/batch/billing/run"
}
```

**Curl Example** :
```bash
curl -X POST http://localhost:8080/api/batch/billing/run | jq '.'
```

---

### PUT /api/invoices/{id}/pay

Marque une facture comme payée.

**Request** :
```http
PUT /api/invoices/aa0e8400-e29b-41d4-a716-446655440005/pay HTTP/1.1
Host: localhost:8080
```

**Response 200 OK** :
```json
{
  "id": "aa0e8400-e29b-41d4-a716-446655440005",
  "invoiceNumber": "INV-2025-00001",
  "status": "PAID",
  "paidAt": "2025-12-30T17:00:00Z",
  "updatedAt": "2025-12-30T17:00:00Z"
}
```

**Curl Example** :
```bash
curl -X PUT http://localhost:8080/api/invoices/aa0e8400-e29b-41d4-a716-446655440005/pay | jq '.'
```

---

### GET /api/invoices/statistics

Récupère les statistiques de facturation.

**Request** :
```http
GET /api/invoices/statistics?startDate=2025-12-01&endDate=2025-12-31 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Query Parameters** :
- `startDate` (required) : Date de début (format: yyyy-MM-dd)
- `endDate` (required) : Date de fin (format: yyyy-MM-dd)

**Response 200 OK** :
```json
{
  "period": {
    "startDate": "2025-12-01",
    "endDate": "2025-12-31"
  },
  "totalInvoices": 150,
  "totalRevenue": 375000.00,
  "totalTaxes": 75000.00,
  "totalWithTaxes": 450000.00,
  "currency": "EUR",
  "byStatus": {
    "ISSUED": 50,
    "PAID": 90,
    "OVERDUE": 10
  },
  "averageInvoiceAmount": 2500.00
}
```

**Curl Example** :
```bash
curl "http://localhost:8080/api/invoices/statistics?startDate=2025-12-01&endDate=2025-12-31" | jq '.'
```

---

## Codes d'erreur

### Format standard

```json
{
  "timestamp": "2025-12-30T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "name",
      "message": "must not be blank"
    }
  ],
  "path": "/api/products"
}
```

### Codes courants

| Code | Error | Message type | Exemple |
|------|-------|--------------|---------|
| 400 | Bad Request | Validation | "name must not be blank" |
| 404 | Not Found | Resource | "Product not found" |
| 409 | Conflict | Business rule | "Insufficient stock" |
| 500 | Internal Server Error | Technical | "Database connection failed" |
| 503 | Service Unavailable | Infrastructure | "Service temporarily unavailable" |

---

## Exemples complets

### Workflow complet : Créer une commande et générer une facture

```bash
#!/bin/bash

# 1. Créer une catégorie
CATEGORY_ID=$(curl -s -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices"
  }' | jq -r '.id')

echo "Category created: $CATEGORY_ID"

# 2. Créer un produit
PRODUCT_ID=$(curl -s -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"MacBook Pro M3\",
    \"description\": \"Latest MacBook\",
    \"price\": 2499.99,
    \"stock\": 10,
    \"categoryId\": \"$CATEGORY_ID\"
  }" | jq -r '.id')

echo "Product created: $PRODUCT_ID"

# 3. Créer une commande
ORDER_ID=$(curl -s -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d "{
    \"customerId\": \"$(uuidgen)\",
    \"items\": [
      {
        \"productId\": \"$PRODUCT_ID\",
        \"quantity\": 2
      }
    ]
  }" | jq -r '.id')

echo "Order created: $ORDER_ID"

# 4. Confirmer la commande
curl -s -X PUT "http://localhost:8080/api/orders/$ORDER_ID/confirm" | jq '.'

# 5. Expédier la commande
curl -s -X PUT "http://localhost:8080/api/orders/$ORDER_ID/ship" | jq '.'

# 6. Livrer la commande
curl -s -X PUT "http://localhost:8080/api/orders/$ORDER_ID/deliver" | jq '.'

# 7. Générer la facture
curl -s -X POST http://localhost:8080/api/batch/billing/run | jq '.'

# 8. Attendre 5 secondes
sleep 5

# 9. Vérifier les factures
curl -s http://localhost:8080/api/invoices | jq '.'

echo "✅ Workflow completed!"
```

### Collection Postman

**Importer dans Postman** :

1. Télécharger : [TechStore.postman_collection.json](docs/TechStore.postman_collection.json)
2. Postman → Import → Select file
3. Environnement : `baseUrl = http://localhost:8080`

---

**[⬆ Retour en haut](#-techstore---documentation-api)**
