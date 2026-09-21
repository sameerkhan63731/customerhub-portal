# CustomerHub Portal

A Java 17 and Spring Boot reference application for customer self-service, support-ticket intake, searchable profiles, and operational reporting.

> Independent portfolio project based on common enterprise application patterns. It contains no employer code, data, or internal design.

## Engineering highlights

- Validated profile API with centralized error responses.
- Case-insensitive customer search across common profile fields.
- Support-ticket workflow linked to customer records.
- Dashboard aggregation designed to evolve into SQL-backed reporting.
- Actuator, tests, Docker, and CI included from day one.

## Service map

```mermaid
flowchart TD
  Portal[Customer portal] --> Profiles[Profile API]
  Portal --> Tickets[Ticket API]
  Profiles --> Service[Customer service]
  Tickets --> Service
  Service --> Reporting[Dashboard projection]
```

## Run and test

```bash
mvn verify
mvn spring-boot:run
```

## API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create or update a customer |
| GET | `/api/profiles?q=` | Search customer profiles |
| POST | `/api/profiles/{id}/tickets` | Open a support ticket |
| GET | `/api/dashboard` | Retrieve operational totals |

## Roadmap

React dashboard, PostgreSQL/JPA, OAuth2 roles, Flyway migrations, cached report projections, export jobs, and Azure deployment templates.

## Author

[Sameer Khan Pathan](https://github.com/sameerkhan63731) · [LinkedIn](https://www.linkedin.com/in/sameer-khan-a2525041a)
