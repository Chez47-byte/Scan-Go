# Smart Retail Shopping System

Production-oriented Scan & Go system for stores like Trends/Zudio.

## Architecture

- Customer app scans physical product barcodes only: EAN-13, EAN-8, Code128, Code39, UPC-A, UPC-E.
- Admin app scans customer receipt QR codes only at the exit gate.
- Mobile apps are plain JavaScript Expo apps and can run on Android, iOS, and web.
- Backend is a Java 21 / Spring Boot 3.2 Maven multi-module system.
- PostgreSQL stores users, active inventory, carts, shopping sessions, permanent bill snapshots, and inventory logs.
- Redis stores OTPs, refresh tokens, and gateway rate-limit counters.
- Billing snapshots cart items, verifies Razorpay HMAC signatures, hard-deletes paid products from `active_products`, generates the exit QR, and asynchronously uploads the PDF receipt.

## Modules

```text
shared/common-domain
shared/common-security
shared/common-utils
backend/gateway
backend/auth-service
backend/product-service
backend/cart-service
backend/billing-service
mobile/customer-app
mobile/admin-app
infra/terraform
```

## Local Setup

1. Create `.env.local` from `.env.local.example`.
2. Provide base64-encoded PEM RSA keys for `JWT_PRIVATE_KEY` and `JWT_PUBLIC_KEY`.
3. Start dependencies and services:

```bash
docker compose up --build
```

4. Gateway runs on `http://localhost:8080`.
5. MailHog is available at `http://localhost:8025`.

Detailed backend run instructions live in [docs/BACKEND_RUNBOOK.md](docs/BACKEND_RUNBOOK.md).
Frontend app structure lives in [docs/FRONTEND_STRUCTURE.md](docs/FRONTEND_STRUCTURE.md).

## Backend Build

```bash
mvn -B verify
mvn -B package -DskipTests
```

The parent POM enforces Jacoco line coverage at 80%.

## API Surface

- Auth: `POST /auth/register`, `/auth/verify-otp`, `/auth/login`, `/auth/refresh`, `/auth/logout`, `/auth/forgot-password`, `/auth/reset-password`
- Products: `GET /products/{barcode}`, `GET /products`, `POST /products`, `PUT /products/{barcode}`, `DELETE /products/{barcode}`, `DELETE /products/batch`
- Cart: `POST /cart/session`, `GET /cart`, `POST /cart/items`, `PATCH /cart/items/{itemId}`, `DELETE /cart/items/{itemId}`, `DELETE /cart/{sessionId}`
- Billing: `POST /billing/orders`, `POST /billing/pay`, `POST /billing/verify-exit`, `GET /billing/history`

## Non-Negotiables Encoded

- Java money fields use `BigDecimal`; database money fields use `NUMERIC(10,2)`.
- Product IDs are admin-supplied barcode strings, never UUIDs.
- Exit QR payload is exactly `sessionId.toString()`.
- `session_items` are permanent billing history.
- Paid products are hard-deleted from `active_products`.
- Customer scanner excludes QR.
- Admin exit scanner accepts QR only.
