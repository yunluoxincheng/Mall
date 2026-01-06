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

**Spec Writing Requirements**:
- Every requirement description MUST include either `SHALL` or `MUST` keywords
- This ensures clear, unambiguous specification language
- Example: "The system SHALL validate user input before processing"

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

### API Concurrency Limit

**IMPORTANT**: The project has an API concurrency limit of **5 requests**.

When making multiple independent API calls or tool invocations:
- Maximum 5 concurrent requests in a single message
- If more than 5 operations are needed, split them across multiple messages
- This applies to all external API calls, file operations, and tool usage

This limit ensures stable API usage and prevents rate limiting issues.

### Database Migrations (Flyway)

**IMPORTANT**: This project uses Flyway for database migration management. All database schema changes MUST be done through Flyway migration scripts.

**Migration Script Location**: `mall-backend/src/main/resources/db/migration/`

**Naming Convention**:
- Format: `V{version}__{description}.sql`
- Version must be incremental: `V1`, `V2`, `V3`...
- Description uses underscores: `Create_initial_tables`, `Add_coupon_tables`
- Example: `V9__Add_user_preferences.sql`

**Critical Rules**:

1. **NO DELIMITER Commands**
   - Flyway uses `;` as statement separator
   - NEVER use `DELIMITER //` to change separator
   - DO NOT create stored procedures, triggers, or functions that require DELIMITER

2. **Scripts MUST be Idempotent**
   - Each script should be safely repeatable
   - Use `CREATE TABLE IF NOT EXISTS`
   - Check column/index existence before adding
   - Use prepared statements for conditional execution

3. **Idempotent Operation Templates**:

   **Add Column**:
   ```sql
   SET @sql = CONCAT('ALTER TABLE `table_name` ADD COLUMN `column_name` INT COMMENT ''description''');
   SET @check = (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema = DATABASE()
                   AND table_name = 'table_name'
                   AND column_name = 'column_name');
   SET @sql = IF(@check = 0, @sql, 'SELECT ''Column already exists'' AS message');
   PREPARE stmt FROM @sql;
   EXECUTE stmt;
   DEALLOCATE PREPARE stmt;
   ```

   **Add Index**:
   ```sql
   SET @sql = 'ALTER TABLE `table_name` ADD INDEX idx_name (`column`)';
   SET @check = (SELECT COUNT(*) FROM information_schema.statistics
                 WHERE table_schema = DATABASE()
                   AND table_name = 'table_name'
                   AND index_name = 'idx_name');
   SET @sql = IF(@check = 0, @sql, 'SELECT ''Index already exists'' AS message');
   PREPARE stmt FROM @sql;
   EXECUTE stmt;
   DEALLOCATE PREPARE stmt;
   ```

**Best Practices**:
- Each migration script should do one thing
- Keep scripts simple and clear
- Add comments explaining the change purpose
- Avoid stored procedures, triggers, functions
- Test migrations on a clean database before committing

**Flyway Configuration**:
- Enabled in `application.yml` under `spring.flyway`
- Auto-migration on application startup
- History tracked in `flyway_schema_history` table
- Baseline enabled for existing databases

### API Documentation
**IMPORTANT**: Whenever you create a new Controller or add new API endpoints, you MUST update the API documentation at `mall-backend/docs/API.md`.

The API documentation should include:
- Endpoint path and HTTP method
- Required permissions (e.g.,管理员/公开/需要登录)
- Request parameters (path, query, body)
- Request/response examples with JSON
- Field descriptions and types

API documentation format follows the existing structure in `API.md`.
