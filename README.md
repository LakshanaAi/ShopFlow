# ShopFlow — E-commerce & Inventory Management
### Spring Boot 3 · Thymeleaf · MySQL · JPA

---

## Quick Start

### 1. Database Setup

```sql
-- Run schema.sql in MySQL Workbench or CLI
mysql -u root -p < src/main/resources/schema.sql
```

### 2. Configure Database Credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD_HERE
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Open: **http://localhost:8080**

---

## User Flow

```
/products  →  Add to Cart  →  /cart  →  /checkout  →  /payment  →  /success
                                                              ↓
                                                   /orders  |  /payments
```

| Step | URL | Description |
|------|-----|-------------|
| Browse | `/products` | View all products with stock status |
| Cart | `/cart` | Manage cart items, see totals |
| Checkout | `/checkout` | Enter name & phone |
| Place Order | POST `/checkout/place-order` | Saves customer, order, items; reduces stock |
| Payment | `/payment` | Review order total before paying |
| Confirm | POST `/payment/confirm` | Creates payment record |
| Success | `/success` | Shows payment confirmation |
| History | `/orders` | All placed orders |
| History | `/payments` | All completed payments with customer detail |

---

## Project Structure

```
src/main/java/com/store/
├── EcommerceApplication.java
├── entity/
│   ├── Product.java
│   ├── Customer.java
│   ├── Orders.java
│   ├── OrderItem.java
│   ├── Payment.java
│   └── CartItem.java          ← session DTO (not a DB entity)
├── repository/
│   ├── ProductRepository.java
│   ├── CustomerRepository.java
│   ├── OrdersRepository.java
│   ├── OrderItemRepository.java
│   └── PaymentRepository.java
├── service/
│   ├── ProductService.java
│   └── OrderService.java      ← core business logic + @Transactional
└── controller/
    ├── ProductController.java  ← products, cart (add/remove/clear)
    └── OrderController.java    ← checkout, payment, history

src/main/resources/
├── application.properties
├── schema.sql
└── templates/
    ├── products.html
    ├── cart.html
    ├── checkout.html
    ├── payment.html
    ├── success.html
    ├── orders.html
    └── payments.html
```

---

## Key Design Decisions

### Order Flow (OrderService.placeOrder)
1. **Validate stock** for ALL items before writing anything
2. Save `Customer` (auto-increment ID from DB)
3. Save `Orders` with `total_amount = 0.0` initially
4. For each cart item: create `OrderItem`, reduce `product.stock_qty`
5. Update `orders.total_amount` with the real sum
6. Store `order_id` in session → redirect to `/payment`

### Cart
- Stored in `HttpSession` as `List<CartItem>`
- `CartItem` is a plain serializable Java class (NOT a DB entity)
- Cart is cleared only after a successful order placement

### Payment
- NOT automatic — user must click "Confirm & Pay"
- `Payment` record is created only when user confirms
- Amount comes from the saved `order.total_amount` (no re-calculation)

### Stock Management
- Stock is reduced atomically inside `@Transactional` method
- Pre-validated before any DB write to avoid partial updates

---

## Future Extension: Multi-Vendor

To add vendor/multi-vendor support later without breaking this schema:

```sql
-- Add vendor table
CREATE TABLE vendor (
    vendor_id   BIGINT       NOT NULL AUTO_INCREMENT,
    vendor_name VARCHAR(255) NOT NULL,
    email       VARCHAR(255),
    phone       VARCHAR(20),
    PRIMARY KEY (vendor_id)
);

-- Link products to vendors
ALTER TABLE product ADD COLUMN vendor_id BIGINT;
ALTER TABLE product ADD CONSTRAINT fk_product_vendor
    FOREIGN KEY (vendor_id) REFERENCES vendor (vendor_id);
```

Then add `VendorController` with `/vendor/login` and `/vendor/products`.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2, Spring Data JPA |
| Frontend | Thymeleaf, HTML5, CSS3 (no external CSS framework) |
| Database | MySQL 8+ |
| Build | Maven |
| Java | 17+ |
