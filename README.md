# MovePilot — Sprint 1
Local development starter for a moving-truck driver quote request website. Temporary branding; not production ready.

## Prerequisites
Java 21, Maven 3.9+, Node.js 22, npm, Docker Desktop with Compose. PostgreSQL port 5432 must be available (or adjust compose and DB_URL).

## Start locally (macOS/Linux)
From the repository root:
```sh
cp .env.example .env
# Edit .env to choose a local database password.
docker compose up -d db
```
In the same terminal:
```sh
set -a
source .env
set +a
cd backend
mvn spring-boot:run
```
In another terminal, from the repository root:
```sh
cd frontend
npm install
npm start
```
Open http://localhost:4200. Angular proxies API requests to localhost:8080. Submit a fictional moving request to test. The backend returns a UUID and REQUESTED status only after the database transaction succeeds.

## API
POST /api/bookings with JSON: pickup, destination, movingDate (YYYY-MM-DD, today or later), truckSize (10 ft, 15 ft, 20 ft, 26 ft, Not sure), name, email, phone, optional notes. Returns HTTP 201 and {id,status}. Invalid requests return 400. No customer records are exposed by a public GET endpoint.

## Tests
`cd backend && mvn test` runs the included service unit test. `cd frontend && npm run build` builds Angular. These commands have not been executed in the generation environment (dependencies and Maven unavailable).

## Next sprint
Secure admin login, protected booking list and quote management, integration tests, customer email notifications, rate limiting/spam protection, privacy policy and deletion process, HTTPS and AWS deployment. Confirm business name, service areas, pricing, insurance, rental authorization, operating costs and ownership before launch. Do not enter real customer data in this starter or expose it publicly.
# movepilot
