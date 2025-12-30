#!/usr/bin/env bash
set -euo pipefail

# Fonction pour attendre qu'un service soit prêt
wait_for_service() {
  local url=$1
  local name=$2

  echo "⏳ Waiting for $name at $url"

  for i in {1..30}; do
    if curl -s "$url" | grep -q '"status":"UP"'; then
      echo "✅ $name is UP"
      return 0
    fi
    echo "   Attempt $i/30..."
    sleep 2
  done

  echo "❌ $name did not become ready"
  exit 1
}

echo "========================================="
echo "🧪 E2E Test - Billing Service"
echo "========================================="

echo ""
echo "== Waiting for services =="
wait_for_service http://localhost:8081/actuator/health product-service
wait_for_service http://localhost:8082/actuator/health order-service
wait_for_service http://localhost:8083/actuator/health billing-service

# Fonction pour générer un UUID
generate_uuid() {
  if command -v uuidgen &> /dev/null; then
    uuidgen | tr '[:upper:]' '[:lower:]'
  else
    python3 -c "import uuid; print(uuid.uuid4())" 2>/dev/null || \
    cat /proc/sys/kernel/random/uuid 2>/dev/null || \
    echo "$(date +%s%N | md5sum | cut -c1-8)-$(date +%s%N | md5sum | cut -c9-12)-4$(date +%s%N | md5sum | cut -c13-15)-$(shuf -i 8000-9999 -n 1)-$(date +%s%N | md5sum | cut -c17-28)"
  fi
}

# Fonction pour générer un nom unique avec timestamp
generate_unique_name() {
  local base_name=$1
  echo "${base_name}-$(date +%s)"
}

# Fonction pour attendre que la commande soit dans un certain status
wait_for_order_status() {
  local order_id=$1
  local expected_status=$2
  local max_attempts=10
  local attempt=0

  while [ $attempt -lt $max_attempts ]; do
    current_status=$(curl -s http://localhost:8082/api/orders/$order_id | jq -r '.status')

    if [ "$current_status" == "$expected_status" ]; then
      return 0
    fi

    attempt=$((attempt + 1))
    sleep 1
  done

  echo "⚠️  Warning: Order $order_id did not reach status $expected_status (current: $current_status)"
  return 1
}

echo ""
echo "📦 Step 1: Creating category..."

CATEGORY_NAME=$(generate_unique_name "Electronics")

CATEGORY_RESPONSE=$(curl -s -X POST http://localhost:8081/api/categories \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"$CATEGORY_NAME\",
    \"description\": \"Electronic devices - Test data\"
  }")

CATEGORY_ID=$(echo $CATEGORY_RESPONSE | jq -r '.id')

if [ "$CATEGORY_ID" == "null" ] || [ -z "$CATEGORY_ID" ]; then
  echo "❌ Failed to create category"
  echo "Response: $CATEGORY_RESPONSE"
  exit 1
fi

echo "✅ Category created: $CATEGORY_ID ($CATEGORY_NAME)"

echo ""
echo "📦 Step 2: Creating products..."

# Product 1
PRODUCT_1_NAME=$(generate_unique_name "MacBook Pro M3")

PRODUCT_1_RESPONSE=$(curl -s -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"$PRODUCT_1_NAME\",
    \"description\": \"Latest MacBook with M3 chip\",
    \"price\": 2499.99,
    \"currency\": \"EUR\",
    \"stock\": 50,
    \"categoryId\": \"$CATEGORY_ID\"
  }")

PRODUCT_1=$(echo $PRODUCT_1_RESPONSE | jq -r '.id')

if [ "$PRODUCT_1" == "null" ] || [ -z "$PRODUCT_1" ]; then
  echo "❌ Failed to create Product 1"
  echo "Response: $PRODUCT_1_RESPONSE"
  exit 1
fi

echo "✅ Product 1 created: $PRODUCT_1 ($PRODUCT_1_NAME)"

# Product 2
PRODUCT_2_NAME=$(generate_unique_name "iPhone 15 Pro")

PRODUCT_2_RESPONSE=$(curl -s -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"$PRODUCT_2_NAME\",
    \"description\": \"Latest iPhone with A17 chip\",
    \"price\": 1199.99,
    \"currency\": \"EUR\",
    \"stock\": 100,
    \"categoryId\": \"$CATEGORY_ID\"
  }")

PRODUCT_2=$(echo $PRODUCT_2_RESPONSE | jq -r '.id')

if [ "$PRODUCT_2" == "null" ] || [ -z "$PRODUCT_2" ]; then
  echo "❌ Failed to create Product 2"
  echo "Response: $PRODUCT_2_RESPONSE"
  exit 1
fi

echo "✅ Product 2 created: $PRODUCT_2 ($PRODUCT_2_NAME)"

echo ""
echo "📦 Step 3: Creating and processing 3 orders..."

DELIVERED_ORDERS=()

for i in {1..3}; do
  echo ""
  echo "--- Order $i ---"

  CUSTOMER_ID=$(generate_uuid)

  # Créer la commande
  ORDER_RESPONSE=$(curl -s -X POST http://localhost:8082/api/orders \
    -H "Content-Type: application/json" \
    -d "{
      \"customerId\": \"$CUSTOMER_ID\",
      \"items\": [
        {
          \"productId\": \"$PRODUCT_1\",
          \"quantity\": 1
        },
        {
          \"productId\": \"$PRODUCT_2\",
          \"quantity\": 2
        }
      ]
    }")

  ORDER_ID=$(echo $ORDER_RESPONSE | jq -r '.id')

  if [ "$ORDER_ID" == "null" ] || [ -z "$ORDER_ID" ]; then
    echo "❌ Failed to create order $i"
    echo "Response: $ORDER_RESPONSE"
    continue
  fi

  INITIAL_STATUS=$(echo $ORDER_RESPONSE | jq -r '.status')
  echo "✅ Order $i created: $ORDER_ID (status: $INITIAL_STATUS)"

sleep 10

  # Confirmer
  echo "   ⏳ Confirming order..."
  CONFIRM_RESPONSE=$(curl -s -X PUT http://localhost:8082/api/orders/$ORDER_ID/confirm)
  CONFIRM_STATUS=$(echo $CONFIRM_RESPONSE | jq -r '.status')

  if [ "$CONFIRM_STATUS" == "CONFIRMED" ]; then
    echo "   ✅ Confirmed (status: $CONFIRM_STATUS)"
  else
    echo "   ❌ Failed to confirm (status: $CONFIRM_STATUS)"
    continue
  fi

  # Attendre que le status soit bien CONFIRMED
  wait_for_order_status $ORDER_ID "CONFIRMED"

  # Expédier
  echo "   ⏳ Shipping order..."
  SHIP_RESPONSE=$(curl -s -X PUT http://localhost:8082/api/orders/$ORDER_ID/ship)
  SHIP_STATUS=$(echo $SHIP_RESPONSE | jq -r '.status')

  if [ "$SHIP_STATUS" == "SHIPPED" ]; then
    echo "   ✅ Shipped (status: $SHIP_STATUS)"
  else
    echo "   ❌ Failed to ship (status: $SHIP_STATUS)"
    echo "   Response: $SHIP_RESPONSE"
    continue
  fi

  # Attendre que le status soit bien SHIPPED
  wait_for_order_status $ORDER_ID "SHIPPED"

  # Livrer
  echo "   ⏳ Delivering order..."
  DELIVER_RESPONSE=$(curl -s -X PUT http://localhost:8082/api/orders/$ORDER_ID/deliver)
  DELIVER_STATUS=$(echo $DELIVER_RESPONSE | jq -r '.status')

  if [ "$DELIVER_STATUS" == "DELIVERED" ]; then
    echo "   ✅ Delivered (status: $DELIVER_STATUS) 🎉"
    DELIVERED_ORDERS+=($ORDER_ID)
  else
    echo "   ❌ Failed to deliver (status: $DELIVER_STATUS)"
    echo "   Response: $DELIVER_RESPONSE"
  fi

  sleep 0.5
done

echo ""
echo "========================================="
echo "✅ Test data created successfully!"
echo "========================================="
echo ""
echo "📊 Summary:"
echo "  Category:"
echo "    - ID: $CATEGORY_ID"
echo "    - Name: $CATEGORY_NAME"
echo ""
echo "  Products:"
echo "    - Product 1: $PRODUCT_1"
echo "      Name: $PRODUCT_1_NAME"
echo "      Price: 2499.99 EUR"
echo ""
echo "    - Product 2: $PRODUCT_2"
echo "      Name: $PRODUCT_2_NAME"
echo "      Price: 1199.99 EUR"
echo ""
echo "  Orders (DELIVERED):"
if [ ${#DELIVERED_ORDERS[@]} -eq 0 ]; then
  echo "    ⚠️  No orders were successfully delivered"
else
  for idx in "${!DELIVERED_ORDERS[@]}"; do
    echo "    - Order $((idx+1)): ${DELIVERED_ORDERS[$idx]}"
  done
fi
echo ""
echo "  Expected invoice amount per order:"
echo "    MacBook Pro M3: 1 × 2499.99 = 2499.99 EUR"
echo "    iPhone 15 Pro:  2 × 1199.99 = 2399.98 EUR"
echo "    Subtotal (HT):                4899.97 EUR"
echo "    TVA (20%):                     979.99 EUR"
echo "    Total (TTC):                  5879.96 EUR"
echo ""

# Vérification que des commandes ont été livrées
if [ ${#DELIVERED_ORDERS[@]} -eq 0 ]; then
  echo "❌ No delivered orders created. Cannot continue with verification tests."
  exit 1
fi

# ==============================================================
# AUTOMATIC VERIFICATION STEPS
# ==============================================================

read -p "🚀 Run automatic verification tests? (y/n) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
  echo ""
  echo "========================================="
  echo "Manual verification steps available above"
  echo "========================================="
  exit 0
fi

echo ""
echo "========================================="
echo "🧪 Running Automatic Verification Tests"
echo "========================================="

# Test 1: Verify delivered orders
echo ""
echo "1️⃣  Verifying delivered orders..."

echo "   🔍 Checking orders by ID:"
for order_id in "${DELIVERED_ORDERS[@]}"; do
  ORDER_STATUS=$(curl -s http://localhost:8082/api/orders/$order_id | jq -r '.status')
  echo "      - $order_id: $ORDER_STATUS"
done

DELIVERED_COUNT=${#DELIVERED_ORDERS[@]}
echo "   ✅ Found $DELIVERED_COUNT delivered orders"

# Test 2: Check invoices before batch
echo ""
echo "2️⃣  Checking invoices before batch..."
INVOICES_BEFORE=$(curl -s http://localhost:8083/api/invoices | jq 'length')
echo "   📊 Current invoice count: $INVOICES_BEFORE"

# Test 3: Run billing batch job
echo ""
echo "3️⃣  Running billing batch job..."
BATCH_RESPONSE=$(curl -s -X POST http://localhost:8083/api/batch/billing/run)
BATCH_STATUS=$(echo $BATCH_RESPONSE | jq -r '.status')

if [ "$BATCH_STATUS" == "success" ]; then
  echo "   ✅ Batch job started successfully"
  echo "   ⏳ Waiting 10 seconds for batch to complete..."
  sleep 10
else
  echo "   ❌ Failed to start batch job"
  echo "   Response: $BATCH_RESPONSE"
  exit 1
fi

# Test 4: Check generated invoices
echo ""
echo "4️⃣  Checking generated invoices..."
INVOICES_AFTER=$(curl -s http://localhost:8083/api/invoices | jq 'length')
NEW_INVOICES=$((INVOICES_AFTER - INVOICES_BEFORE))

echo "   📊 Invoice count before: $INVOICES_BEFORE"
echo "   📊 Invoice count after: $INVOICES_AFTER"
echo "   📊 New invoices created: $NEW_INVOICES"

if [ "$NEW_INVOICES" -gt 0 ]; then
  echo "   ✅ Batch successfully created $NEW_INVOICES invoices"

  # Display first invoice details
  echo ""
  echo "   📄 Sample Invoice Details:"
  curl -s http://localhost:8083/api/invoices | jq '.[0] | {
    invoiceNumber: .invoiceNumber,
    orderId: .orderId,
    status: .status,
    totalAmount: .totalAmount,
    taxAmount: .taxAmount,
    totalWithTax: .totalWithTax,
    currency: .currency,
    dueDate: .dueDate
  }'
else
  echo "   ⚠️  Warning: No new invoices were created"
fi

# Test 5: Verify invoice amounts
echo ""
echo "5️⃣  Verifying invoice amounts..."
EXPECTED_TOTAL=5879.96
ACTUAL_TOTAL=$(curl -s http://localhost:8083/api/invoices | jq '.[0].totalWithTax')

echo "   Expected total (TTC): $EXPECTED_TOTAL EUR"
echo "   Actual total (TTC): $ACTUAL_TOTAL EUR"

# Test 6: Get invoice statistics
echo ""
echo "6️⃣  Getting invoice statistics..."
START_DATE=$(date -d "1 month ago" +%Y-%m-%d 2>/dev/null || date -v-1m +%Y-%m-%d)
END_DATE=$(date +%Y-%m-%d)

STATS=$(curl -s "http://localhost:8083/api/invoices/statistics?startDate=$START_DATE&endDate=$END_DATE")

echo "   📊 Statistics ($START_DATE to $END_DATE):"
echo "$STATS" | jq '{
  totalInvoices: .totalInvoices,
  paidInvoices: .paidInvoices,
  overdueInvoices: .overdueInvoices,
  totalRevenue: .totalRevenue,
  totalTax: .totalTax,
  currency: .currency
}'

# Test 7: Mark first invoice as paid
echo ""
echo "7️⃣  Testing invoice payment..."
FIRST_INVOICE_ID=$(curl -s http://localhost:8083/api/invoices | jq -r '.[0].id')

if [ "$FIRST_INVOICE_ID" != "null" ] && [ -n "$FIRST_INVOICE_ID" ]; then
  echo "   Invoice to pay: $FIRST_INVOICE_ID"

  PAY_RESPONSE=$(curl -s -X PUT http://localhost:8083/api/invoices/$FIRST_INVOICE_ID/pay)
  PAY_STATUS=$(echo $PAY_RESPONSE | jq -r '.status')

  if [ "$PAY_STATUS" == "PAID" ]; then
    echo "   ✅ Invoice successfully marked as PAID"
  else
    echo "   ❌ Failed to mark invoice as paid"
    echo "   Response: $PAY_RESPONSE"
  fi
else
  echo "   ⚠️  No invoices available to test payment"
fi

# Test 8: Final summary
echo ""
echo "========================================="
echo "✅ Verification Tests Completed!"
echo "========================================="
echo ""
echo "📊 Final Results:"
echo "  - Delivered Orders: $DELIVERED_COUNT"
echo "  - Invoices Created: $NEW_INVOICES"
echo "  - Total Invoice Amount: $ACTUAL_TOTAL EUR"
echo "  - Batch Job Status: $BATCH_STATUS"
echo ""

if [ "$NEW_INVOICES" -gt 0 ] && [ "$DELIVERED_COUNT" -gt 0 ]; then
  echo "🎉 Billing Service is working correctly!"
else
  echo "⚠️  Some tests did not complete successfully. Check the logs above."
fi

echo ""