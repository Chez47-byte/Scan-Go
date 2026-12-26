# Scan & Go — Project Architecture and Flow

## 1. Project overview

Scan & Go is a retail shopping prototype. A customer scans a product barcode, adds the product to a cart, pays, and shows a receipt QR at the exit. A staff member scans the QR to check the shopping session. Staff also use a separate app to manage inventory.

This guide describes the source layout and intended flows. Some screens still use placeholder actions. The complete flow has not been verified in a running environment as part of this documentation review.

## 2. Architecture

```mermaid
flowchart TD
    C[Customer Expo app] --> G[API Gateway 8080]
    A[Staff Expo app] --> G
    G --> AU[Auth 8081]
    G --> P[Products 8082]
    G --> CA[Cart 8083]
    G --> B[Billing 8084]
    CA --> P
    B --> CA
    B --> P
    B --> AU
    AU --> DB[(PostgreSQL)]
    P --> DB
    CA --> DB
    B --> DB
    AU --> R[(Redis)]
    G --> R
    AU --> M[Local email inbox]
    B --> RP[Razorpay]
    B --> S3[File storage]
    P --> S3
```

The apps send HTTP requests to the gateway. The gateway routes them to the appropriate Spring Boot service. Cart and billing also call other services. PostgreSQL holds business records and Redis holds temporary application data.

| Component | Technology | Responsibility |
|---|---|---|
| Customer app | React Native, Expo | Shopping, scanning, cart and checkout |
| Staff app | React Native, Expo | Inventory entry and exit checks |
| Gateway | Spring Cloud Gateway | Public API routing |
| Backend services | Java 21, Spring Boot | Account, product, cart and billing workflows |
| Database | PostgreSQL, Spring Data JPA | Persistent records |
| Migrations | Flyway | Database schema changes |
| Temporary storage | Redis | Short lived data and gateway counters |
| Payments | Razorpay | Checkout and payment orders |
| Files | S3 utility | Product images, QR images and receipt PDFs |
| Local runtime | Docker Compose | Starts backend dependencies and services |
| Infrastructure | Terraform | AWS infrastructure definitions |
| Frontend data | Axios, React Query, Zustand | HTTP calls, server data and local state |
| Navigation | React Navigation | Screen transitions |
| Build | Maven, pnpm | Java builds and JavaScript dependencies |

## 3. System design concepts

| Concept | Application in this project |
|---|---|
| Microservices | Auth, product, cart and billing are separate applications behind a gateway. |
| API gateway | The gateway routes frontend requests through port 8080. |
| Client–server | The two frontend apps request data from backend services. |
| REST | HTTP endpoints represent account, product, cart and billing operations. |
| Layered architecture | Controllers receive requests, services apply business rules, repositories access records, and domain classes represent data. |
| Repository pattern | Spring Data repositories provide database operations. |
| DTOs | Data transfer objects describe information exchanged between components. |
| Dependency injection | Spring creates and connects service components. |
| Shared database | Services use the same PostgreSQL database. The design does not give each service its own database. |
| Synchronous service calls | Cart and billing request data from other services over HTTP. |
| Transactions | Spring transactions group database operations within a service. They do not automatically cover calls to other services. |
| Snapshots | Purchased item details are copied into permanent bill records. |
| Containerization | Dockerfiles package JARs and Compose starts local containers. |
| Infrastructure as code | Terraform files describe intended AWS resources. |

## 4. Root directory

```text
Scan & Go/
├── backend/
├── mobile/
├── shared/
├── infra/
├── docs/
├── scripts/
├── src/
├── .github/
├── .mvn/
├── .env.local
├── .env.local.example
├── .gitignore
├── docker-compose.yml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

| Path | Purpose |
|---|---|
| `backend/` | Java service applications and gateway |
| `mobile/` | Customer and staff Expo apps |
| `shared/` | Reusable Java modules |
| `infra/` | Terraform infrastructure files |
| `docs/` | Project documentation |
| `scripts/` | Local helper scripts |
| `src/` | Separate root demo application and its test |
| `.github/` | GitHub project configuration directory |
| `.mvn/` | Maven wrapper configuration |
| `.env.local` | Local environment values, which should be excluded from Git |
| `.env.local.example` | Example environment settings |
| `.gitignore` | Git exclusion rules |
| `docker-compose.yml` | Local containers, ports and dependencies |
| `pom.xml` | Parent Maven build and module list |
| `mvnw`, `mvnw.cmd` | Maven wrapper launchers for Unix and Windows |
| `README.md` | Project overview and setup |
| `HELP.md` | General Spring project help |
| `.gitattributes` | Git file attribute settings |

## 5. Backend files

Each service has a `pom.xml` for its Maven build, a `Dockerfile` that copies the built JAR, and `src/main/resources/application.yml` for runtime settings. Java source lives under `src/main/java/com/retail/` in a service specific package. `backend/pom.xml` is the backend parent POM.

### Gateway — port 8080

| File | Logic |
|---|---|
| `GatewayApplication.java` | Starts the gateway application |
| `GatewayFilters.java` | Defines gateway request processing filters |
| `application.yml` | Maps API routes to service addresses |

### Auth service — port 8081

| File | Logic |
|---|---|
| `AuthServiceApplication.java` | Starts the account service |
| `AuthSecurityConfig.java` | Framework configuration for account access |
| `api/AuthController.java` | Exposes account operations |
| `api/AuthDtos.java` | Defines account request and response formats |
| `domain/User.java` | Represents a user record |
| `repo/UserRepository.java` | Reads and writes user records |
| `service/AuthService.java` | Coordinates registration, verification and account workflows |
| `resources/db/migration/` | Holds the Flyway schema migrations listed below |

### Product service — port 8082

| File | Logic |
|---|---|
| `ProductServiceApplication.java` | Starts the product service |
| `ProductSecurityConfig.java` | Framework configuration for product endpoints |
| `api/ProductController.java` | Receives product requests |
| `api/ProductDtos.java` | Describes product creation and update inputs |
| `domain/ActiveProduct.java` | Represents an active inventory record |
| `repo/ActiveProductRepository.java` | Persists and retrieves products |
| `service/ProductService.java` | Looks up, searches, creates, updates and deletes products |

Product creation checks for a duplicate barcode, stores product details and optionally stores an image. Search supports category, name or brand, low stock filtering and pagination. Product IDs are barcode strings.

### Cart service — port 8083

| File | Logic |
|---|---|
| `CartServiceApplication.java` | Starts the cart service |
| `CartSecurityConfig.java` | Framework configuration for cart endpoints |
| `api/CartController.java` | Exposes session and cart operations |
| `client/ProductClient.java` | Retrieves product details from the product service |
| `domain/CartItem.java` | Represents a cart line and quantity |
| `domain/ShoppingSession.java` | Represents an active shopping session |
| `repo/CartItemRepository.java` | Reads and writes cart items |
| `repo/ShoppingSessionRepository.java` | Reads and writes sessions |
| `service/CartService.java` | Starts or resumes sessions, changes quantities and calculates totals |

Adding an item looks up the product and creates or updates the cart line. A quantity of zero or less removes the line. The cart service uses the shared bill calculator for totals.

### Billing service — port 8084

| File | Logic |
|---|---|
| `BillingServiceApplication.java` | Starts the billing service |
| `BillingSecurityConfig.java` | Framework configuration for billing endpoints |
| `api/BillingController.java` | Receives order, payment, history and exit requests |
| `api/BillingDtos.java` | Defines billing inputs and responses |
| `client/ServiceClients.java` | Calls cart, product and account services |
| `config/RazorpayConfig.java` | Creates the payment client configuration |
| `domain/ShoppingSession.java` | Represents billing session details and status |
| `domain/SessionItem.java` | Represents a purchased item snapshot |
| `repo/ShoppingSessionRepository.java` | Persists and finds sessions |
| `repo/SessionItemRepository.java` | Persists and retrieves purchased items |
| `service/BillingService.java` | Coordinates orders, payment results, snapshots, receipts, history and exit confirmation |

Billing retrieves the cart, creates a Razorpay order and processes the returned payment result. It copies purchased item details into session items, requests deletion of the listed active product records, clears the cart and marks the session paid. It creates a QR containing the session ID and generates a receipt PDF. Exit verification changes a paid session to exited.

The current deletion behavior removes whole product records. The inventory model also contains a stock quantity, so the desired behavior for multiple units needs a business decision.

### Database migrations

Under `backend/auth-service/src/main/resources/db/migration/` the SQL files create the schema in order.

| File | Purpose |
|---|---|
| `V1__create_users.sql` | User records |
| `V2__create_active_products.sql` | Active inventory |
| `V3__create_sessions.sql` | Shopping sessions |
| `V4__create_session_items.sql` | Purchased item snapshots |
| `V5__create_cart_items.sql` | Active cart lines |
| `V6__create_inventory_log.sql` | Inventory action records |

### Session lifecycle

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> PAID
    PAID --> EXITED
```

`ACTIVE` represents shopping in progress, `PAID` represents a recorded payment, and `EXITED` represents an approved exit. Purchased item snapshots retain bill details after inventory changes.

## 6. Shared Java modules

Each module has its own `pom.xml` and Java source under `src/main/java/`.

### common-domain

| File | Purpose |
|---|---|
| `dto/ApiError.java` | Common API error response |
| `dto/BillRowDto.java` | One bill line |
| `dto/BillSummaryDto.java` | Bill totals and lines |
| `dto/CartDto.java` | Complete cart response |
| `dto/CartItemDto.java` | One cart item |
| `dto/ExitScanResultDto.java` | Exit decision and bill information |
| `dto/ProductDto.java` | Product details exchanged between components |
| `dto/ReceiptDto.java` | Customer receipt information |
| `dto/SessionHistoryDto.java` | Purchase history entry |
| `dto/UserDto.java` | Shared user information |
| `enums/InventoryAction.java` | Inventory action categories |
| `enums/PaymentMethod.java` | Payment method values |
| `enums/SessionStatus.java` | Shopping session states |
| `enums/UserRole.java` | Account role values |
| `exception/DuplicateResourceException.java` | Duplicate record error |
| `exception/GlobalExceptionHandler.java` | Converts application errors to API responses |
| `exception/PaymentException.java` | Payment workflow error |
| `exception/ResourceNotFoundException.java` | Missing record error |
| `exception/UnauthorizedException.java` | Account access error |
| `exception/ValidationException.java` | Invalid application input |
| `util/BillCalculator.java` | Price, discount, line total and bill summary calculations |

### common-security

| File | General role |
|---|---|
| `SecurityConfig.java` | Shared framework configuration |
| `JwtTokenProvider.java` | Account token component |
| `JwtAuthFilter.java` | Request identity component |
| `InternalServiceAuthFilter.java` | Internal service identity component |

### common-utils

| File | Purpose |
|---|---|
| `EmailUtil.java` | Sends application email |
| `PdfReceiptGenerator.java` | Generates bill PDFs |
| `QrCodeUtil.java` | Generates QR images |
| `S3Util.java` | Stores files through the configured storage provider |

## 7. Customer app

Path `mobile/customer-app/`. The app uses React Native and Expo for web and mobile development.

| File | Purpose |
|---|---|
| `index.js` | Registers the application entry point |
| `App.js` | Root application component |
| `app.json` | Expo settings |
| `package.json` | Dependencies and launch commands |
| `pnpm-lock.yaml` | Resolved dependency versions |
| `metro.config.js` | JavaScript bundler configuration |
| `src/navigation/index.jsx` | Stack and tab navigation |
| `src/api/client.js` | Shared HTTP client |
| `src/api/products.js` | Product lookup by barcode |
| `src/api/cart.js` | Cart retrieval, additions and quantity changes |
| `src/api/billing.js` | Order creation, payment submission and history requests |
| `src/store/authStore.js` | Local user state |
| `src/store/cartStore.js` | Local cart count state |
| `src/utils/tokenStore.js` | Stores and retrieves session tokens |
| `src/utils/formatters.js` | Formats values such as rupee amounts |
| `src/utils/ui.js` | Shared visual components, styles and colors |

### Customer screens

| File under `src/screens/` | Logic |
|---|---|
| `SplashScreen.jsx` | Opens login or tabs based on a stored session token |
| `LoginScreen.jsx` | Displays the login form and currently navigates directly to tabs |
| `RegisterScreen.jsx` | Displays registration fields and currently navigates to OTP entry |
| `VerifyOtpScreen.jsx` | Displays OTP fields and currently navigates to tabs |
| `HomeScreen.jsx` | Shows shopping instructions and opens scanning |
| `ScanScreen.jsx` | Reads product barcodes or accepts manual entry |
| `ProductDetailScreen.jsx` | Loads product details and adds a product to the cart |
| `CartScreen.jsx` | Displays cart lines, changes quantities and opens payment |
| `PaymentScreen.jsx` | Creates an order and opens Razorpay checkout |
| `ReceiptScreen.jsx` | Displays bill details and the exit QR |
| `HistoryScreen.jsx` | Loads and displays purchase history |
| `ProfileScreen.jsx` | Displays a profile placeholder |

The scanner is configured for EAN-13, EAN-8, Code 128, Code 39, UPC-A and UPC-E. The receipt QR contains the session ID.

```mermaid
flowchart TD
    S[Splash] --> L[Login]
    L --> R[Register]
    R --> O[OTP]
    L --> T[Main tabs]
    O --> T
    T --> H[Home]
    T --> C[Cart]
    T --> Y[History]
    T --> P[Profile]
    H --> B[Scan]
    B --> D[Product detail]
    D --> C
    C --> Pay[Payment]
    Pay --> Rec[Receipt]
    Rec --> T
```

## 8. Staff app

Path `mobile/admin-app/`. This app provides inventory and exit screens for store staff.

| File | Purpose |
|---|---|
| `index.js` | Registers the application |
| `App.js` | Root application component |
| `app.json` | Expo settings |
| `package.json` | Dependencies and launch commands |
| `pnpm-lock.yaml` | Resolved dependency versions |
| `metro.config.js` | JavaScript bundler configuration |
| `src/navigation/index.jsx` | Staff stack and tabs |
| `src/api/client.js` | Shared HTTP client |
| `src/api/products.js` | Lists products and submits new product data |
| `src/api/billing.js` | Sends an exit QR value for verification |
| `src/utils/tokenStore.js` | Stores and retrieves session tokens |
| `src/utils/formatters.js` | Formats display values |
| `src/utils/ui.js` | Shared visual components and styles |

### Staff screens

| File under `src/screens/` | Logic |
|---|---|
| `LoginScreen.jsx` | Displays staff login fields and currently navigates to tabs |
| `DashboardScreen.jsx` | Loads low stock products and displays metric placeholders |
| `InventoryScreen.jsx` | Lists products and opens the add product form |
| `AddProductScreen.jsx` | Scans a barcode, collects product fields and submits the product |
| `ScanExitScreen.jsx` | Reads a receipt QR and requests an exit decision |
| `ExitResultScreen.jsx` | Displays approval or denial and bill information |
| `ProfileScreen.jsx` | Displays profile and placeholder actions |

```mermaid
flowchart TD
    L[Staff login] --> T[Staff tabs]
    T --> D[Dashboard]
    T --> I[Inventory]
    I --> A[Add product]
    T --> S[Scan exit QR]
    S --> R[Exit result]
    T --> P[Profile]
```

## 9. Local infrastructure

The Compose file defines the following services.

| Service | Port | Purpose |
|---|---|---|
| postgres | 5432 | Persistent database |
| redis | 6379 | Temporary data |
| mailhog | 1025, 8025 | Local email delivery and inbox using Mailpit |
| auth-service | 8081 | Account workflows |
| product-service | 8082 | Inventory |
| cart-service | 8083 | Shopping cart |
| billing-service | 8084 | Billing and exit confirmation |
| gateway | 8080 | API entry point |

The service Dockerfiles expect JARs in their respective `target/` directories. Build the Java modules before starting Compose. The frontend apps run separately with Expo.

## 10. Cloud infrastructure

| File | Intended purpose |
|---|---|
| `infra/terraform/main.tf` | Declares the AWS provider and calls modules |
| `infra/terraform/variables.tf` | Defines configurable values |
| `modules/vpc/main.tf` | Network infrastructure |
| `modules/rds/main.tf` | Managed relational database |
| `modules/elasticache/main.tf` | Managed Redis infrastructure |
| `modules/s3/main.tf` | Object storage |
| `modules/ecs/main.tf` | Container hosting |
| `modules/alb/main.tf` | Application load balancing |

These files describe intended infrastructure. A successful cloud deployment has not been verified.

## 11. Documentation and helper files

| File | Purpose |
|---|---|
| `docs/BACKEND_RUNBOOK.md` | Backend setup, ports and troubleshooting |
| `docs/FRONTEND_STRUCTURE.md` | Frontend structure and launch commands |
| `docs/PROJECT_ARCHITECTURE.md` | This architecture and flow guide |
| `scripts/check-backend.ps1` | Checks container status and local service health |
| `src/main/java/com/example/demo/DemoApplication.java` | Root demo Spring application |
| `src/main/resources/application.properties` | Root demo settings |
| `src/test/java/com/example/demo/DemoApplicationTests.java` | Root demo test |

Generated directories such as `target/`, `node_modules/`, `.expo/` and `dist/` contain build output or installed dependencies.

## 12. End to end business flows

### A. Customer registration

The customer enters account details. The app is intended to send them through the gateway to the auth service. The service records the account and sends an OTP through the local email service. The customer enters the OTP and receives the account result. The current frontend forms still use placeholder navigation.

### B. Staff adds a product

```mermaid
sequenceDiagram
    participant S as Staff app
    participant G as Gateway
    participant P as Product service
    participant D as PostgreSQL
    S->>G: Submit barcode and product details
    G->>P: Forward create request
    P->>D: Check and save product
    D-->>P: Saved record
    P-->>S: Product response through gateway
```

### C. Customer scans a product

```mermaid
sequenceDiagram
    participant C as Customer app
    participant G as Gateway
    participant P as Product service
    participant D as PostgreSQL
    C->>G: Look up barcode
    G->>P: Forward lookup
    P->>D: Find product
    D-->>P: Product details
    P-->>C: Product response through gateway
```

The app displays the product name, price, discount and stock information.

### D. Customer adds to cart

```mermaid
sequenceDiagram
    participant C as Customer app
    participant G as Gateway
    participant T as Cart service
    participant P as Product service
    participant D as PostgreSQL
    C->>G: Add barcode
    G->>T: Forward request
    T->>P: Get product details
    P-->>T: Product
    T->>D: Save cart line
    T->>T: Calculate totals
    T-->>C: Updated cart through gateway
```

### E. Checkout and receipt

```mermaid
sequenceDiagram
    participant C as Customer app
    participant G as Gateway
    participant B as Billing service
    participant T as Cart service
    participant R as Razorpay
    participant D as PostgreSQL
    C->>G: Create order
    G->>B: Forward request
    B->>T: Get cart
    B->>R: Create payment order
    R-->>C: Checkout order through billing and gateway
    C->>R: Complete checkout
    C->>G: Submit payment result
    G->>B: Forward result
    B->>D: Store purchased items and paid session
    B-->>C: Receipt and exit QR through gateway
```

Billing also requests removal of active product records, clears the cart and creates receipt files. The diagram summarizes the business flow and does not show every operation.

### F. Staff verifies exit

```mermaid
sequenceDiagram
    participant S as Staff app
    participant G as Gateway
    participant B as Billing service
    participant D as PostgreSQL
    S->>G: Submit scanned session QR
    G->>B: Forward exit request
    B->>D: Find session and bill
    B->>B: Check session status
    B->>D: Mark paid session exited
    B-->>S: Approval or denial through gateway
```

Only a session in the paid state receives approval. Other states return a denial.

## 13. Request flow through a service

```mermaid
flowchart TD
    A[Frontend screen] --> B[Frontend API module]
    B --> C[Gateway]
    C --> D[Controller]
    D --> E[Service]
    E --> F[Repository]
    F --> G[(PostgreSQL)]
    E --> H[Other service client]
```

The screen starts an operation. The API module sends the request. The controller accepts it, the service applies the business rules, and the repository accesses the database. The response travels back to the screen.

## 14. Current readiness and remaining work

| Area | Current source state |
|---|---|
| Backend services | Present |
| Product and cart operations | Implemented in source |
| Billing and receipt flow | Implemented in source, runtime verification outstanding |
| Customer and staff screens | Present |
| Account screens | Placeholder actions remain |
| Staff dashboard | Low stock lookup present, other metrics are placeholders |
| Staff inventory search | Input present, filtering not connected |
| Profile actions | Placeholder actions remain |
| Docker and migrations | Configuration present |
| Terraform | Definitions present, deployment unverified |
| Automated tests | Limited evidence of service tests |
| Full shopping flow | Not verified end to end |

Remaining work includes connecting account forms, completing profile actions and dashboard metrics, connecting inventory search, and deciding how purchases should affect stock quantities. The customer billing API file also contains a TypeScript annotation in a JavaScript file that may prevent bundling. Run the complete flow after addressing these issues and add tests for cart totals, billing and exit transitions.

## 15. Local startup summary

From the project root, build the Java services and start Docker Desktop before running Compose.

```powershell
mvn -B clean package -DskipTests
docker compose up --build -d
docker compose ps
```

In separate PowerShell windows, enter each app directory, install dependencies and start Expo. Set the API URL to `http://localhost:8080` for browser development.

```powershell
pnpm install
$env:EXPO_PUBLIC_API_URL="http://localhost:8080"
pnpm web
```

For a physical phone, use the computer's LAN address for the API URL. See the backend runbook and frontend structure guide for setup details.
