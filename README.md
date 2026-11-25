
# MovePilot

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen)
![Angular](https://img.shields.io/badge/Angular-Frontend-red)
![TypeScript](https://img.shields.io/badge/TypeScript-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED)
![Version](https://img.shields.io/badge/Version-0.1.0-green)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

**You pack it. We drive it.**

MovePilot is a full-stack booking platform designed for long-distance moving truck driving services. The platform enables customers to request moving quotes online and helps business owners streamline customer inquiries, quote management, and booking operations.

## Project Overview

MovePilot is being developed in collaboration with a real moving service business to simplify its customer booking process.

Instead of relying on TikTok messages, phone calls, and manual scheduling, customers can submit their moving details through a centralized web application.

The platform is designed for customers who rent and load their own moving trucks but need a professional driver to transport their belongings to another city or state.

### How It Works

1. The customer rents and loads a moving truck.
2. The customer submits a quote request through MovePilot.
3. The business owner reviews the request and provides a quote.
4. The customer accepts the quote and confirms the booking.
5. The driver transports the loaded truck to its destination.

The initial release supports customer quote submissions. Quote approval and booking management are planned for upcoming releases.

## Features

### Customer Website

- Responsive, mobile-friendly user interface
- Online moving quote requests
- Pickup and destination selection
- Moving date selection
- Rental truck size selection
- Customer contact information
- Additional moving instructions
- Form validation and error handling
- Unique booking reference numbers
- Persistent database storage

### Admin Dashboard (Upcoming)

- Secure administrator authentication
- Booking management dashboard
- Customer request management
- Search and filter bookings
- Price quote creation and management
- Booking status updates
- Customer communication
- Business analytics and statistics
- Email notifications

## Technology Stack

| Layer | Technology |
|-------|------------|
| Frontend | Angular, TypeScript, CSS |
| Backend | Java 21, Spring Boot 3.4.5 |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA, Hibernate |
| Database Migration | Flyway |
| API Architecture | REST |
| Backend Testing | JUnit, Mockito |
| Build Tools | Maven, npm |
| Containerization | Docker, Docker Compose |
| Version Control | Git, GitHub |
| Security | Spring Security (Planned) |
| Cloud Infrastructure | AWS (Planned) |
| CI/CD | GitHub Actions (Planned) |

## System Architecture

```mermaid
flowchart TD
    A[Customer] --> B[Angular Frontend]
    B -->|REST API / JSON| C[Spring Boot Backend]
    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F -->|JPA / Hibernate| G[(PostgreSQL)]
    H[Flyway] -->|Schema Migrations| G
    G --> I[Persistent Docker Volume]
```

The application follows a layered backend architecture to separate presentation, business logic, and data access responsibilities.

- **Controller:** Handles HTTP requests and responses.
- **Service:** Implements business logic.
- **Repository:** Manages database operations.
- **Entity:** Represents persistent data models.
- **DTO:** Transfers data between application layers.

## Project Structure

```text
movepilot/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/movepilot/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   └── dto/
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── angular.json
│   ├── package.json
│   └── proxy.conf.json
├── compose.yaml
├── .env.example
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

Ensure the following tools are installed:

- Java 21
- Maven 3.9+
- Node.js 22 LTS
- npm
- Docker Desktop with Docker Compose
- Git

Verify your development environment:

```bash
java -version
mvn -version
node -v
npm -v
docker --version
docker compose version
```

### 1. Clone the Repository

```bash
git clone https://github.com/Abdirahman-ai/movepilot.git
cd movepilot
```

### 2. Configure Environment Variables

Create a local environment configuration file:

```bash
cp .env.example .env
```

Configure the database connection in `.env`:

```dotenv
DB_PASSWORD=your-local-password
DB_USER=movepilot
DB_URL=jdbc:postgresql://127.0.0.1:5432/movepilot
```

Never commit the `.env` file or actual database credentials to version control.

### 3. Start PostgreSQL

Ensure Docker Desktop is running.

From the repository root:

```bash
docker compose up -d db
```

Verify the database container:

```bash
docker compose ps
docker compose exec db pg_isready
```

PostgreSQL runs inside Docker. A separate PostgreSQL installation is not required.

### 4. Start the Backend

Ensure Docker Desktop is running and PostgreSQL has been started:

```bash
docker compose up -d db
```

From the repository root, run the backend startup script:

```bash
./start-backend.sh
```

The startup script automatically:

- Loads environment variables from `.env`.
- Clears stale database environment variables.
- Configures the PostgreSQL connection.
- Checks whether PostgreSQL is ready.
- Starts the Spring Boot application.

Backend URL: http://localhost:8080

Flyway automatically applies database migrations during startup.

### 5. Start the Frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm install
npm start
```

Open the application:

http://localhost:4200

Angular proxies API requests to the Spring Boot backend during local development.

## Local Services

| Service | Host | Port |
|---------|------|------|
| Angular Frontend | localhost | 4200 |
| Spring Boot Backend | localhost | 8080 |
| PostgreSQL | 127.0.0.1 | 5432 |

## REST API Documentation

### Create a Booking Request

```http
POST /api/bookings
Content-Type: application/json
```

#### Request Body

```json
{
  "pickup": "Houston, TX",
  "destination": "Minneapolis, MN",
  "movingDate": "2026-12-20",
  "truckSize": "26 ft",
  "name": "Test Customer",
  "email": "test@example.com",
  "phone": "5551234567",
  "notes": "Moving a two-bedroom apartment"
}
```

Use today's date or a future date when submitting a moving request.

#### Request Fields

| Field | Type | Required |
|-------|------|----------|
| pickup | String | Yes |
| destination | String | Yes |
| movingDate | Date | Yes |
| truckSize | String | Yes |
| name | String | Yes |
| email | String | Yes |
| phone | String | Yes |
| notes | String | No |

Supported truck sizes:

- 10 ft
- 15 ft
- 20 ft
- 26 ft
- Not sure

#### Successful Response

HTTP `201 Created`

```json
{
  "id": "12ec2263-c9c4-4410-ab02-c7427598880d",
  "status": "REQUESTED"
}
```

The booking reference is generated when the request is successfully persisted in the database.

A quote request does not represent a confirmed reservation.

#### HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 201 | Booking request successfully created |
| 400 | Invalid request or validation failure |
| 500 | Unexpected server error |

No public GET endpoint currently exposes customer booking records.

## Database Design

PostgreSQL stores customer booking requests using persistent Docker volume storage.

### Bookings Table

| Column | Data Type | Description |
|--------|-----------|-------------|
| id | UUID | Unique booking identifier |
| pickup | VARCHAR | Pickup location |
| destination | VARCHAR | Delivery location |
| moving_date | DATE | Requested moving date |
| truck_size | VARCHAR | Rental truck size |
| name | VARCHAR | Customer name |
| email | VARCHAR | Customer email |
| phone | VARCHAR | Customer phone number |
| notes | VARCHAR | Additional instructions |
| status | VARCHAR | Booking status |
| created_at | TIMESTAMPTZ | Request creation timestamp |

Flyway maintains database schema changes through version-controlled SQL migrations.

### Booking Lifecycle

```mermaid
stateDiagram-v2
    [*] --> REQUESTED
    REQUESTED --> QUOTED
    QUOTED --> CONFIRMED
    CONFIRMED --> COMPLETED
    REQUESTED --> CANCELLED
    QUOTED --> CANCELLED
    CONFIRMED --> CANCELLED
```

Currently, new bookings are created with the REQUESTED status. Additional status transitions will be implemented in the admin dashboard.

### Inspect Database Records

Connect to PostgreSQL:

```bash
docker compose exec db psql -U movepilot -d movepilot
```

List database tables:

```sql
\dt
```

Retrieve booking records:

```sql
SELECT id, name, pickup, destination, status
FROM bookings;
```

Exit PostgreSQL:

```sql
\q
```

## Testing

### Backend Unit Tests

```bash
cd backend
mvn test
```

### Backend Build

```bash
cd backend
mvn clean install
```

### Frontend Build

```bash
cd frontend
npm run build
```

### Manual API Testing

The REST API can be tested using Postman by submitting a POST request to:

```text
http://localhost:8080/api/bookings
```

### Verified Functionality

- [x] Java compilation and Maven packaging
- [x] Initial JUnit and Mockito service test
- [x] PostgreSQL database connectivity
- [x] Flyway database migrations
- [x] Spring Boot application startup
- [x] Angular application startup
- [x] REST API booking submission
- [x] Customer-facing quote submission
- [x] Frontend and backend integration
- [x] Database persistence verification
- [ ] Automated integration testing
- [ ] Automated end-to-end testing
- [ ] Production security testing

## Troubleshooting

### PostgreSQL Authentication Failure

If the backend reports:

```text
FATAL: password authentication failed for user "movepilot"
```

Verify that PostgreSQL is running:

```bash
docker compose ps
```

Test database authentication:

```bash
docker compose exec db psql \
  -h 127.0.0.1 \
  -U movepilot \
  -d movepilot \
  -W
```

Reload the environment variables from the repository root:

```bash
unset DB_PASSWORD DB_USER DB_URL

set -a
source .env
set +a

export DB_URL=jdbc:postgresql://127.0.0.1:5432/movepilot
export DB_USER=movepilot
```

Restart the backend.

Note that changing the password in `.env` does not automatically update the password of an existing PostgreSQL database.

## Development Roadmap

### Sprint 1 — Application Foundation

- [x] Initial website prototype
- [x] Full-stack project initialization
- [x] PostgreSQL configuration
- [x] Flyway database migrations
- [x] Booking REST API
- [x] Customer-facing Angular website
- [x] Form validation
- [x] Initial unit testing
- [x] End-to-end booking verification
- [x] GitHub repository setup

### Sprint 2 — Admin Dashboard

- [ ] Spring Security configuration
- [ ] Secure administrator authentication
- [ ] Protected admin REST endpoints
- [ ] Booking management dashboard
- [ ] Customer request details
- [ ] Booking search and filtering
- [ ] Quote management
- [ ] Booking status management
- [ ] Dashboard statistics

### Sprint 3 — Customer Experience

- [ ] Customer email notifications
- [ ] Quote acceptance workflow
- [ ] Booking confirmation
- [ ] Customer booking status page
- [ ] Improved business branding
- [ ] Mobile experience improvements

### Sprint 4 — Production Deployment

- [ ] Integration and security testing
- [ ] Rate limiting and spam protection
- [ ] Privacy policy and data deletion process
- [ ] AWS infrastructure configuration
- [ ] Domain configuration
- [ ] HTTPS configuration
- [ ] CI/CD pipeline
- [ ] Application monitoring
- [ ] Production launch

### Future Enhancements

- Automatic mileage calculations
- Distance-based pricing estimates
- Online payments and deposits
- GPS delivery tracking
- SMS notifications
- Multiple driver support
- Customer reviews
- Advanced business analytics

## Security and Privacy

MovePilot is currently under active development and is not production ready.

Before production deployment, the application will require:

- Secure authentication and authorization
- Protected customer information
- HTTPS encryption
- Secure secrets management
- API rate limiting
- Database backups
- Application monitoring
- Customer privacy and data retention policies

Only fictional customer information should be used during local development.

Business branding, service areas, pricing, insurance, rental truck authorization, operating costs, and ownership arrangements must be confirmed before the official launch.

## Git Workflow

The project follows a feature branch development workflow.

```text
main
└── feature/admin-dashboard
```

New features are developed on separate branches, tested locally, and merged into the main branch after review.

## Project Status

| Item | Details |
|------|---------|
| Current Version | 0.1.0 |
| Current Sprint | Sprint 1 |
| Development Status | Active Development |
| Deployment | Local Development |
| Production Status | Not Yet Deployed |

## Author

**Abdinahmen Ahmed**

Software Engineer

- GitHub: [Abdirahman-ai](https://github.com/Abdirahman-ai)

## License

All rights reserved. Licensing and ownership arrangements are pending final agreement.
