@echo off
echo.
echo Starting E-Commerce Microservices Platform...
echo.

docker info >nul 2>&1
if errorlevel 1 (
    echo Docker is not running. Please start Docker Desktop first.
    pause
    exit /b 1
)

echo Docker is running
echo.

echo Building and starting all services...
docker-compose up -d --build

echo.
echo Waiting for services to be healthy...
echo This may take 2-3 minutes...
echo.

timeout /t 30 /nobreak >nul

echo.
echo Platform is starting up!
echo.
echo Access Points:
echo   - API Gateway:        http://localhost:8080
echo   - Eureka Dashboard:   http://localhost:8761
echo   - Account Service:    http://localhost:8081/swagger-ui.html
echo   - Item Service:       http://localhost:8082/swagger-ui.html
echo   - Order Service:      http://localhost:8083/swagger-ui.html
echo   - Payment Service:    http://localhost:8084/swagger-ui.html
echo.
echo View logs: docker-compose logs -f [service-name]
echo Stop services: docker-compose down
echo.
pause
