# M46 — Storefront doors (backend first)

HTML + JS pages come next. This slice only opens the **HTTP doors** a browser on the gateway origin needs.

## What it is

Pattern **B**: the shop is same-origin on **8080**. Keycloak owns the password form (authorization code + PKCE). Spring services still only see JWTs.

| Door | Why |
| --- | --- |
| `GET /api/1.0/orders` | list orders for `jwt.sub` (`buyerId`) |
| `GET /api/1.0/orders/{id}` and `/saga` | **403** if `buyerId` is not the caller |
| `GET /api/1.0/stock/{sku}` | guests may read remaining stock; PUT/reserve stay protected |
| Gateway `/` | placeholder `index.html` (no JWT) |
| Gateway routes `shipping`, `notifications` | browser can reach those APIs (the services still enforce roles) |
| Keycloak `storefront` | redirect / web origin / post-logout **`http://localhost:8080`**, PKCE S256 |

CORS also allows `http://localhost:8080` (same origin does not need it; leftover `:3000` stays).

**Ceiling:** no login form in Java, no BFF cookie, no seller order inbox, no HTML storefront yet.

## Why we need it now

A page that calls `GET /orders` or `GET /stock` through 8080 would 404 or 403 before this slice. Listing and ownership are what make “my orders” safe.

## Alternatives and trade-off

- **Password grant in `login.html`:** faster, not production.
- **Gateway BFF (pattern C):** cookies; later.
- **Keep GET order world-readable:** any customer with a UUID reads someone else's receipt.

## Where it lives

- order-service `listForBuyer` / `getForBuyer`
- inventory GET stock permitAll
- gateway YAML + `StorefrontRoutes` + `static/index.html`
- `deploy/keycloak/marketplace-realm.json`

## Verify

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
cd D:\Andaru\projects\java-ecommerce
.\mvnw.cmd -B -pl services/order-service -Dtest=OrderControllerTest,OrderServiceTest test
.\mvnw.cmd -B -pl services/inventory-service -Dtest=StockControllerTest test
.\mvnw.cmd -B -pl services/gateway -Dtest=GatewayRoutingTest,StorefrontDoorsTest test
```

Keycloak only re-imports an empty data dir:

```powershell
docker compose up -d --force-recreate keycloak
```

Then `GET http://localhost:8080/` (gateway running) should be HTML without a token.

## Questions

1. Why is PKCE configured on Keycloak, not on order-service?
2. Why 403 (not 404) when Alice opens Bob's order id?
3. Why is GET stock public but reserve still `ROLE_service`?
