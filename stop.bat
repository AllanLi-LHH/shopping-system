@echo off
echo.
echo Stopping E-Commerce Microservices Platform...
echo.

docker-compose down

echo.
echo All services stopped
echo.
echo To remove all data volumes, run: docker-compose down -v
echo.
pause
