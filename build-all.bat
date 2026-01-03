@echo off
echo ==========================================
echo BUILDING ALL MICROSERVICES FOR SWARM MODE
echo ==========================================
echo.

REM ---- User Management Service ----
echo Building userinfo-management-microservice...
docker build -t userinfo-management-microservice ./user-microservice
echo.

REM ---- Authorization Service ----
echo Building authorization-service...
docker build -t authorization-service ./auth-microservice
echo.

REM ---- Device Management Service ----
echo Building device-management-microservice...
docker build -t device-management-microservice ./device-microservice
echo.

REM ---- Monitoring Service ----
echo Building monitoring-microservice...
docker build -t monitoring-microservice ./monitoring-microservice
echo.

REM ---- WebSocket Microservice ----
echo Building websocket-microservice...
docker build -t websocket-microservice ./websocket-microservice
echo.

REM ---- Customer Support Microservice ----
echo Building customersupport-microservice...
docker build -t customersupport-microservice ./customersupport-microservice
echo.

REM ---- Load Balancer Service ----
echo Building loadbalancer-service...
docker build -t loadbalancer-service ./loadbalancing-service
echo.

REM ---- FRONTEND (Next.js) ----
echo Building next-frontend...
docker build -t next-frontend ./frontend
echo.

echo ==========================================
echo ALL DOCKER IMAGES BUILT SUCCESSFULLY!
echo ==========================================
pause
