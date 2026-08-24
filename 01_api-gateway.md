# API Gateway - Tech Plan

## Responsabilidad
Punto de entrada único a todos los microservicios. Enrutamiento, autenticación centralizada, rate limiting y load balancing.

## Stack Tecnológico
- **Framework**: Spring Cloud Gateway (Spring Boot 3.x)
- **Lenguaje**: Java 21
- **Seguridad**: Validación de JWT en cada request entrante
- **Build**: Maven
- **Contenedor**: Docker

## Dependencias principales
```xml
spring-cloud-starter-gateway
spring-boot-starter-security
spring-boot-starter-actuator
jjwt (JWT parsing)
spring-cloud-starter-netflix-eureka-client
```

## Rutas configuradas
| Ruta entrante            | Servicio destino     |
|--------------------------|----------------------|
| /api/auth/**             | auth-service:8081    |
| /api/users/**            | user-service:8082    |
| /api/wines/**            | wine-service:8083    |
| /api/cellar/**           | cellar-service:8084  |
| /api/reviews/**          | review-service:8085  |

## Responsabilidades
- Validar JWT en cada request (excepto /auth/login y /auth/register)
- Extraer el `user_id` del token y propagarlo como header `X-User-Id`
- Rate limiting: máx 100 req/min por IP
- CORS centralizado para la app móvil
- Logging de todas las requests entrantes

## Endpoints públicos (sin JWT)
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/forgot-password`

## Configuración de seguridad
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 3600000 # 1 hora

rate-limit:
  requests-per-minute: 100

cors:
  allowed-origins: "*"
  allowed-methods: GET, POST, PUT, DELETE
```

## Variables de entorno
| Variable       | Descripción               |
|----------------|---------------------------|
| JWT_SECRET     | Clave secreta para JWT    |
| EUREKA_URL     | URL del discovery service |
| PORT           | Puerto (default: 8080)    |

## Puerto
`8080`

## Docker
```dockerfile
FROM eclipse-temurin:21-jre
COPY target/api-gateway.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```
