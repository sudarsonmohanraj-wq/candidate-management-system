# Candidate Management System

Candidate management app with a Spring Boot REST API and a React frontend.

## Requirements

- Java 17 or newer
- Node.js 20.19 or newer

## How to Run It Locally

### Start everything together (recommended)

Install and start Docker Desktop, then run this from the `Candidate` directory:

```powershell
docker compose up --build
```

This starts PostgreSQL and a Spring Boot application that serves both the
React app and its API. Open `http://localhost:8080`. PostgreSQL remains
available on port `5432`.
The PostgreSQL data is kept in a Docker volume when the containers stop. This
version uses a fresh volume and database; data in the previous Docker volume is
not migrated. Press `Ctrl+C` to stop the services, then use `docker compose down`
to remove them.

The Compose setup uses the development-only database password
`candidate_dev_password`. To override it in PowerShell before starting:

```powershell
$env:DB_PASSWORD = "your-local-password"
docker compose up --build
```
The JWT signing key also has a development-only default. Set `JWT_SECRET` to a
unique secret of at least 32 characters before deploying outside local
development.

### Run services individually for frontend development

Start PostgreSQL:

```powershell
docker compose up -d db
```

Start Spring Boot from this directory:

```powershell
$env:DB_PASSWORD = "candidate_dev_password"
.\gradlew.bat bootRun
```

In another terminal, run Vite for hot reload:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies API requests to Spring Boot at
`http://localhost:8080`. This development setup uses two web ports; use Docker
Compose above for the single-port app.

## Code Design

The application is split into a React frontend, a Spring Boot backend, and a
PostgreSQL database.

### Frontend

- `frontend/src/main.jsx` mounts the React application.
- `frontend/src/App.jsx` manages login state and client-side navigation.
- `frontend/src/pages/` contains the authentication, candidate list, and
  candidate form/detail views.
- `frontend/src/api/` contains the HTTP calls for authentication and candidate
  operations, along with session-token handling.

### Backend

- `src/main/java/org/example/` contains the Spring Boot application.
- `AuthController` and `CandidateController` expose the authentication and
  candidate REST endpoints.
- `AuthService` handles registration and login. `JwtService`,
  `JwtAuthenticationFilter`, `SecurityConfig`, and `UserSessionCache` provide
  token creation, request authentication, access rules, and active-session
  validation.
- `Candidate` and `AuthAccount` are JPA entities; their repositories provide
  database access. Candidate endpoints use `CandidateRepository` directly.
- `SpaWebConfig` forwards frontend routes to the React entry page.

### Request and deployment flow

The frontend calls the REST API, controllers validate and process requests,
and repositories read or write PostgreSQL data. In local development, Vite and
Spring Boot run separately. The multi-stage `Dockerfile` builds the frontend
and packages its static files into the Spring Boot application; `compose.yaml`
starts that application alongside PostgreSQL.

## Candidate API

- `POST /auth/register` — create an account (`email`, `password`; password must
  contain at least 8 characters)
- `POST /auth/login` — authenticate and receive a signed JWT
- `POST /auth/logout` — invalidate the authenticated session
- `GET /candidates` — list candidates
- `GET /candidates/{id}` — get a candidate
- `POST /candidates` — create a candidate with `firstName`, `lastName`,
  `email`, `phone`, `location`, and `status`; optional fields are
  `currentTitle`, `yearsOfExperience`, `expectedSalary`, `resumeUrl`, and
  `notes`
- `PUT /candidates/{id}` and `PATCH /candidates/{id}` — update supplied fields;
  explicit `null` clears nullable fields and omitted fields remain unchanged
- `DELETE /candidates/{id}` — delete a candidate

Candidate records are persisted in PostgreSQL.
Candidate email addresses are unique. Status must be one of `NEW`,
`SCREENING`, `INTERVIEWING`, `OFFERED`, `HIRED`, or `REJECTED`. The nullable
candidate fields are `currentTitle`, `yearsOfExperience`, `expectedSalary`,
`resumeUrl`, and `notes`; all other candidate data fields are required.
Registration and login return JSON containing `token`, `tokenType`, and `email`.
Send the token as `Authorization: Bearer <token>` on candidate API requests.
Account passwords are stored as BCrypt hashes. Protected requests validate the
JWT and its active server-side session; logout removes that session from Spring's
in-memory session cache. Tokens expire after one hour by default. Configure
`JWT_SECRET` and, optionally, `JWT_EXPIRATION_MS` through environment variables.
The in-memory cache is shared only within one Spring instance; use a shared
session store such as Redis before running multiple application replicas.

## Generate dummy candidates

With PostgreSQL running and `psql` installed, run this from the `Candidate`
directory to append one million dummy candidates:

```powershell
psql -h localhost -p 5432 -U postgres -d candidate_management -f .\scripts\seed-million-candidates.sql
```

With Docker Compose, you can use the PostgreSQL container's `psql` instead:

```powershell
Get-Content -Raw .\scripts\seed-million-candidates.sql | docker compose exec -T db psql -U postgres -d candidate_management
```

The script creates names such as `DummyFirst0000001 DummyLast0000001`. It is
append-only; each run inserts another million rows.

## PostgreSQL

The backend uses Spring Data JPA with PostgreSQL. Create a database named
`candidate_management`, then configure the connection using environment variables:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/candidate_management"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your PostgreSQL password>"
.\gradlew.bat bootRun
```

`DB_URL` defaults to `jdbc:postgresql://localhost:5432/candidate_management` and
`DB_USERNAME` defaults to `postgres`; `DB_PASSWORD` must be set. Hibernate
creates or updates the candidate table on startup, but this is not a production
migration strategy.

For a local development database, the destructive reset script
`scripts/reset-candidate-table.sql` drops and recreates the candidate table and
adds the SQL-managed `updated_at` trigger. Running it deletes all candidate
records; apply it manually only when that data can be discarded.

## Verify

```powershell
.\gradlew.bat test
cd frontend
npm run lint
npm run build
```
