# LabFlow

A small test-management web application for engineering and QA teams.

**Live demo:** https://frontend-production-289903b2.up.railway.app

````


## What it does

- **Test cases** — create, edit, and delete test cases with category, priority, description, steps, and expected result
- **Executions** — record pass/fail/blocked results for a test case, with executor and notes
- **Defects** — log defects with severity, priority, status, and an optional link back to the test case that found them
- **Dashboard** — totals, pass rate, and open defect count
- **CSV export** — download the full execution history

## Why

While working as a test technician in a medical device lab, I saw test work tracked across spreadsheets — one file for test cases, one for execution results, one for defects. Answering "what did we run this week, and what broke?" was a manual cross-reference exercise. LabFlow keeps those three things in one place with traceability from each defect back to the test that found it.

All data is fictional. Nothing from any real device, procedure, or customer appears here.

## Architecture

Browser (React + Vite) ──▶ /api/\* ──▶ Spring Boot (:8080)
│
├─ Controller (HTTP → Java)
├─ Service (business rules)
├─ Repository (Spring Data JPA)
└─ Entity (JPA mappings)
│
▼
PostgreSQL (:5432)

text

- **Frontend**: React 18 + Vite + React Router
- **Backend**: Spring Boot 4, Spring Data JPA, Bean Validation (Jakarta), Java 23
- **Database**: PostgreSQL 16
- **Tests**: JUnit 5 + Mockito (service layer)

## Running it locally

Prerequisites: Java 21+, Node 20+, PostgreSQL 16 running on :5432.

```bash
# create the database (one time)
createdb labflow

# backend
cd backend
./mvnw spring-boot:run          # starts on :8080, seeds 5 test cases on first run

# frontend (new terminal)
cd frontend
npm install
npm run dev                     # starts on :5173, proxies /api to :8080
Open http://localhost:5173.

API
Method	Path	Description
GET	/api/testcases	list test cases
POST	/api/testcases	create test case
PUT	/api/testcases/{id}	update test case
DELETE	/api/testcases/{id}	delete test case
GET	/api/executions	list executions (optional ?testCaseId=)
GET	/api/executions/export	download executions CSV
POST	/api/executions	record an execution
DELETE	/api/executions/{id}	delete an execution
GET	/api/defects	list defects
POST	/api/defects	create defect
PUT	/api/defects/{id}	update defect
DELETE	/api/defects/{id}	delete defect
GET	/api/dashboard/stats	totals, pass rate, open defects
Screenshots
https://docs/screenshots/testcases.png	https://docs/screenshots/executions.png
https://docs/screenshots/defects.png	https://docs/screenshots/dashboard.png
Notes and limitations
spring.jpa.hibernate.ddl-auto=update is used for dev. For production, replace with Flyway or Liquibase migrations.

Priority is defined twice (in TestCase and Defect) — a shared enum is an obvious next refactor.

No authentication yet. Every API is open — fine for a portfolio build, not for a real deployment.

The seed data loads once, only when the database is empty.

Next steps
Deploy: Spring Boot jar to Render/Fly.io; built React bundle to Netlify/Vercel; managed Postgres.

CI: GitHub Actions running mvn test and npm run build on every push.

Auth: Spring Security with a simple login.

Pagination and search on the lists.

````
