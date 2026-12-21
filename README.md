
# API Watch
### Intelligent API Health Monitoring Platform

## Overview

API Watch is a web-based platform that automatically monitors registered APIs and tracks their availability, response time, and uptime.

Users can manage multiple projects and APIs through a dashboard. The system performs automated health checks and identifies API failures or slow responses.

## Problem Statement

Developers often manage multiple APIs. When an API becomes unavailable or responds slowly, identifying the issue quickly can be difficult.

API Watch solves this problem by automatically monitoring registered APIs and displaying their health status, response time, and monitoring history in one place.

## Key Features

- Secure user registration and login
- JWT-based authentication
- Create and manage projects
- Register multiple HTTP/HTTPS APIs
- Automated API health monitoring
- UP, DOWN, and SLOW status classification
- Response time tracking
- Uptime percentage calculation
- API monitoring history
- DOWN and RECOVERY email alerts
- Dashboard with monitoring statistics
- API history and response-time charts
- Swagger API documentation
- SSRF protection for registered API URLs

## Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- Maven

### Database
- MySQL 8
- Flyway Database Migration

### Frontend
- React
- Vite
- JavaScript
- Axios
- React Router
- Recharts

### Testing and Documentation
- JUnit 5
- Mockito
- Swagger / OpenAPI

### Deployment
- Docker
- Docker Compose
- Nginx

## Architecture

API Watch follows a **Layered Modular Monolith Architecture**.

```text
React Frontend
      |
      v
Spring Boot REST API
      |
      v
Controller Layer
      |
      v
Service Layer
      |
      v
Repository Layer
      |
      v
MySQL Database
```

The monitoring scheduler automatically checks registered APIs and stores their health-check results.

## Project Structure

```text
api-watch/
|
|-- src/
|   |-- main/
|   |   |-- java/com/apiwatch/
|   |   |-- resources/
|   |       |-- application.yml
|   |
|   |-- test/
|
|-- frontend/
|   |-- src/
|   |   |-- api/
|   |   |-- components/
|   |   |-- pages/
|   |   |-- context/
|   |
|   |-- Dockerfile
|
|-- Dockerfile
|-- docker-compose.yml
|-- .env.example
|-- .gitignore
|-- pom.xml
|-- README.md
```

## Database Design

The application uses MySQL to store user, project, monitored API, health-check, and alert information.

Main database entities:

- Users
- Projects
- Monitored APIs
- API Checks
- Alert Events

## API Documentation

Swagger UI is available at:

http://localhost:8080/swagger-ui/index.html

The API documentation allows users to explore available REST endpoints and test API requests.

## Application URLs

| Component | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8080 |
| Health Check | http://localhost:8080/health |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |

## Prerequisites

- Java 21 (for local backend development)
- Maven
- Node.js and npm (for local frontend development)
- MySQL 8 (for local development)
- Docker Desktop (for Docker deployment)

## Environment Variables

Create a `.env` file using `.env.example` as a reference.

Configure the required database, JWT, and email settings.

Do not commit the `.env` file or expose passwords, email credentials, or JWT secrets on GitHub.

## Run with Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/deepikat7358/api-watch.git
cd api-watch
```

### 2. Configure environment variables

Create a `.env` file using `.env.example` as a reference.

Fill in the required values.

### 3. Build and start the application

```bash
docker compose up -d --build
```

### 4. Check running containers

```bash
docker compose ps
```

### 5. Stop the application

```bash
docker compose down
```

## Run Locally

### Backend

```bash
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Configure the required environment variables and MySQL connection before starting the backend.

## Testing

Run backend tests using:

```bash
mvn test
```

The project includes controller tests and service-level tests using JUnit 5 and Mockito.

## Security

- JWT-based authentication
- Protected API endpoints
- Password hashing
- CORS configuration
- SSRF protection for monitored URLs
- HTTP and HTTPS URL validation
- Redirects disabled during monitoring requests
- Environment variables used for sensitive configuration

## Current Project Status

- Day 1–30: Backend development and monitoring engine completed.
- Day 31–35: React frontend development completed.
- Day 36: Controller and integration tests completed.
- Day 37: Swagger/OpenAPI documentation completed.
- Day 38: Docker setup completed.
- Day 39: Portfolio documentation in progress.

## Future Enhancements

- Advanced monitoring analytics
- Additional notification channels
- Enhanced dashboard visualizations

## Author

Deepika T.  
BE Computer Science and Engineering  
KPRIET

