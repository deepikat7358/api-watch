
# API Watch - Demo Data

## Overview

This document describes the sample data used to demonstrate the API Watch application.

## Demo Project

| Field | Value |
|---|---|
| Project Name | API Watch Demo Project |
| Description | Sample project for API health monitoring |

## Monitored API

| Field | Value |
|---|---|
| API Name | JSONPlaceholder Posts API |
| URL | https://jsonplaceholder.typicode.com/posts |
| HTTP Method | GET |
| Monitoring Interval | 60 seconds |
| Timeout | 5000 ms |
| Slow Threshold | 2500 ms |

## Monitoring Status

API Watch classifies monitored APIs into three statuses:

- **UP:** API responds successfully.
- **DOWN:** API is unavailable or returns an unsuccessful response.
- **SLOW:** API response time exceeds the configured slow threshold.

## Dashboard Demonstration

The dashboard displays:

- Total monitored APIs
- UP APIs
- DOWN APIs
- Slow APIs
- Uptime percentage
- Recent monitoring activity

## Alert Demonstration

API Watch generates alert events for:

- DOWN: When a monitored API becomes unavailable.
- RECOVERY: When a previously unavailable API becomes available again.

Email notifications are used for DOWN and RECOVERY events.

## Demo Notes

- Demo data is used to demonstrate the monitoring workflow.
- Monitoring status and response times can change depending on the external API.
- The application stores monitoring history and alert events in MySQL.
