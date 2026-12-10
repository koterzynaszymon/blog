# Blog Platform

A full-stack blog application: a **Spring Boot REST API** with JWT authentication and a **React** single-page frontend.
Users can write posts (drafts and published), organise them with categories and tags, comment, like, and follow other authors. Admins manage categories, tags and users. (Project for university)

![Home page](docs/screenshot-home.png)

## Tech stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Security) |
| Auth | Stateless JWT (jjwt, HS256), role-based access (`USER` / `ADMIN`) |
| Database | PostgreSQL (Docker Compose), Adminer as DB UI |
| Mapping | MapStruct, Lombok |
| Tests | JUnit 5, Mockito, Spring `MockMvc`, H2 (in-memory, tests only) |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, NextUI, Axios, React Router |

## Features

- Registration and login, JWT bearer tokens
- Posts with `DRAFT` / `PUBLISHED` status, automatic reading-time estimate, pagination, filtering by category and tag
- Categories and tags (create / rename / delete restricted to admins)
- Comments (edit/delete own comments, admins can delete any)
- Likes and follows (idempotent endpoints)
- Ownership rules: only the author can edit a post; only the author or an admin can delete it
- Admin panel for user management
- Consistent JSON error responses (`400` validation with field errors, `401`, `404`, `409`)

## Getting started

### Prerequisites

- JDK 21
- Docker (with Docker Compose)
- Node.js 18+ (for the frontend)

### 1. Configure secrets

Secrets are **not** stored in the repository. Create your local `.env` from the template:

```bash
cp .env.example .env        # Windows (cmd): copy .env.example .env
```

Then edit `.env` and set your own values:

| Variable | Purpose |
|----------|---------|
| `POSTGRES_PASSWORD` | Password of the Postgres container (also used by the app to connect) |
| `JWT_SECRET` | Key used to sign JWTs, at least 32 characters (`openssl rand -base64 48`) |

`.env` is git-ignored. It is read by Docker Compose and, through `spring.config.import`, by Spring Boot - so there is a single source of truth.

### 2. Start the database

```bash
docker compose up -d
```

PostgreSQL listens on `localhost:5433`, Adminer (DB UI) on http://localhost:8888
(System: PostgreSQL, Server: `db`, Username: `postgres`, Password: from `.env`, Database: `postgres`).

> Changing `POSTGRES_PASSWORD` after the database was first created has no effect on the existing data.
> Reset the dev database with `docker compose down -v && docker compose up -d`.

### 3. Start the backend

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

The API is available at http://localhost:8080/api/v1. Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`).

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 (the dev server proxies `/api` to the backend on port 8080).

### Creating an admin

Every registered user gets the `USER` role. To promote one to admin, run in Adminer (or `psql`):

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

## Running the tests

```bash
./mvnw test
```

No external services are needed - integration tests use an in-memory H2 database.

| Type | What is covered |
|------|-----------------|
| Unit tests (JUnit 5 + Mockito) | `PostServiceImpl` (reading time, ownership rules, filtering), `CategoryServiceImpl`, `CommentServiceImpl`, `FollowServiceImpl`, `AuthenticationServiceImpl` (JWT round-trip, registration) |
| Integration tests (`@SpringBootTest` + `MockMvc`) | `AuthController` (register / login / bad credentials), `CategoryController` (role-based access, validation, duplicates), `PostController` (create / read / drafts / edit permissions) |

The integration tests run against the real Spring Security filter chain with real JWTs, and each test is rolled back.

## API overview

All endpoints are under `/api/v1`.

| Area | Endpoints | Access |
|------|-----------|--------|
| Auth | `POST /auth/register`, `POST /auth/login` | public |
| Posts | `GET /posts`, `GET /posts/{id}` | public |
| | `GET /posts/drafts`, `POST /posts`, `PUT /posts/{id}`, `DELETE /posts/{id}` | authenticated (author / admin) |
| Categories, tags | `GET /categories`, `GET /tags` | public |
| | `POST` / `PUT` / `DELETE` | admin |
| Comments | `GET /posts/{postId}/comments` | public |
| | create / update / delete | authenticated |
| Likes | `GET /posts/{postId}/likes` | public |
| | `POST` / `DELETE /posts/{postId}/likes` | authenticated |
| Follows | `/follows/**` | authenticated (follower lists and profiles are public) |
| Users | `GET` / `PUT /users/me` | authenticated |
| | `/users/**` | admin |

## Project structure

```
.
├── src/main/java/com/boom/blog
│   ├── config/         # Spring Security configuration
│   ├── controllers/    # REST controllers + global error handling
│   ├── services/       # Business logic (interfaces + impl)
│   ├── repositories/   # Spring Data JPA repositories
│   ├── domain/         # Entities, DTOs, enums
│   ├── mappers/        # MapStruct mappers
│   └── security/       # JWT filter, UserDetails
├── src/test/java       # Unit and integration tests
├── frontend/           # React + Vite SPA
├── docker-compose.yml  # PostgreSQL + Adminer
└── .env.example        # Template for local secrets
```

## What comes from a template

Being upfront about what is mine and what is not:

- **Backend (`src/`) - written by me.** The REST API, security configuration, JWT handling, persistence layer, business rules and tests.
- **Frontend (`frontend/`) - based on a frontend template.** I did not design the UI from scratch. The `frontend/` directory started from a React + TypeScript + Vite + Tailwind/NextUI template (the project scaffolding, build/lint configuration and the general layout and visual style come from it). I then adapted it to this API: wiring pages to the backend endpoints (`apiService.ts`, authentication context, login/registration, posts, categories, tags, drafts, profile and admin pages) and modifying components so that every backend feature is usable from the UI.
- `frontend/README.md` is the stock Vite README that came with the template.

The focus of this project is the backend; the frontend exists so the API can be used and demonstrated end to end.

## Security notes

- Secrets (`POSTGRES_PASSWORD`, `JWT_SECRET`) are read from `.env` / environment variables and are never committed.
- Passwords are hashed with Spring Security's `DelegatingPasswordEncoder` (bcrypt by default).
- Docker ports are bound to `127.0.0.1` only.
