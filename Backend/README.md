## Smart Retail Inventory (Backend)

Spring Boot backend for a retail inventory system: **products, inventory by location, suppliers, purchase orders, sales, and reports**. **Completed sales reduce stock** at the sale location; **receiving a purchase order adds stock** at the PO destination (or `app.procurement.default-receive-location-id`). **New purchase orders** get `PENDING` status and, if the client omits `orderNumber`, a generated value `{app.procurement.order-number-prefix}-{padded id}` (see `application.properties`).

**Low-stock email:** when inventory **first** drops to or below the reorder point (`quantityOnHand <= reorderPoint`), the app can email the location’s **manager** (`Location.managerEmail`). While stock **stays** low, **repeat reminders** can be sent on a schedule (see below). SMTP must be configured; with **Gmail**, use an **app password** (not the normal account password) when 2-Step Verification is enabled.

### Tech stack
- **Java**: 21
- **Build**: Maven (multi-module)
- **DB**: MySQL (`inventory_db`)
- **Docs**: Swagger / OpenAPI (Bearer JWT scheme `bearerAuth` for testing protected endpoints)
- **Auth**: Spring Security + **JWT** (HS256, stateless)
- **Mail**: Spring `JavaMailSender` when `spring.mail.host` (and related) are set
- **Scheduling**: Spring `@Scheduled` for low-stock reminder job (`@EnableScheduling` in `SchedulingConfig`)

### Modules
- **`inventory-api`**: entities + shared DTOs/contracts
- **`inventory-service`**: services, repositories, controller implementations, security, JWT issuance and validation, low-stock notification + scheduled reminders
- **`inventory-app`**: runnable app + `application.properties` + DB scripts (`schema.sql`, `data.sql`) and optional one-off SQL under `src/main/resources/db/`

---

## Run locally

### Prerequisites
- Java 21
- Maven
- MySQL 8+

### 1) Create the database (once)

Create the DB:

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS inventory_db;"
```

### 2) Initialize schema + seed data (first time only)

**Important:** `schema.sql` drops tables. Do **not** run it on every restart.

Run these once (from MySQL Workbench or CLI):
- `Backend/inventory-app/src/main/resources/schema.sql`
- `Backend/inventory-app/src/main/resources/data.sql`

### 2b) Upgrading an existing database (low-stock reminders)

If your `INVENTORY` table was created before the reminder feature, add the notification timestamp column once:

- `Backend/inventory-app/src/main/resources/db/add-low-stock-notified-at-column.sql`

Fresh installs that run the current `schema.sql` already include `LOW_STOCK_NOTIFIED_AT` on `INVENTORY`.

### 3) Configure DB connection and JWT

Edit:
- `Backend/inventory-app/src/main/resources/application.properties`

Key properties:

```properties
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

# keep data on restart
spring.sql.init.mode=never
spring.jpa.hibernate.ddl-auto=none

# JWT signing (required). Use a long random secret in production (32+ characters recommended).
app.jwt.secret=your-secret-here
app.jwt.expiration-ms=86400000
```

The default `spring.security.user.*` Boot user is **not** used for `/api/**`; API access is via JWTs issued at login.

### 4) Low-stock email and reminders (optional)

In `application.properties`:

| Property | Purpose |
|----------|---------|
| `app.notify.low-stock.enabled` | Master switch for low-stock emails and the reminder scheduler |
| `spring.mail.host`, `spring.mail.port`, `spring.mail.username`, `spring.mail.password`, SMTP auth / TLS | Required for sending mail |
| `app.notify.low-stock.reminder-enabled` | If `true`, send repeat emails while stock remains low |
| `app.notify.low-stock.reminder-interval-hours` | Minimum hours after the **last** low-stock email before another reminder (default `24`) |
| `app.notify.low-stock.reminder-cron` | Spring **6-field** cron for how often the job **checks** who is due (default hourly) |

**Behavior (summary):**
- **First mail:** sent when a row **newly** becomes low (it was not low before the update). On success, `LOW_STOCK_NOTIFIED_AT` is set on `INVENTORY`.
- **Recovery:** when stock rises above the reorder point, `LOW_STOCK_NOTIFIED_AT` is cleared so the next dip is treated as a new event.
- **Reminders:** scheduled job loads rows that are still low, have a non-null `LOW_STOCK_NOTIFIED_AT`, and that timestamp is older than `reminder-interval-hours`; sends a “Reminder” email and refreshes the timestamp.

**Data:** set `MANAGER_EMAIL` on each row in `LOCATIONS` so the recipient is known.

**Gmail:** use [Google App Passwords](https://myaccount.google.com/apppasswords) for `spring.mail.password` when 2-Step Verification is on. Prefer environment variables or a non-committed profile for secrets in real environments.

### 5) Start the backend

From `Backend/`:

```bash
mvn clean install -DskipTests
```

From `inventory-app/`:

```bash
mvn spring-boot:run
```

Backend runs at:
- **API base**: `http://localhost:8081/api`
- **Swagger UI**: `http://localhost:8081/swagger-ui.html` (see `springdoc.swagger-ui.path`)

Use **Authorize** in Swagger UI and paste `Bearer <token>` from a successful login, or call protected endpoints with that header from the client.

---

## Reports dashboard API

`GET /api/reports/dashboard` returns a JSON object used by the UI dashboard, for example:

- `lowStockItemsCount`
- `pendingOrdersCount`
- `overdueOrdersCount`
- `salesRevenueLast30Days`
- `purchaseOrderValueLast30Days`

Clients should use these exact property names (not legacy aliases like `lowStockCount` or `revenueLast30Days`).

---

## Authentication & roles

### How login works
- UI (or any client) calls `POST /api/auth/login` with `{ "username": "...", "password": "..." }`.
- The server validates credentials against the database (BCrypt) and returns an **`AuthResponse`** with **`userName`**, **`role`**, **`accessToken`** (JWT), and **`tokenType`** (`Bearer`).
- For all protected API requests, send:

```
Authorization: Bearer <accessToken>
```

Invalid or expired tokens receive **401** with a JSON error body. Missing authentication on protected routes is rejected by Spring Security (typically **403** without a token, depending on configuration).

### Roles in DB
Seed roles are in `ROLES`:
- **`ADMIN`**
- **`USER`**

Signup (`POST /api/auth/signup`) creates a user with default role **`USER`**.

JWTs include a **`roles`** claim; the backend maps them to `ROLE_ADMIN` / `ROLE_USER` for authorization.

### Access rules (current)
- **Public**: `/api/auth/**`, Swagger/OpenAPI endpoints, preflight `OPTIONS`
- **ADMIN only**: write operations for products/suppliers/locations/orders (POST/PUT/PATCH/DELETE)
- **ADMIN + USER**: read operations as configured, inventory, sales, reports

---

## Common problems

### “My data disappears on restart”
You were running SQL init every time. Keep:
- `spring.sql.init.mode=never`

### 401 after some time
JWTs expire after **`app.jwt.expiration-ms`**. Log in again to obtain a new token.

### Low-stock email: “Authentication failed”
SMTP rejected the credentials. For Gmail, use an app password and verify `spring.mail.username` / host / port / TLS settings.

### Low-stock reminders never fire
Confirm `app.notify.low-stock.enabled=true`, mail is configured, `LOW_STOCK_NOTIFIED_AT` exists on `INVENTORY`, and the row has stayed low longer than `app.notify.low-stock.reminder-interval-hours` since the last successful email.
