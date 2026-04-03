#!/bin/bash

API_URL="http://localhost:8080"

echo "🧪 Testing E-Commerce API..."
echo ""

# 1. Register Account
echo "1️⃣ Registering new account..."
REGISTER_RESPONSE=$(curl -s -X POST "$API_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "username": "testuser",
    "password": "password123",
    "shippingAddress": "123 Main St, City, State 12345",
    "billingAddress": "123 Main St, City, State 12345"
  }')

echo "Response: $REGISTER_RESPONSE"
echo ""

# 2. Login
echo "2️⃣ Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST "$API_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }')

echo "Response: $LOGIN_RESPONSE"
echo ""

# Extract token
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
USER_ID=$(echo $LOGIN_RESPONSE | grep -o '"userId":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo "❌ Failed to get authentication token"
    exit 1
fi

echo "✓ Token obtained"
echo ""

# 3. Create Item
echo "3️⃣ Creating item..."
ITEM_RESPONSE=$(curl -s -X POST "$API_URL/api/items" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "unitPrice": 1299.99,
    "upc": "123456789012",
    "category": "Electronics",
    "availableQuantity": 50,
    "imageUrls": ["http://example.com/laptop.jpg"]
  }')

echo "Response: $ITEM_RESPONSE"
echo ""

# Extract item ID
ITEM_ID=$(echo $ITEM_RESPONSE | grep -o '"id":"[^"]*' | head -1 | cut -d'"' -f4)

if [ -z "$ITEM_ID" ]; then
    echo "❌ Failed to create item"
    exit 1
fi

echo "✓ Item created with ID: $ITEM_ID"
echo ""

# 4. Get All Items
echo "4️⃣ Getting all items..."
curl -s -X GET "$API_URL/api/items" \
  -H "Authorization: Bearer $TOKEN" | jq '.'
echo ""

# 5. Create Order
echo "5️⃣ Creating order..."
ORDER_RESPONSE=$(curl -s -X POST "$API_URL/api/orders" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"items\": [
      {
        \"itemId\": \"$ITEM_ID\",
        \"quantity\": 2
      }
    ],
    \"shippingAddress\": \"123 Main St\",
    \"billingAddress\": \"123 Main St\"
  }")

echo "Response: $ORDER_RESPONSE"
echo ""

# Extract order ID
ORDER_ID=$(echo $ORDER_RESPONSE | grep -o '"id":"[^"]*' | head -1 | cut -d'"' -f4)

if [ -z "$ORDER_ID" ]; then
    echo "❌ Failed to create order"
    exit 1
fi

echo "✓ Order created with ID: $ORDER_ID"
echo ""

# 6. Submit Payment
echo "6️⃣ Submitting payment..."
PAYMENT_RESPONSE=$(curl -s -X POST "$API_URL/api/payments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"orderId\": \"$ORDER_ID\",
    \"amount\": 2599.98,
    \"paymentMethod\": \"CREDIT_CARD\",
    \"idempotencyKey\": \"test-$(date +%s)\"
  }")

echo "Response: $PAYMENT_RESPONSE"
echo ""

echo "✅ API Test Complete!"
echo ""
echo "Summary:"
echo "  - User ID: $USER_ID"
echo "  - Item ID: $ITEM_ID"
echo "  - Order ID: $ORDER_ID"
echo ""
