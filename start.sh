#!/bin/bash

echo "🚀 Starting E-Commerce Microservices Platform..."
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker Desktop first."
    exit 1
fi

echo "✓ Docker is running"
echo ""

# Build and start all services
echo "📦 Building and starting all services..."
docker-compose up -d --build

echo ""
echo "⏳ Waiting for services to be healthy..."
echo "   This may take 2-3 minutes..."
echo ""

# Wait for services
sleep 30

# Check service health
echo "🔍 Checking service health..."
echo ""

services=("mysql" "postgres" "mongodb" "cassandra" "kafka" "service-registry")
for service in "${services[@]}"; do
    status=$(docker-compose ps $service | grep "Up" | wc -l)
    if [ $status -eq 1 ]; then
        echo "  ✓ $service is running"
    else
        echo "  ⚠ $service may not be ready yet"
    fi
done

echo ""
echo "🎉 Platform is starting up!"
echo ""
echo "📍 Access Points:"
echo "   - API Gateway:        http://localhost:8080"
echo "   - Eureka Dashboard:   http://localhost:8761"
echo "   - Account Service:    http://localhost:8081/swagger-ui.html"
echo "   - Item Service:       http://localhost:8082/swagger-ui.html"
echo "   - Order Service:      http://localhost:8083/swagger-ui.html"
echo "   - Payment Service:    http://localhost:8084/swagger-ui.html"
echo ""
echo "📝 View logs:"
echo "   docker-compose logs -f [service-name]"
echo ""
echo "🛑 Stop all services:"
echo "   docker-compose down"
echo ""
