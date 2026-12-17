# Order Management — Final Project (Spring Boot)

A multi-layered REST API and Web UI application for managing customer orders with a **built-in product catalog**, **automatic server-side pricing**, and **order status workflow**.

## Features
- **Domain Modeling (OOP):** `Order` entity with full encapsulation (`id`, `customerName`, `productName`, `totalAmount`, `status`), `equals`, `hashCode`, and `toString`.
- **Automatic Pricing (Catalog):** Products and their prices live on the backend (`GET /api/orders/catalog`). Customers pick a product from the dropdown and the price is calculated automatically on the server.
- **Persistence Layer (H2 + Spring JDBC):** `OrderRepository` interface implemented by `JdbcOrderRepository` using `JdbcTemplate` and `BeanPropertyRowMapper`.
- **Service Layer:** `OrderService` with business rule validation, allowed status checks (`NEW`, `PENDING`, `PAID`, `SHIPPED`, `DELIVERED`, `CANCELLED`), and custom exceptions (`OrderNotFoundException`, `InvalidOrderException`).
- **Web UI (Customer UI & Admin Panel):** Dark minimalist interface served at `/` allowing customers to select products/place orders and admins to update order statuses or delete orders.
- **API Documentation & DB Console:** Swagger UI (`/swagger-ui/index.html`) and H2 Console (`/h2-console`).

## Build & Run
```bash
mvn spring-boot:run
```
Application runs on `http://localhost:8080`.

- **Web UI (Customer & Admin):** `http://localhost:8080/`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **H2 Console:** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:ordersdb`, `User`: `sa`, `Password`: empty)

## REST Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/orders` | List all orders |
| `GET` | `/api/orders/catalog` | Get available products and fixed prices |
| `GET` | `/api/orders/{id}` | Get order by ID |
| `POST` | `/api/orders` | Create a new order (price resolved automatically) |
| `PUT` | `/api/orders/{id}` | Full update of an order |
| `PATCH` | `/api/orders/{id}/status` | Update only order status |
| `DELETE` | `/api/orders/{id}` | Delete an order |
