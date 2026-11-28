@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "MAVEN_HOME=C:\Users\DELL\Downloads\apache-maven-3.9.16-bin (1)\apache-maven-3.9.16"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"

set "ROOT=C:\Users\DELL\OneDrive\Desktop\Nexus-Project"

echo Starting Eureka Server...
start "Eureka Server" cmd /k "cd /d ""%ROOT%\eureka-server"" && mvn spring-boot:run"

echo Waiting 25 seconds for Eureka to start...
timeout /t 25 /nobreak

echo Starting Auth Service...
start "Auth Service" cmd /k "cd /d ""%ROOT%\auth-service"" && mvn spring-boot:run"

echo Starting Patient Service...
start "Patient Service" cmd /k "cd /d ""%ROOT%\patient-service"" && mvn spring-boot:run"

echo Starting Billing Service...
start "Billing Service" cmd /k "cd /d ""%ROOT%\billing-service"" && mvn spring-boot:run"

echo Starting Appointment Service...
start "Appointment Service" cmd /k "cd /d ""%ROOT%\appointment-service"" && mvn spring-boot:run"

echo Waiting 30 seconds for services to start...
timeout /t 30 /nobreak

echo Starting API Gateway...
start "API Gateway" cmd /k "cd /d ""%ROOT%\api-gateway"" && mvn spring-boot:run"

echo All services launched! Wait 60 seconds, then check http://localhost:8761
pause