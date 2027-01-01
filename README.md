# java-ecommerce

A multi-vendor marketplace. Buyers browse and check out, sellers list products, and admins approve sellers and moderate the catalog. Clients talk only to the gateway. Each service owns its own data.

Spring Boot 4.2 and Java 25. The gateway on port 8080 is an API: routing, rate limit, and JWT check. It does not serve HTML. A separate frontend can call `http://localhost:8080/api/1.0` from `http://localhost:3000`. Login is Keycloak authorization code with PKCE. The services themselves only see JWTs.

## What it does

- Guests can browse the catalog, search, see stock, read reviews, and see recommendations.
- A customer can keep a cart, check out one SKU from one seller, apply voucher `SAVE10` (10% off), and follow the order, shipment, and notification status.
- After a paid order, that buyer can leave one review for the order.
- A customer can apply to become a seller. An admin approves the application, which grants the seller role.
- A seller can create a product and set stock.
- An admin can approve or reject seller applications, hide or unhide a product, and read payouts.

Seed users, password equal to the username:

| User | Role |
| --- | --- |
| `alice` | customer |
| `bob` | seller |
| `carol` | admin |

A new shopper uses Register. Keycloak creates the account and gives it the customer role. The shop never stores the password. The first `GET /api/1.0/me` creates the profile.

## Services

The gateway is the only public HTTP entry. Payment, promotion, and the order webhook stay off the gateway. Order-service calls those with a machine token (`ROLE_service`). Cart calls forward the buyer's JWT, because a cart belongs to one user.

| Service | Port | Role |
| --- | --- | --- |
| gateway | 8080 | API routing, rate limit, JWT check |
| inventory-service | 8081 | Stock. Reserve and release are `ROLE_service`. Reading stock is public. |
| order-service | 8082 | Checkout saga, buyer order list, ownership check |
| catalog-service | 8083 | Products, cached in Redis |
| identity-service | 8084 | Profile, addresses, seller applications |
| cart-service | 8086 | Per-user cart. Redis for 30 minutes, Postgres keeps the copy |
| payment-service | 8087 | Mock charge, webhook back to order, ledger and payouts |
| shipping-service | 8088 | Mock shipment after payment succeeds |
| promotion-service | 8089 | Voucher reserve and release |
| notification-service | 8090 | Email on `order.order.confirmed.v1`, viewed in Mailpit |
| review-service | 8092 | Reviews in MongoDB. Who may review is a Postgres `purchases` row. |
| search-service | 8094 | Product search in OpenSearch |
| recommendation-service | 8095 | Rule-based lists from confirmed purchases |
| admin-service | 8096 | Seller approval, catalog hide, payouts |

## Checkout

`POST /api/1.0/orders` needs a customer JWT and an `Idempotency-Key`.

1. Order-service reads the buyer's cart. Checkout accepts one line.
2. It reserves stock, and reserves the voucher when one is sent.
3. It saves the order as `PENDING_PAYMENT` and writes `order.order.placed.v1` to the outbox in the same transaction. Debezium copies that row to Kafka. The payload is Avro, registered in Schema Registry.
4. Payment charges the payable amount. Header `X-Mock-Payment` can be `SUCCESS`, `FAILURE`, or `DELAY`. The saga timeout does not fail an order while that charge is still in flight. A late `SUCCEEDED` after a timeout reserves stock again and continues checkout.
5. On success the order becomes `PAID`, shipping is created, and the cart is cleared. On failure stock and the voucher are released and the order is `FAILED`.
6. After shipping succeeds, the outbox gets `order.order.confirmed.v1`. Notification sends mail. Review-service records the purchase. Recommendation-service records the SKU.

A buyer can list only their own orders. Opening someone else's order id returns 403.

## Data and local infrastructure

`docker compose` runs the shared infrastructure. The Java services run on the host and connect to `localhost`.

| Piece | Port | Used for |
| --- | --- | --- |
| Keycloak | 8180 | Realm `marketplace`, users, clients |
| Postgres | 5432 | One database per service: orders, inventory, payments, shipping, promotions, notifications, reviews, identity, carts |
| MongoDB | 27017 | Catalog products and review documents |
| Redis | 6379 | Cart, catalog cache, gateway rate limit, recommendations |
| Kafka | 9092 | Domain events |
| Schema Registry | 8091 | Avro schemas |
| Kafka Connect | 8093 | Debezium outbox connector |
| Kafka UI | 8085 | Topics and connector status |
| OpenSearch | 9200 | Search index |
| Mailpit | 8025 | Captured notification mail |
| Prometheus | 9090 | Metrics, 6 hour retention |
| Grafana | 3001 | Dashboards. Login `admin` / `admin`. |
| Tempo | 3200 | Traces |
| Loki | 3100 | Logs |
| OpenTelemetry Collector | 4317, 4318 | Trace and log export |

Postgres must allow logical replication for the `orders` role, and the Debezium connector `orders-outbox` must be `RUNNING`. Otherwise confirmed orders never reach review-service, and a review is rejected as not a completed purchase.

## Learning notes

The repo was built one milestone at a time. Each note says what that step added and why.

Current milestone: **M46 API doors**. The gateway stays an API. A frontend, when added, runs on another origin and calls `/api/1.0`.

- [M1 hexagonal architecture](docs/learning/01-hexagonal-architecture.md)
- [M2 validation and ProblemDetail](docs/learning/02-validation-and-problem-detail.md)
- [M3 MongoDB adapter](docs/learning/03-mongodb-adapter.md)
- [M4 Testcontainers](docs/learning/04-testcontainers.md)
- [M5 ArchUnit](docs/learning/05-archunit.md)
- [M6 OpenAPI and pagination](docs/learning/06-openapi-and-pagination.md)
- [M7 basic CI](docs/learning/07-basic-ci.md)
- [M8 relational adapter](docs/learning/08-relational-adapter.md)
- [M9 Flyway](docs/learning/09-flyway.md)
- [M10 optimistic locking](docs/learning/10-optimistic-locking.md)
- [M11 shared parent POM](docs/learning/11-parent-pom.md)
- [M12 service-to-service REST](docs/learning/12-sync-rest.md)
- [M13 Resilience4j](docs/learning/13-resilience4j.md)
- [M14 Spring Cloud Gateway](docs/learning/14-spring-cloud-gateway.md)
- [M15 Keycloak and JWT](docs/learning/15-keycloak-jwt.md)
- [M16 identity-service](docs/learning/16-identity-service.md)
- [M17 ownership and machine auth](docs/learning/17-ownership-and-machine-auth.md)
- [M18 Kafka JSON](docs/learning/18-kafka-json.md)
- [M19 transactional outbox](docs/learning/19-transactional-outbox.md)
- [M20 idempotency](docs/learning/20-idempotency.md)
- [M21 retry and DLT](docs/learning/21-retry-dlt.md)
- [M22 metrics](docs/learning/22-metrics.md)
- [M23 distributed tracing](docs/learning/23-tracing.md)
- [M24 structured logs](docs/learning/24-structured-logs.md)
- [M25 cart-service](docs/learning/25-cart-service.md)
- [M26 saga orchestration](docs/learning/26-saga-orchestration.md)
- [M27 saga tracking](docs/learning/27-saga-tracking.md)
- [M28 Avro and Schema Registry](docs/learning/28-avro-schema-registry.md)
- [M29 Debezium CDC](docs/learning/29-debezium-cdc.md)
- [M30 shipping-service](docs/learning/30-shipping-service.md)
- [M31 promotion-service](docs/learning/31-promotion-service.md)
- [M32 notification-service](docs/learning/32-notification-service.md)
- [M33 review-service](docs/learning/33-review-service.md)
- [M34 payment ledger](docs/learning/34-payment-ledger.md)
- [M35 catalog cache](docs/learning/35-catalog-cache.md)
- [M36 search-service](docs/learning/36-search-service.md)
- [M37 recommendation-service](docs/learning/37-recommendation-service.md)
- [M38 admin-service](docs/learning/38-admin-service.md)
- [M39 gateway rate limiting](docs/learning/39-gateway-rate-limit.md)
- [M40 k6 scenarios](docs/learning/40-k6-scenarios.md)
- [M41 SLO dashboards](docs/learning/41-slo-dashboards.md)
- [M42 profiling and tuning](docs/learning/42-profiling-and-tuning.md)
- [M43 static analysis](docs/learning/43-static-analysis.md)
- [M44 security scanning](docs/learning/44-security-scanning.md)
- [M45 E2E and images](docs/learning/45-e2e-and-images.md)
- [M46 API doors (PKCE, no HTML on the gateway)](docs/learning/46-storefront-doors.md)
