# ShopVerse — E-Commerce Platform

A production-ready, full-stack e-commerce application built with **Spring Boot** (Java 17) + **React.js** + **Tailwind CSS** + **MySQL** + **Redis**.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA |
| Frontend | React 18, Vite, Tailwind CSS v4, Zustand, React Router |
| Database | MySQL 8.0, Flyway migrations |
| Cache | Redis 7 |
| Payments | Stripe API |
| Images | Cloudinary |
| Email | JavaMail (Mailtrap for dev) |
| PDF | OpenPDF |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| CI/CD | GitHub Actions, Docker |

## Features

- **Authentication**: JWT access/refresh tokens, Google OAuth2, email verification, password reset, brute-force protection
- **Product Catalog**: CRUD with soft delete, variants (size/color/SKU), category hierarchy, multi-image upload (Cloudinary)
- **Shopping Cart**: Persistent DB cart, guest localStorage cart with merge on login
- **Checkout**: Coupon codes (% or fixed), GST 18% tax, free shipping over ₹999, address management
- **Orders**: Atomic stock reservation, status workflow (PLACED→CONFIRMED→SHIPPED→DELIVERED), email notifications, invoice PDF
- **Payments**: Stripe PaymentIntent, HMAC-SHA256 webhook verification, refund API
- **Reviews**: 1-5 star ratings, one per product per user, post-delivery only
- **Search**: Full-text search, filters (category, price, rating, in-stock), sort, pagination
- **Admin Dashboard**: Revenue charts, orders today, low-stock alerts, manage products/orders/coupons, CSV export
- **Security**: BCrypt (cost 12), rate limiting (Redis), CORS whitelist, HSTS, file upload validation, auth event logging

## Local Setup

### Prerequisites
- Java 17+, Maven 3.8+, Node.js 20+, Docker & Docker Compose

### Quick Start with Docker

```bash
cp .env.example .env    # Fill in your keys
docker-compose up -d    # Starts MySQL, Redis, backend, frontend
```

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- Default admin: `admin@ecommerce.com` / `Admin@123`

### Manual Setup

**Backend:**
```bash
cd backend
# Ensure MySQL and Redis are running
mvn clean install
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

## Environment Variables

| Variable | Description |
|----------|------------|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | Redis connection |
| `JWT_SECRET` | JWT signing key (min 32 chars) |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP (Mailtrap for dev) |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google OAuth2 |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | Image storage |
| `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET` | Stripe payments |
| `CORS_ORIGINS` | Allowed frontend origins |
| `FRONTEND_URL` | Frontend URL for email links |
| `VITE_API_BASE_URL` | Backend API base URL for frontend |
| `VITE_STRIPE_PUBLISHABLE_KEY` | Stripe publishable key |

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login with email/password |
| POST | `/api/auth/refresh` | Refresh JWT token |
| POST | `/api/auth/logout` | Logout (clear refresh token) |
| GET | `/api/auth/verify-email?token=` | Verify email |
| POST | `/api/auth/forgot-password` | Request password reset |
| POST | `/api/auth/reset-password` | Reset password |
| GET | `/api/auth/me` | Get current user |

### Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List products (search, filter, sort, paginate) |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/slug/{slug}` | Get product by slug |
| POST | `/api/products` | Create product (SELLER/ADMIN) |
| PUT | `/api/products/{id}` | Update product |
| POST | `/api/products/{id}/images` | Upload images |
| DELETE | `/api/products/{id}` | Soft delete product |

### Cart
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart` | Get cart |
| POST | `/api/cart/items` | Add item |
| PUT | `/api/cart/items/{id}` | Update quantity |
| DELETE | `/api/cart/items/{id}` | Remove item |
| POST | `/api/cart/merge` | Merge guest cart |

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Place order |
| GET | `/api/orders` | My orders |
| GET | `/api/orders/{id}` | Order details |
| POST | `/api/orders/{id}/pay` | Create payment intent |
| GET | `/api/orders/{id}/invoice` | Download invoice PDF |
| PUT | `/api/orders/{id}/cancel` | Cancel order |

### Admin
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/dashboard` | Dashboard stats |
| GET | `/api/admin/sales-report` | Sales report |
| GET | `/api/admin/orders` | All orders |
| PUT | `/api/admin/orders/{id}/status` | Update order status |
| GET/POST/DELETE | `/api/admin/coupons` | Coupon CRUD |
| GET | `/api/admin/export/orders` | Export orders CSV |
| GET | `/api/admin/export/products` | Export products CSV |

### Other
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| POST | `/api/stripe/webhook` | Stripe webhook |
| GET | `/api/categories` | Root categories |
| GET/POST | `/api/addresses` | Address CRUD |
| GET/POST | `/api/reviews` | Reviews |

## Deployment

### Docker
```bash
docker-compose -f docker-compose.yml up -d
```

### Production
- Backend: Deploy to Railway / Render / AWS EC2
- Frontend: Deploy to Vercel / Netlify
- Database: Managed MySQL (PlanetScale, AWS RDS)
- Redis: Managed Redis (Upstash, AWS ElastiCache)

## License
MIT
