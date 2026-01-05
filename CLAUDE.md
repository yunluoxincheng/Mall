# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

<!-- OPENSPEC:START -->
# OpenSpec Instructions

These instructions are for AI assistants working in this project.

Always open `@/openspec/AGENTS.md` when the request:
- Mentions planning or proposals (words like proposal, spec, change, plan)
- Introduces new capabilities, breaking changes, architecture shifts, or big performance/security work
- Sounds ambiguous and you need the authoritative spec before coding

Use `@/openspec/AGENTS.md` to learn:
- How to create and apply change proposals
- Spec format and conventions
- Project structure and guidelines

Keep this managed block so 'openspec update' can refresh the instructions.

<!-- OPENSPEC:END -->

## Development Commands

### Backend (Spring Boot + Maven)
```bash
cd mall-backend

# Run the application (default port: 8080)
mvn spring-boot:run

# Build the project
mvn clean package

# Run tests
mvn test

# Run specific test
mvn test -Dtest=ClassName#methodName
```

### Frontend (Vue 3 + Vite)
```bash
cd mall-frontend

# Install dependencies
npm install

# Development server (http://127.0.0.1:5173)
npm run dev

# Production build
npm run build

# Preview production build
npm run preview
```

## Architecture Overview

### Project Structure
```
Mall/
├── mall-backend/           # Spring Boot backend (port 8080)
│   └── src/main/java/org/ruikun/
│       ├── controller/     # REST API endpoints
│       ├── service/        # Business logic layer
│       ├── mapper/         # MyBatis Plus data access
│       ├── entity/         # Database entities
│       ├── dto/            # Request data transfer objects
│       ├── vo/             # Response view objects
│       ├── common/         # Shared utilities (Result, PageRequest, etc.)
│       ├── security/       # JWT authentication filter, security config
│       └── config/         # Spring configuration
└── mall-frontend/          # Vue 3 frontend (dev port 5173)
    └── src/
        ├── pages/          # Page components (including pages/admin/)
        ├── components/     # Reusable components
        ├── api/            # API client functions (manager.js)
        ├── router/         # Vue Router configuration
        └── axios.js        # Axios instance with JWT interceptor
```

### Backend Architecture

**Three-Layer Pattern:**
1. **Controller** (`@RestController`) - Handles HTTP requests, validates DTOs, extracts `userId` from request attribute set by JWT filter
2. **Service** (`@Service`) - Business logic, transaction management
3. **Mapper** (MyBatis Plus) - Database operations

**Authentication Flow:**
- JWT-based stateless authentication via `JwtAuthenticationFilter`
- Filter extracts userId from JWT token and sets as request attribute
- Controllers access authenticated userId via `request.getAttribute("userId")`
- Frontend stores token in `admin_token` cookie; axios interceptor adds `Authorization: Bearer <token>` header

**API Response Format:**
All endpoints return `Result<T>` with fields: `success`, `code`, `message`, `timestamp`, `traceId`, `data`, `errors`

**Security Rules** (`SecurityConfig.java`):
- `/api/user/login`, `/api/user/register` - Permit all
- `/api/product/**`, `/api/category/**` - Permit all
- `/api/dev/**` - Development tools, permit all
- `/api/admin/**` - Requires ADMIN role
- All other `/api/**` - Require authentication

### Frontend Architecture

**Routing:**
- Hash mode (`createWebHashHistory`)
- Admin routes (`/admin/*`) require `admin_token` cookie; redirect to `/login` if missing
- Route meta defines page titles

**API Client** (`src/axios.js`):
- Base URL: `/api` (proxied to `http://localhost:8080` in dev)
- Request interceptor: Adds `Authorization` header from `admin_token` cookie
- Response interceptor: Handles 401 by clearing cookies and redirecting to `#/login`

**API Functions** (`src/api/manager.js`):
- All API calls use relative paths (e.g., `/user/login`, `/cart/list`)
- Organized by domain: user, cart, order, member, points, coupon

## Key Conventions

### Backend Naming
- Entities: Singular nouns (`User`, `Product`, `Cart`)
- DTOs: Action + DTO (`UserLoginDTO`, `CartAddDTO`)
- VOs: Entity + VO (`UserVO`, `ProductVO`)
- Mappers: Entity + Mapper (`UserMapper`, `ProductMapper`)
- Services: I + Entity + Service (`IUserService`)
- Controllers: Entity + Controller (`UserController`)

### Database
- Logical delete via `deleted` field (0=active, 1=deleted)
- Auto-filled fields: `createTime`, `updateTime`, `deleted`
- MyBatis Plus handles camelCase conversion from snake_case DB columns

### Frontend
- Pages in `src/pages/` - admin pages in `src/pages/admin/`
- Components in `src/components/`
- Route paths use kebab-case, components use PascalCase

## Development Guidelines

### API Documentation
**IMPORTANT**: Whenever you create a new Controller or add new API endpoints, you MUST update the API documentation at `mall-backend/docs/API.md`.

The API documentation should include:
- Endpoint path and HTTP method
- Required permissions (e.g.,管理员/公开/需要登录)
- Request parameters (path, query, body)
- Request/response examples with JSON
- Field descriptions and types

API documentation format follows the existing structure in `API.md`.
