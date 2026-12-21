
# API Watch - Entity Relationship Diagram

## Database Overview

API Watch uses MySQL to store user accounts, projects, monitored APIs, health check history, and alert events.

## ER Diagram

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : owns
    PROJECTS ||--o{ MONITORED_APIS : contains
    MONITORED_APIS ||--o{ HEALTH_CHECKS : records
    MONITORED_APIS ||--o{ ALERT_EVENTS : generates

    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        DATETIME created_at
    }

    PROJECTS {
        BIGINT id PK
        VARCHAR name
        TEXT description
        BIGINT user_id FK
        DATETIME created_at
    }

    MONITORED_APIS {
        BIGINT id PK
        VARCHAR name
        VARCHAR url
        VARCHAR http_method
        INT interval_seconds
        INT timeout_ms
        INT slow_threshold_ms
        BOOLEAN is_active
        VARCHAR current_status
        DATETIME last_checked_at
        DATETIME next_check_at
        BIGINT project_id FK
    }

    HEALTH_CHECKS {
        BIGINT id PK
        BIGINT monitored_api_id FK
        VARCHAR status
        INT http_status_code
        BIGINT response_time_ms
        VARCHAR error_type
        VARCHAR error_message
        DATETIME checked_at
    }

    ALERT_EVENTS {
        BIGINT id PK
        BIGINT monitored_api_id FK
        VARCHAR event_type
        DATETIME started_at
        DATETIME resolved_at
        BIGINT downtime_seconds
        VARCHAR delivery_status
        VARCHAR last_error
    }
```

## Entity Relationships

| Relationship | Description |
|---|---|
| User → Project | One user can own multiple projects. |
| Project → Monitored API | One project can contain multiple monitored APIs. |
| Monitored API → Health Check | One monitored API can have multiple health check records. |
| Monitored API → Alert Event | One monitored API can generate multiple alert events. |

## Primary Keys and Foreign Keys

- `users.id` - Primary Key
- `projects.id` - Primary Key
- `projects.user_id` - Foreign Key referencing users
- `monitored_apis.id` - Primary Key
- `monitored_apis.project_id` - Foreign Key referencing projects
- `health_checks.monitored_api_id` - Foreign Key referencing monitored APIs
- `alert_events.monitored_api_id` - Foreign Key referencing monitored APIs

## Summary

The database follows a relational structure. Each user can manage multiple projects, and each project can contain multiple monitored APIs. Health check records and alert events are associated with their respective monitored APIs.
