
# API Watch
### Intelligent API Health Monitoring Platform

## Overview
API Watch is a web-based platform that automatically monitors registered APIs and tracks their availability and response time.

## Problem Statement
Developers often manage multiple APIs. When an API becomes unavailable or slow, identifying the issue quickly can be difficult.

API Watch helps developers monitor APIs automatically and view their health status and history in one place.

## Key Features
- Secure user registration and login
- JWT-based authentication
- Create and manage projects
- Register multiple HTTP/HTTPS APIs
- Automated API health checks
- UP, DOWN and SLOW status classification
- Response time tracking
- Uptime percentage and history
- DOWN and RECOVERY email alerts
- Monitoring dashboard

## Technology Stack
- Java 21
- Spring Boot
- Maven
- Spring Security + JWT
- Spring Data JPA
- MySQL
- React
- JUnit 5 + Mockito
- Swagger / OpenAPI
- Docker Compose

## Architecture
Layered Modular Monolith

React Frontend → Spring Boot REST API → Service Layer → Repository Layer → MySQL

## Project Status
Day 1 - Development environment setup completed.
