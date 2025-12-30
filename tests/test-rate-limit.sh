#!/bin/bash

echo "========================================="
echo "🧪 Rate Limiting Test"
echo "========================================="

SUCCESS=0
RATE_LIMITED=0

echo "Sending 30 requests to test rate limit (burst=20)..."
echo ""

for i in {1..30}; do
  STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/categories)

  if [ "$STATUS" == "200" ]; then
    SUCCESS=$((SUCCESS + 1))
    echo "Request $i: ✅ 200 OK"
  elif [ "$STATUS" == "429" ]; then
    RATE_LIMITED=$((RATE_LIMITED + 1))
    echo "Request $i: 🚫 429 TOO MANY REQUESTS"
  else
    echo "Request $i: ⚠️  $STATUS"
  fi

  sleep 0.05
done

echo ""
echo "========================================="
echo "📊 Results:"
echo "  - Successful: $SUCCESS"
echo "  - Rate Limited: $RATE_LIMITED"
echo "========================================="

if [ $RATE_LIMITED -gt 0 ]; then
  echo "✅ Rate limiting is working!"
else
  echo "❌ Rate limiting not detected"
fi