# Productivity Tracker

Aplikacja webowa do planowania dnia i śledzenia produktywności: zadania, cele,
bloki czasowe (plan), aktywności (wykonanie), analityka i rekomendacje.
Backend: Java 21, Spring Boot, PostgreSQL, JWT. Frontend: React (Vite).

## Uruchomienie (Docker Desktop)

    docker compose up --build

- Aplikacja: http://localhost:3000
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Monitoring: http://localhost:8080/actuator/health

Baza jest początkowo pusta: zarejestruj konto na stronie logowania.
Zatrzymanie: `docker compose down`.

## Testy

    .\mvnw.cmd clean test