# 🥤 DrinkMart — Cold Drinks & Snacks Store Management System

A production-grade full-stack application for managing a cold drinks and snacks store. Built with **Spring Boot 3**, **MySQL**, **JWT Authentication**, and a premium **HTML/CSS/JS** frontend.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Database Schema](#-database-schema)
- [Docker Deployment](#-docker-deployment)
- [Screenshots](#-screenshots)
- [Contact](#-contact)

---

## ✨ Features

### User Features
- 🔍 View, search & filter products
- 📂 Browse products by category
- 🏷️ View offers and discounts
- ⭐ View product ratings & reviews
- 📱 Fully responsive mobile-first UI

### Admin Features
- 🔐 Admin login with JWT authentication
- 📦 Full product CRUD (add, edit, delete)
- 🖼️ Upload & manage product images
- 📊 Dashboard with real-time analytics
- 📉 Low stock & out-of-stock alerts
- 💰 Update product prices & discounts
- 🗂️ Manage product categories
- 📈 Category-wise statistics

### Important Notes
- ❌ No cart functionality
- ❌ No checkout or payment system
- ❌ No order placement
- ✅ View-only product showcase for users
- ✅ Full management capabilities for admin

---

## 🛠️ Tech Stack

### Backend
| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot 3.3.5 | Application Framework |
| Spring Security | Authentication & Authorization |
| JWT (JJWT 0.12.6) | Token-based Authentication |
| Spring Data JPA | Data Access Layer |
| Hibernate | ORM Framework |
| MySQL 8.0 | Database |
| Lombok | Boilerplate Reduction |
| Maven | Build Tool |
| SpringDoc OpenAPI | Swagger Documentation |
| Bean Validation | Input Validation |
| SLF4J + Logback | Logging |
| Docker | Containerization |

### Frontend
| Technology | Purpose |
|---|---|
| HTML5 | Structure |
| CSS3 (Vanilla) | Styling & Animations |
| JavaScript (ES6+) | Interactivity |
| Font Awesome 6 | Icons |
| Google Fonts | Typography (Inter, Outfit) |

---

## 🏗️ Architecture

Clean layered architecture following SOLID principles:

```
┌─────────────────────────────────────────┐
│              Controller Layer           │ ← REST APIs
├─────────────────────────────────────────┤
│               Service Layer             │ ← Business Logic
├─────────────────────────────────────────┤
│             Repository Layer            │ ← Data Access (JPA)
├─────────────────────────────────────────┤
│               Entity Layer              │ ← Domain Models
├─────────────────────────────────────────┤
│                 MySQL                   │ ← Persistence
└─────────────────────────────────────────┘

Cross-cutting: Security (JWT) │ Exception Handling │ DTOs │ Mappers
```

---

## 📁 Project Structure

```
F:\Project\shop\
│
├── backend/                              # Spring Boot Application
│   ├── pom.xml                           # Maven dependencies
│   ├── Dockerfile                        # Docker build file
│   └── src/main/
│       ├── java/com/drinkmart/
│       │   ├── DrinkMartApplication.java # Entry point
│       │   ├── controller/               # REST Controllers
│       │   │   ├── AuthController.java
│       │   │   ├── ProductController.java
│       │   │   ├── CategoryController.java
│       │   │   ├── ReviewController.java
│       │   │   └── AdminController.java
│       │   ├── service/                  # Business Logic
│       │   │   ├── AuthService.java
│       │   │   ├── ProductService.java
│       │   │   ├── CategoryService.java
│       │   │   ├── StockService.java
│       │   │   ├── ReviewService.java
│       │   │   ├── ImageService.java
│       │   │   └── DashboardService.java
│       │   ├── repository/               # JPA Repositories
│       │   ├── entity/                   # JPA Entities
│       │   │   ├── User.java
│       │   │   ├── Role.java
│       │   │   ├── Category.java
│       │   │   ├── Product.java
│       │   │   ├── ProductImage.java
│       │   │   ├── StockManagement.java
│       │   │   └── Review.java
│       │   ├── dto/                      # Data Transfer Objects
│       │   ├── security/                 # JWT + Spring Security
│       │   │   ├── JwtTokenProvider.java
│       │   │   ├── JwtAuthenticationFilter.java
│       │   │   ├── JwtAuthenticationEntryPoint.java
│       │   │   └── CustomUserDetailsService.java
│       │   ├── config/                   # Configuration
│       │   │   ├── SecurityConfig.java
│       │   │   ├── SwaggerConfig.java
│       │   │   └── DataSeeder.java
│       │   ├── exception/                # Global Exception Handling
│       │   └── mapper/                   # Entity-DTO Mappers
│       └── resources/
│           └── application.yml           # App configuration
│
├── frontend/                             # Static Frontend
│   ├── index.html                        # Home Page
│   ├── products.html                     # Product Listing
│   ├── product-detail.html               # Product Details
│   ├── login.html                        # User Login
│   ├── register.html                     # User Registration
│   ├── admin-login.html                  # Admin Login
│   ├── admin.html                        # Admin Dashboard
│   ├── about.html                        # About Us
│   ├── contact.html                      # Contact Us
│   ├── css/
│   │   ├── design-system.css             # Design tokens & utilities
│   │   ├── header.css                    # Navigation styles
│   │   ├── home.css                      # Home page styles
│   │   ├── pages.css                     # Inner page styles
│   │   └── footer.css                    # Footer styles
│   └── js/
│       └── app.js                        # App logic & API client
│
├── database/
│   └── schema.sql                        # MySQL schema + seed data
│
├── docker-compose.yml                    # Docker orchestration
└── README.md                             # This file
```

---

## 🚀 Getting Started

### Prerequisites
- Java 21 (JDK)
- MySQL 8.0
- Maven 3.9+
- IntelliJ IDEA (recommended)

### Step 1: Create MySQL Database
```sql
CREATE DATABASE drinkmart_db;
```

### Step 2: Configure Database
Edit `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    username: root         # Your MySQL username
    password: root         # Your MySQL password
```

### Step 3: Run the Backend

**Option A — IntelliJ IDEA:**
1. Open `backend/` folder in IntelliJ
2. Wait for Maven to resolve dependencies
3. Run `DrinkMartApplication.java` → Click ▶ on `main()`

**Option B — Command Line:**
```bash
cd backend
mvn spring-boot:run
```

### Step 4: Verify
- API: http://localhost:8080/api/categories
- Swagger: http://localhost:8080/api/swagger-ui.html

### Step 5: Open Frontend
Open `frontend/index.html` in any web browser.

### Default Credentials
| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |

---

## 📡 API Documentation

**Base URL:** `http://localhost:8080/api`

**Swagger UI:** http://localhost:8080/api/swagger-ui.html

### 🔓 Authentication APIs

#### Register User
```
POST /auth/register
```
```json
{
  "username": "john",
  "email": "john@example.com",
  "password": "password123"
}
```
**Response (201):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOi...",
    "type": "Bearer",
    "username": "john",
    "email": "john@example.com",
    "roles": ["ROLE_USER"]
  }
}
```

#### Login
```
POST /auth/login
```
```json
{
  "username": "admin",
  "password": "admin123"
}
```
**Response (200):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOi...",
    "type": "Bearer",
    "username": "admin",
    "email": "admin@drinkmart.com",
    "roles": ["ROLE_ADMIN"]
  }
}
```

---

### 📦 Product APIs (Public — No Auth Required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/products` | Get all products (paginated) |
| `GET` | `/products/{id}` | Get product by ID |
| `GET` | `/products/category/{categoryId}` | Filter by category |
| `GET` | `/products/search?keyword=cola` | Search products |
| `GET` | `/products/offers` | Products with discounts |
| `GET` | `/products/top-rated` | Top 10 rated products |
| `GET` | `/products/brand/{brand}` | Filter by brand |
| `GET` | `/products/search/category/{id}?keyword=x` | Search within category |

#### Pagination & Sorting Parameters
| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | `0` | Page number (0-indexed) |
| `size` | `12` | Items per page |
| `sortBy` | `createdAt` | Sort field |
| `sortDir` | `desc` | Sort direction (`asc`/`desc`) |

**Example:** `GET /products?page=0&size=10&sortBy=price&sortDir=asc`

---

### 🗂️ Category APIs (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/categories` | Get all categories |
| `GET` | `/categories/{id}` | Get category by ID |

**Response:**
```json
{
  "success": true,
  "data": [
    { "id": 1, "categoryName": "Cold Drinks", "description": "...", "productCount": 120 },
    { "id": 2, "categoryName": "Pan", "description": "...", "productCount": 45 }
  ]
}
```

---

### ⭐ Review APIs

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/reviews/product/{productId}` | No | Get reviews for product |
| `POST` | `/reviews/product/{productId}` | Yes | Add a review |

**Add Review:**
```json
{
  "username": "rahul",
  "rating": 4.5,
  "comment": "Great product!"
}
```

---

### 🛡️ Admin APIs (Requires JWT + ROLE_ADMIN)

> **Authorization Header:** `Bearer <jwt-token>`

#### Dashboard
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/admin/dashboard` | Analytics overview |

**Response:**
```json
{
  "data": {
    "totalProducts": 248,
    "totalCategories": 6,
    "totalUsers": 1580,
    "lowStockProductCount": 12,
    "outOfStockProductCount": 3,
    "categoryWiseProductCount": { "Cold Drinks": 120, "Snacks": 90 },
    "categoryWiseStockCount": { "Cold Drinks": 5400, "Snacks": 3200 }
  }
}
```

#### Product Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/admin/products` | Add product |
| `PUT` | `/admin/products/{id}` | Update product |
| `DELETE` | `/admin/products/{id}` | Delete product |
| `PATCH` | `/admin/products/{id}/price` | Update price |
| `GET` | `/admin/products/low-stock?threshold=10` | Low stock products |
| `GET` | `/admin/products/recently-updated` | Recently updated |

**Add Product:**
```json
{
  "productName": "Coca-Cola Classic",
  "brand": "Coca-Cola",
  "description": "The classic taste",
  "categoryId": 1,
  "price": 40.00,
  "stock": 150,
  "flavor": "Original",
  "volume": "500ml",
  "rating": 4.5,
  "discountPercentage": 10.0
}
```

**Update Price:**
```json
{
  "price": 45.00,
  "discountPercentage": 15.0
}
```

#### Category Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/admin/categories` | Create category |
| `PUT` | `/admin/categories/{id}` | Update category |
| `DELETE` | `/admin/categories/{id}` | Delete category |

#### Stock Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/admin/stock` | All stock records |
| `GET` | `/admin/stock/{productId}` | Stock by product |
| `PUT` | `/admin/stock/{productId}` | Update stock |
| `GET` | `/admin/stock/low` | Low stock alerts |
| `GET` | `/admin/stock/out-of-stock` | Out of stock items |

**Update Stock:**
```json
{
  "availableStock": 200,
  "lowStockThreshold": 15
}
```

#### Image Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/admin/products/{id}/image` | Upload primary image (multipart) |
| `POST` | `/admin/products/{id}/images` | Upload gallery images (multipart) |
| `DELETE` | `/admin/images/{imageId}` | Delete image |

#### Review Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| `DELETE` | `/admin/reviews/{reviewId}` | Delete a review |

---

## 🗃️ Database Schema

### Entity Relationship

```
users ──┐
        ├──< user_roles >──┤
roles ──┘                   │
                            │
categories ──< products ──┬──< product_images
                          ├──── stock_management
                          └──< reviews
```

### Tables

| Table | Key Columns |
|-------|-------------|
| `users` | id, username, email, password, created_at |
| `roles` | id, role_name |
| `user_roles` | user_id, role_id |
| `categories` | id, category_name, description |
| `products` | id, product_name, brand, description, category_id, price, stock, flavor, volume, image_url, rating, discount_percentage |
| `product_images` | id, product_id, image_url |
| `stock_management` | id, product_id, available_stock, low_stock_threshold |
| `reviews` | id, product_id, username, rating, comment |

### Default Categories
- Cold Drinks, Pan, Chocolate, Biscuits, Dairy Products, Snacks

---

## 🐳 Docker Deployment

### Run with Docker Compose
```bash
cd F:\Project\shop
docker-compose up -d
```

This starts:
- **MySQL 8.0** on port `3306`
- **Spring Boot API** on port `8080`

### Stop
```bash
docker-compose down
```

### Rebuild
```bash
docker-compose up -d --build
```

---

## 🔐 Security

- **JWT Token** — 24-hour expiry, sent via `Authorization: Bearer <token>` header
- **BCrypt** — Password hashing
- **Role-based access** — `ROLE_USER` (view only) and `ROLE_ADMIN` (full access)
- **Public endpoints** — All `GET /products`, `GET /categories`, `GET /reviews`, Swagger
- **Protected endpoints** — All `/admin/**` routes require `ROLE_ADMIN`
- **Custom 401/403** — JSON error responses (not default HTML)

---

## 🌐 Frontend Pages

| Page | File | Description |
|------|------|-------------|
| Home | `index.html` | Hero, categories, trending, offers, testimonials |
| Products | `products.html` | Product listing with filters & sorting |
| Product Detail | `product-detail.html` | Single product view |
| Login | `login.html` | User login |
| Register | `register.html` | User registration |
| Admin Login | `admin-login.html` | Admin authentication |
| Admin Dashboard | `admin.html` | Stats, product table, stock alerts |
| About Us | `about.html` | Company info |
| Contact Us | `contact.html` | Contact form & details |

---

## 📞 Contact

**DrinkMart Store**
123 Green Valley Road, Sector 45, Noida
Uttar Pradesh - 201301, India

📞 +91 98765 43210
📧 support@drinkmart.com

---

## 📄 License

This project is licensed under the MIT License.

---

> Built with ❤️ using Spring Boot & Vanilla JS
