# smartdrop-finance-service

[![CI](https://github.com/smartdrop-w/smartdrop-finance-service/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/smartdrop-w/smartdrop-finance-service/actions/workflows/ci.yml)

> **SmartDrop - IoT Liquid Monitoring & Quality Management**  
> *UPC - Fundamentos de Arquitectura de Software (1ASI0657, 2026-20)*  
> *Autor Responsable:* **Jean Niels Arizabal Condori**

---

## Descripción General

Microservicio de facturación, suscripciones SaaS y planificación logística de SmartDrop. Administra planes residenciales y comerciales, métodos de pago, pagos, billetera digital y rutas de entrega/soporte.

## Resumen Técnico

| Dato | Valor |
| --- | --- |
| Puerto | `8085` |
| Base de datos | `drop_finance_db` (TiDB Cloud Serverless / MySQL 8; perfil `dev` usa H2 en memoria) |
| Stack | Java 21, Spring Boot, Arquitectura Hexagonal / DDD |
| Patrones aplicados | Adapter (`PayPalAdapter`, `GoogleMapsAdapter`), Repository Adapter (`FinanceRepositoryAdapter`, `SubscriptionRepositoryAdapter`, `CarrierRepositoryAdapter`, `RouteRepositoryAdapter`) |
| Health Probe | `GET /api/v1/health` |
| Swagger UI / OpenAPI | `/swagger-ui/index.html` y `/v3/api-docs` |

## Endpoints Principales

- `/api/v1/finance/subscriptions` (planes y estado de suscripciones)
- `/api/v1/finance/payments` y `/api/v1/finance/payment-methods` (procesamiento y medios de pago)
- `/api/v1/finance/wallet` (saldo y movimientos del monedero digital)
- `/api/v1/planning/routes` (cálculo y seguimiento de rutas de reposición/soporte)

## Variables de Entorno

- `SPRING_PROFILES_ACTIVE`: `dev` (H2 en memoria, por defecto) o `mysql` (TiDB Cloud / MySQL 8).
- `SERVER_PORT` / `PORT`: puerto HTTP del servicio (por defecto `8085`).
- `DATABASE_HOST`, `DATABASE_PORT`, `DATABASE_USER`, `DATABASE_PASSWORD`, `DATABASE_USE_SSL`, `JPA_DDL_AUTO`: conexión a MySQL / TiDB Cloud.

## Ejecución Local, Docker y Pruebas

```powershell
# 1. Arranque local con perfil dev (H2 en memoria)
./mvnw spring-boot:run

# 2. Pruebas unitarias y de integración
./mvnw -B test

# 3. Construcción de imagen Docker
docker build -t smartdrop-finance-service:v1.2.0 .
```

## Decisiones Arquitectónicas y Desviaciones (v1.2)

- Pasarela y geolocalización desacopladas mediante `PayPalAdapter` y `GoogleMapsAdapter`, aislando la lógica de negocio de cambios en SDKs de terceros.
- Agrupa facturación y planificación logística de rutas manteniendo independencia de base de datos (`drop_finance_db`).
