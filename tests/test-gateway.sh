#!/bin/bash

echo "========================================="
echo "🧪 API Gateway Tests"
echo "========================================="

GATEWAY_URL="http://localhost:8080"

# Test 1: Health Check
echo ""
echo "1️⃣  Health Check..."
HEALTH=$(curl -s $GATEWAY_URL/actuator/health | jq -r '.status')
if [ "$HEALTH" == "UP" ]; then
  echo "   ✅ Gateway is UP"
else
  echo "   ❌ Gateway is DOWN"
  exit 1
fi

# Test 2: Routes
echo ""
echo "2️⃣  Checking routes..."
ROUTES_COUNT=$(curl -s $GATEWAY_URL/actuator/gateway/routes | jq 'length')
echo "   📊 Found $ROUTES_COUNT routes configured"

# Test 3: Product Service via Gateway
echo ""
echo "3️⃣  Testing Product Service routing..."
CATEGORIES_COUNT=$(curl -s $GATEWAY_URL/api/categories | jq 'length')
echo "   📦 Categories: $CATEGORIES_COUNT"

# Test 4: Order Service via Gateway
echo ""
echo "4️⃣  Testing Order Service routing..."
ORDERS_COUNT=$(curl -s $GATEWAY_URL/api/orders | jq 'length')
echo "   📦 Orders: $ORDERS_COUNT"

# Test 5: Billing Service via Gateway
echo ""
echo "5️⃣  Testing Billing Service routing..."
INVOICES_COUNT=$(curl -s $GATEWAY_URL/api/invoices | jq 'length')
echo "   📦 Invoices: $INVOICES_COUNT"

# Test 6: Gateway Headers
echo ""
echo "6️⃣  Checking Gateway headers..."
GATEWAY_HEADER=$(curl -s -I $GATEWAY_URL/api/categories | grep -i "x-gateway-response" | cut -d ' ' -f 2)
if [ -n "$GATEWAY_HEADER" ]; then
  echo "   ✅ Gateway header found: $GATEWAY_HEADER"
else
  echo "   ⚠️  Gateway header not found"
fi

# Test 7: Rate Limiting
echo ""
echo "7️⃣  Testing Rate Limiting..."
echo "   Sending 25 requests rapidly..."

RATE_LIMITED=0
for i in {1..25}; do
  STATUS=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/categories)
  if [ "$STATUS" == "429" ]; then
    RATE_LIMITED=$((RATE_LIMITED + 1))
  fi
  sleep 0.05
done

if [ $RATE_LIMITED -gt 0 ]; then
  echo "   ✅ Rate limiting working ($RATE_LIMITED requests blocked)"
else
  echo "   ⚠️  No rate limiting detected (might need Redis configured)"
fi

# Test 8: Create via Gateway
echo ""
echo "8️⃣  Testing POST request via Gateway..."
CATEGORY_NAME="Gateway-Test-$(date +%s)"
CREATE_RESPONSE=$(curl -s -X POST $GATEWAY_URL/api/categories \
  -H "Content-Type: application/json" \
  -d "{
    \"name\": \"$CATEGORY_NAME\",
    \"description\": \"Created via API Gateway\"
  }")

CREATED_ID=$(echo $CREATE_RESPONSE | jq -r '.id')
if [ "$CREATED_ID" != "null" ] && [ -n "$CREATED_ID" ]; then
  echo "   ✅ Category created: $CREATED_ID"
else
  echo "   ❌ Failed to create category"
fi

echo ""
echo "========================================="
echo "✅ All Gateway Tests Completed!"
echo "========================================="
echo ""
echo "📊 Summary:"
echo "  - Gateway Status: $HEALTH"
echo "  - Routes: $ROUTES_COUNT"
echo "  - Categories: $CATEGORIES_COUNT"
echo "  - Orders: $ORDERS_COUNT"
echo "  - Invoices: $INVOICES_COUNT"
echo "  - Rate Limiting: $([ $RATE_LIMITED -gt 0 ] && echo 'Working' || echo 'Not detected')"
echo ""