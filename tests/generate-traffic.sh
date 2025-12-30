#!/bin/bash

echo "🚀 Generating traffic for monitoring..."

# Boucle infinie pour générer du trafic
while true; do
  # Products
  curl -s http://localhost:8080/api/products > /dev/null

  # Categories
  curl -s http://localhost:8080/api/categories > /dev/null

  # Orders
  curl -s http://localhost:8080/api/orders > /dev/null

  # Invoices
  curl -s http://localhost:8080/api/invoices > /dev/null

  # Créer une catégorie (génère des erreurs si nom existe)
  curl -s -X POST http://localhost:8080/api/categories \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"Test-$(date +%s)\",\"description\":\"Test\"}" > /dev/null

  echo "Batch sent at $(date +%H:%M:%S)"

  sleep 2
done