# Nexus-Project — Enterprise Healthcare Operations & Patient Consultation Platform (PS026)

A Spring Boot and Spring Cloud microservices platform featuring centralized service discovery, API Gateway routing, stateless JWT authentication, Round-Robin load-balanced CRUD operations, and automated inter-service OpenFeign billing.

## Architecture & Service Ports

| Service | Module | Port | Role |
| :--- | :--- | :--- | :--- |
| **Eureka Server** | eureka-server | 8761 | Service registry and discovery |
| **API Gateway** | pi-gateway | 8080 | Central gateway routing (lb://) |
| **Auth Service** | uth-service | 8081 | User/Admin registration, login, and JWT generation |
| **Patient Service** | patient-service | 8082, 8092 | Load-balanced Patient CRUD operations |
| **Appointment Service** | ppointment-service | 8083 | Appointment scheduling and completion lifecycle |
| **Billing Service** | illing-service | 8084 | Automated invoice generation via OpenFeign |

## Key Features

- **JWT Authentication:** Stateless security enforced via SecurityConfig and JwtAuthFilter across downstream microservices, with token forwarding via FeignAuthInterceptor.
- **Load-Balanced CRUD:** Multi-instance patient-service replicas (8082 and 8092) registered in Eureka and balanced in Round Robin through Spring Cloud LoadBalancer.
- **Automated Billing Workflow:** Completing an appointment (PUT /api/appointments/{id}/complete) triggers an OpenFeign call to illing-service to generate a patient invoice.
