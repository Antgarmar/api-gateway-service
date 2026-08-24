# API Gateway Service / Servicio API Gateway

Spring Cloud Gateway para **Tu Somelier**, construido con **Spring Boot 3.3.x**, **Java 21**, **Maven**, **Docker** y **Eureka Client**. Implementa una arquitectura hexagonal para separar dominio, casos de uso y adaptadores de infraestructura.

Spring Cloud Gateway for **Tu Somelier**, built with **Spring Boot 3.3.x**, **Java 21**, **Maven**, **Docker**, and **Eureka Client**. It follows a hexagonal architecture to separate domain, use cases, and infrastructure adapters.

## Arquitectura / Architecture

```text
                 +-----------------------------------+
                 |        External Clients           |
                 |      mobile app / web / APIs      |
                 +-----------------+-----------------+
                                   |
                                   v
+-------------------------------------------------------------------+
|                         API Gateway Service                        |
|                                                                   |
|  +-------------------+      +-------------------------------+      |
|  | Driving adapters  | ---> |       Application layer       |      |
|  | - JWT filter      |      | - ValidateTokenService        |      |
|  | - Logging filter  |      +---------------+---------------+      |
|  | - Rate limiting   |                      |                      |
|  +-------------------+                      v                      |
|                                   +-----------------------+       |
|                                   |      Domain layer     |       |
|                                   | - JwtClaims           |       |
|                                   | - ValidateToken port  |       |
|                                   | - TokenValidator port |       |
|                                   +-----------+-----------+       |
|                                               |                   |
|                                               v                   |
|                                   +-----------------------+       |
|                                   | Driven adapters       |       |
|                                   | - JJWT validator      |       |
|                                   | - Gateway routes      |       |
|                                   | - Security / CORS     |       |
|                                   +-----------------------+       |
+-------------------------------------------------------------------+
                                   |
                                   v
                        Eureka + downstream services
```

## Descripción / Description

- Enruta tráfico hacia auth-service, user-service, wine-service, cellar-service y review-service.
- Valida JWT en cada request, excepto los endpoints públicos de autenticación.
- Extrae `user_id` del token y lo propaga como `X-User-Id`.
- Aplica rate limiting en memoria por IP: **100 req/min**.
- Centraliza CORS y logging de requests/responses.
- Uses Eureka discovery with `lb://service-id` routes for downstream resolution.

## Stack tecnológico / Tech stack

- Java 21
- Spring Boot 3.3.2
- Spring Cloud Gateway 2023.0.3
- Spring Security (WebFlux)
- Netflix Eureka Client
- JJWT 0.12.6
- Maven
- Docker

## Rutas / Routes

| Inbound route | Target service |
|---|---|
| `/api/auth/**` | `auth-service:8081` |
| `/api/users/**` | `user-service:8082` |
| `/api/wines/**` | `wine-service:8083` |
| `/api/cellar/**` | `cellar-service:8084` |
| `/api/reviews/**` | `review-service:8085` |

> En runtime las rutas usan `lb://<service-id>` para delegar la resolución a Eureka.
>
> At runtime, routes use `lb://<service-id>` so Eureka resolves the target instances.

## Endpoints públicos / Public endpoints

JWT **no** se valida para:
JWT validation is **skipped** for:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/forgot-password`

## Variables de entorno / Environment variables

| Variable | Default | Description |
|---|---|---|
| `PORT` | `8080` | Puerto/port del gateway |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | URL del servidor Eureka |
| `JWT_SECRET` | `mysecretkeyformyapplicationthatisatleast32chars` | Clave HMAC usada para validar JWT |

## Ejecución local / Running locally

### Requisitos / Prerequisites

- Java 21
- Maven 3.9+
- Eureka Server disponible / available

### Comandos / Commands

```bash
mvn clean package
mvn spring-boot:run
```

El gateway quedará disponible en `http://localhost:8080`.
The gateway will be available at `http://localhost:8080`.

## Docker

### Build image

```bash
mvn clean package
docker build -t api-gateway-service .
```

### Run container

```bash
docker run --rm -p 8080:8080   -e EUREKA_URL=http://host.docker.internal:8761/eureka/   -e JWT_SECRET=mysecretkeyformyapplicationthatisatleast32chars   api-gateway-service
```

## Estructura del proyecto / Project structure

```text
src/
├── main/
│   ├── java/tu/somelier/gateway/
│   │   ├── ApiGatewayApplication.java
│   │   ├── application/service/ValidateTokenService.java
│   │   ├── domain/model/JwtClaims.java
│   │   ├── domain/port/in/ValidateTokenUseCase.java
│   │   ├── domain/port/out/TokenValidatorPort.java
│   │   └── infrastructure/
│   │       ├── adapter/in/web/filter/
│   │       │   ├── JwtAuthenticationFilter.java
│   │       │   └── RequestLoggingFilter.java
│   │       ├── adapter/out/jwt/JwtTokenValidatorAdapter.java
│   │       └── config/
│   │           ├── GatewayRoutesConfig.java
│   │           ├── RateLimitingConfig.java
│   │           └── SecurityConfig.java
│   └── resources/application.yml
└── test/java/tu/somelier/gateway/ApiGatewayApplicationTests.java
```

## Notas operativas / Operational notes

- `RequestLoggingFilter` registra request y response con duración.
- `JwtAuthenticationFilter` devuelve `401 Unauthorized` cuando falta o falla el JWT.
- `RateLimitingConfig` devuelve `429 Too Many Requests` al exceder el límite por IP.
- `SecurityConfig` desactiva CSRF, habilita CORS y deja pasar solo los endpoints públicos definidos.
