# S and E Texas Services Inc — Maintenance Manager API

REST API backend for the S and E Texas Services Inc Maintenance Manager platform. Built with Spring Boot 3, Spring Security (JWT), and PostgreSQL.

## Tech Stack

- **Java 17** + **Spring Boot 3.2**
- **Spring Security** — stateless JWT authentication
- **Spring Data JPA / Hibernate** — ORM
- **PostgreSQL** — database
- **Maven** — build tool
- **BCrypt** — password hashing

## Prerequisites

- Java 17+ (JDK)
- Maven 3.8+
- PostgreSQL 14+

## Database Setup

```bash
# Connect to PostgreSQL
psql -U postgres

# Create the database and user
CREATE DATABASE setservicesinc;
CREATE USER setservicesinc_user WITH PASSWORD 'setservicesinc_pass';
GRANT ALL PRIVILEGES ON DATABASE setservicesinc TO setservicesinc_user;
\c setservicesinc
GRANT ALL ON SCHEMA public TO setservicesinc_user;
\q
```

## Configuration

The default configuration is in `src/main/resources/application.yml`.

For local overrides, create `src/main/resources/application-local.yml` (git-ignored):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/setservicesinc
    username: your_user
    password: your_password

app:
  jwt:
    secret: your-256-bit-secret-key-here-must-be-at-least-32-chars
```

## Build & Run

```bash
# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run

# Or run the jar directly
java -jar target/maintenance-manager-api-0.0.1-SNAPSHOT.jar
```

The server starts on **http://localhost:8080**.

## Multi-Tenancy

The platform supports **company-based multi-tenancy**. Every user and property belongs to a `Company`. Data is isolated by company:

- **ADMIN** users see all properties and work orders within their company only
- **PROPERTY_MANAGER** users see their assigned properties within their company
- **TECH** users see work orders assigned to them within their company
- Users can only assign techs that belong to the same company
- A company must be created before users can register under it

### Setup Flow

1. **Create a company** → `POST /api/companies`
2. **Register the first ADMIN** → `POST /api/auth/register` with `companyId`
3. Register additional users (PROPERTY_MANAGER, TECH) under the same company

## Roles

| Role | Description |
|------|-------------|
| **ADMIN** | Company owner / office — manages system, users, full visibility within their company |
| **PROPERTY_MANAGER** | Client (apartment management) — submits work orders, views their properties |
| **TECH** | Maintenance crew — sees assigned jobs, updates status |

> Tenants have no accounts. Maintenance requests go through the property manager.

## Database Schema

```
Company (id, name, phone, address, city, state, zip, active, created_at)
   ├── User (id, email, password_hash, role, first_name, last_name, phone, company_id, enabled, created_at, updated_at)
   └── Property (id, name, address, city, state, zip, manager_id, company_id, created_at)
            └── Unit (id, property_id, unit_number, created_at)
                  └── WorkOrder (id, submitted_by_id, unit_id, property_id, title, description, category, priority, status, assigned_to_id, created_at, updated_at)
```

## API Endpoints

### Companies
| Method | Path | Description | Access |
|--------|------|-------------|--------|
| GET | `/api/companies` | List all companies | Public |
| GET | `/api/companies/{id}` | Company detail | Public |
| POST | `/api/companies` | Create a company | Public |
| PUT | `/api/companies/{id}` | Update company | ADMIN (own company) |

### Auth
| Method | Path | Description | Access |
|--------|------|-------------|--------|
| POST | `/api/auth/register` | Register (requires `companyId`) | Public |
| POST | `/api/auth/login` | Login, returns JWT | Public |
| GET | `/api/auth/me` | Current user profile | Authenticated |

### Properties
| Method | Path | Description | Access |
|--------|------|-------------|--------|
| GET | `/api/properties` | List properties (ADMIN=company, PM=own) | ADMIN, PROPERTY_MANAGER |
| POST | `/api/properties` | Create property | ADMIN, PROPERTY_MANAGER |
| GET | `/api/properties/{id}` | Property detail w/ units | ADMIN, PROPERTY_MANAGER |
| PUT | `/api/properties/{id}` | Update property | ADMIN, PROPERTY_MANAGER |
| POST | `/api/properties/{id}/units` | Add unit to property | ADMIN, PROPERTY_MANAGER |

### Work Orders
| Method | Path | Description | Access |
|--------|------|-------------|--------|
| GET | `/api/work-orders` | List (ADMIN=company, PM=own, TECH=assigned) | Authenticated |
| POST | `/api/work-orders` | Submit work order | ADMIN, PROPERTY_MANAGER |
| GET | `/api/work-orders/{id}` | Work order detail | Authenticated |
| PATCH | `/api/work-orders/{id}` | Update status / assign tech | ADMIN, PROPERTY_MANAGER |

### Users
| Method | Path | Description | Access |
|--------|------|-------------|--------|
| GET | `/api/users?role=TECH` | List users by role (company-scoped) | ADMIN |

## Frontend

The React frontend is at: https://github.com/jason0960/maintenance-manager-ui

CORS is configured to allow requests from:
- `http://localhost:5173` (Vite dev server)
- `https://jason0960.github.io`
