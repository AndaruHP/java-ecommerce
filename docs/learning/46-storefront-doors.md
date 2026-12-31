# M46 — API doors (PKCE, gateway stays an API)

The gateway is the public HTTP API on **8080**. It routes `/api/1.0/**`, checks JWTs, and rate-limits. It does not serve HTML, CSS, or JavaScript. A frontend, when one exists, runs on another origin such as `http://localhost:3000` and calls the gateway. Keycloak owns the password form (**authorization code + PKCE**). Java services still only see JWTs.

## Backend doors

| Door | Why |
| --- | --- |
| `GET /api/1.0/orders` | list orders for `jwt.sub` (`buyerId`) |
| `GET /api/1.0/orders/{id}` and `/saga` | **403** if `buyerId` is not the caller |
| `GET /api/1.0/stock/{sku}` | guests may read remaining stock; PUT/reserve stay protected |
| Gateway routes `shipping`, `notifications` | a client can reach those APIs (the services still enforce roles) |
| Keycloak `storefront` | redirect / web origin **`http://localhost:3000`**, PKCE S256, registration allowed |

CORS allows `http://localhost:3000`.

## Why we need it now

A page that calls `GET /orders` or `GET /stock` through 8080 would 404 or 403 before the doors. Listing and ownership make “my orders” safe. PKCE is what a public client does. Serving the page from the gateway mixed the API door with static files and filled traces with HTML, CSS, and JS requests.

## Alternatives and trade-off

- **Password grant in the browser:** faster, not production.
- **Gateway BFF:** cookies; later.
- **Keep GET order world-readable:** any customer with a UUID reads someone else's receipt.
- **Serve HTML from the gateway:** one origin, but the gateway stops being only an API.

## Where it lives

- order-service `listForBuyer` / `getForBuyer`
- inventory GET stock permitAll
- gateway YAML
- `deploy/keycloak/marketplace-realm.json`

## Verify

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
cd D:\Andaru\projects\java-ecommerce
.\mvnw.cmd -B -pl services/order-service -Dtest=OrderControllerTest,OrderServiceTest test
.\mvnw.cmd -B -pl services/inventory-service -Dtest=StockControllerTest test
.\mvnw.cmd -B -pl services/gateway -Dtest=GatewayRoutingTest,StorefrontDoorsTest test
```

`GET http://localhost:8080/` is not a shop page. Catalog is `GET http://localhost:8080/api/1.0/products`.

## Questions

1. Why is PKCE configured on Keycloak, not on order-service?
2. Why 403 (not 404) when Alice opens Bob's order id?
3. Why is GET stock public but reserve still `ROLE_service`?
4. Why should a browser call port 8080 instead of each service port?
