# CustomerHub

A small customer and support-ticket API. You can add customer profiles, search them, open tickets against a customer, and get a summary of how many customers and open tickets there are. I built it as a quick starting point for a self-service portal and kept it to one Spring Boot file with in-memory storage.

Side project, no employer code or data.

Java 17, Spring Boot 3.3, Bean Validation, Actuator, Docker, GitHub Actions.

## What it does

| Method | Path | |
|---|---|---|
| POST | `/api/profiles` | Create a profile, or update one if you pass an existing id |
| GET | `/api/profiles?q=` | Search by name, email or plan (case doesn't matter) |
| POST | `/api/profiles/{id}/tickets` | Open a ticket for that customer |
| GET | `/api/dashboard` | Customer count, open tickets, and customers per plan |

A few details:

- Email is validated, name is required, and plan defaults to `STANDARD` if you leave it out.
- You can't open a ticket for a customer that doesn't exist (404), and a ticket needs a subject (400).
- Errors go through one `@RestControllerAdvice` so they all come back in the same shape.

## Running it

```bash
mvn spring-boot:run
```

```bash
curl -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' \
  -d '{"name":"Asha Rao","email":"asha@example.com","plan":"PREMIUM"}'

curl 'localhost:8080/api/profiles?q=asha'
curl localhost:8080/api/dashboard
```

`mvn verify` runs the test, which adds a profile and a ticket and checks the dashboard numbers.

## Next

- PostgreSQL with JPA and Flyway instead of the in-memory maps
- A small React screen for searching customers and viewing tickets
- Ticket status changes (open, in progress, closed) and a way to close them

Sameer Khan Pathan · [sameerwork.online](https://sameerwork.online)
