# Backend Runbook

## What Runs Where

| Service | Port | Purpose | Depends on |
|---|---:|---|---|
| gateway | 8080 | Single public API entry point | Redis, all services |
| auth-service | 8081 | Users, OTP, JWT, Flyway migrations | PostgreSQL, Redis, MailHog |
| product-service | 8082 | Barcode inventory CRUD | PostgreSQL, auth-service for shared DB readiness |
| cart-service | 8083 | Active shopping sessions and cart totals | PostgreSQL, Redis, product-service |
| billing-service | 8084 | Razorpay order/payment, receipt, exit QR | PostgreSQL, Redis, auth/product/cart |

## Required Tools

- Docker Desktop
- Java 21
- Maven 3.9 or fixed Maven wrapper

The current `mvnw.cmd` in this workspace failed in PowerShell on this machine, so install Maven globally or regenerate the wrapper:

```powershell
mvn -N wrapper:wrapper -Dmaven=3.9.9
```

## Environment

Create `.env.local`:

```powershell
Copy-Item .env.local.example .env.local
```

Set these before production-like testing:

- `JWT_PRIVATE_KEY` and `JWT_PUBLIC_KEY`: base64 encoded PEM RSA keys.
- `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`: Razorpay dashboard values.
- `INTERNAL_SERVICE_TOKEN`: same long random value for all backend services.
- AWS/S3 values if PDF and QR uploads should hit real S3.

For local-only API testing, you may keep MailHog and Postgres defaults.

## Run Backend

Build all Spring jars:

```powershell
mvn -B clean package -DskipTests
```

Start the system:

```powershell
docker compose up --build
```

Gateway URL:

```text
http://localhost:8080
```

MailHog:

```text
http://localhost:8025
```

## Health Checks

Run:

```powershell
.\scripts\check-backend.ps1
```

Expected:

- `postgres` health is healthy.
- `redis` responds with `PONG`.
- All service health endpoints return `{"status":"UP"}`.

## Docker Desktop Fixes

If Docker says `Docker Desktop is unable to start`, the code is not the problem. Do this:

1. Open Docker Desktop from the Start Menu.
2. Go to `Troubleshoot`.
3. Click `Restart`.
4. If it still fails, click `Clean / Purge data`, then restart Docker Desktop.
5. Retry:

```powershell
docker version
docker compose ps
```

If Docker says `permission denied while trying to connect to the docker API`, run PowerShell normally after Docker Desktop is fully started, or start Docker Desktop once as your Windows user so it can create the Linux engine pipe.

Manual checks:

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8082/actuator/health
Invoke-RestMethod http://localhost:8083/actuator/health
Invoke-RestMethod http://localhost:8084/actuator/health
Invoke-RestMethod http://localhost:8080/actuator/health
```

## Connectivity Map

```text
Customer/Admin App
  -> gateway:8080
    -> auth-service:8081
    -> product-service:8082
    -> cart-service:8083
    -> billing-service:8084

cart-service
  -> product-service using X-Internal-Token

billing-service
  -> cart-service using X-Internal-Token
  -> product-service using X-Internal-Token
  -> auth-service using X-Internal-Token
  -> Razorpay using RAZORPAY_KEY_ID / RAZORPAY_KEY_SECRET
  -> S3 using AWS credentials
```

## Important Test Flow

1. Register user: `POST /auth/register`
2. Read OTP in MailHog.
3. Verify OTP: `POST /auth/verify-otp`
4. Create product as admin/staff: `POST /products`
5. Customer scans barcode: `GET /products/{barcode}`
6. Add to cart: `POST /cart/items`
7. Create Razorpay order: `POST /billing/orders`
8. Complete payment: `POST /billing/pay`
9. Admin scans exit QR: `POST /billing/verify-exit`

## Razorpay Notes

`POST /billing/orders` calls the Razorpay Java SDK and returns:

```json
{ "orderId": "order_xxx", "amount": 3797.00, "currency": "INR" }
```

`POST /billing/pay` verifies:

```text
HMAC_SHA256(razorpayOrderId + "|" + razorpayPaymentId, RAZORPAY_KEY_SECRET)
```

No database write happens before this signature check.
