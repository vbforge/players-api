# players-api

[![CI/CD](https://github.com/vbforge/players-api/actions/workflows/ci-cd.yml/badge.svg?branch=main)](https://github.com/vbforge/players-api/actions/workflows/ci-cd.yml)
[![Docker Hub](https://img.shields.io/docker/v/vladbogdadocker/players-api?label=docker%20hub&sort=semver)](https://hub.docker.com/r/vladbogdadocker/players-api)
![Java](https://img.shields.io/badge/Java-21-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)

Spring Boot 4 / Java 21 REST API for managing football **clubs** and **players**.
3-layer architecture (controller → service → repository), MapStruct DTO mapping, Bean Validation,
Swagger UI, MySQL (Docker) with an in-memory H2 fallback.

| | |
|---|---|
| Swagger UI | http://localhost:8084/swagger-ui.html |
| OpenAPI JSON | http://localhost:8084/api-docs |
| Port | `8084` |

## Requirements

| Way to run | Needs |
|---|---|
| 1. Full Docker Compose | Docker + Compose v2 |
| 2. MySQL in Docker + app from Maven | Docker, JDK 21, Maven 3.9+ |
| 3. Packaged JAR | JDK 21, a reachable MySQL |
| 4. No Docker at all (H2 in-memory) | JDK 21, Maven 3.9+ |
| 5. Plain `docker run` | Docker |
| 6. Docker Hub image | Docker + `docker-compose.remote.yml` |


## Ways to start

### 1. Everything in Docker (recommended)
```bash
docker compose up --build -d
docker compose logs -f players-api-service
docker compose down          # stop (data kept in the volume)
docker compose down -v       # stop and wipe the DB
```
The API container reaches MySQL as `mysql:3306` on the compose network. MySQL is also published on
the host as `localhost:3307` (change with `MYSQL_PORT`).

### 2. Database in Docker, app on your machine (best for development)
```bash
docker compose up -d mysql
mvn spring-boot:run
```
The default datasource is `localhost:3307`, which matches the published MySQL port.

### 3. Build a JAR and run it
```bash
mvn clean package            # runs tests (H2), no MySQL needed for them
docker compose up -d mysql   # need mysql running 
java -jar target/players-api-0.0.1-SNAPSHOT.jar
```
Point it at another database with env vars:
```bash
DB_HOST=db.example.com DB_PORT=3306 DB_NAME=players_api_db DB_USERNAME=u DB_PASSWORD=p \
  java -jar target/players-api-0.0.1-SNAPSHOT.jar
```

### 4. No Docker, no MySQL: in-memory H2
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
# or
java -jar target/players-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```
Data disappears when the app stops.

### 5. Build the image and run containers by hand
```bash
docker build -t players-api:latest .
docker network create players-net
docker run -d --name players-mysql --network players-net  -e MYSQL_DATABASE=players_api_db -e MYSQL_USER=players -e MYSQL_PASSWORD=players -e MYSQL_ROOT_PASSWORD=root  -p 3307:3306 mysql:8.4
docker run -d --name players-api --network players-net -p 8084:8084  -e DB_HOST=players-mysql -e DB_PORT=3306 players-api:latest
```
(MySQL needs ~20 s to initialise; the app container restarts/fails until it is ready. Compose waits for the healthcheck for you.)


### 6. Run from the Docker Hub image (no source code needed)
Uses `docker-compose.remote.yml`, which pulls `vladbogdadocker/players-api:latest` instead of building it. You can copy that single file to any machine that has Docker.
```bash
docker compose -f docker-compose.remote.yml up -d
docker compose -f docker-compose.remote.yml logs -f players-api-service
docker compose -f docker-compose.remote.yml down      # add -v to wipe the DB
```
It shares container names with the local `docker-compose.yml`, so run only one of them at a time. 
Check: [README_DOCKERHUB.md](README_DOCKERHUB.md)

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `DB_HOST` | `localhost` | MySQL host |
| `DB_PORT` | `3307` (`3306` in compose) | MySQL port |
| `DB_NAME` | `players_api_db` | database name |
| `DB_USERNAME` / `DB_PASSWORD` | `players` / `players` | credentials |
| `MYSQL_PORT` | `3307` | host port published by compose for MySQL |
| `MYSQL_ROOT_PASSWORD` | `root` | MySQL root password (compose) |

Copy `.env.example` to `.env` to override them for Compose.

## API

Base path `/api`. Enums — `country`: `ENGLAND, SPAIN, GERMANY, ITALY, FRANCE, PORTUGAL, NETHERLANDS`;
`league`: `ENGLISH_PREMIER_LEAGUE, LA_LIGA, BUNDESLIGA, SERIE_A, LIGUE_1, PRIMEIRA_LIGA, EREDIVISIE`.

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/clubs` | `{title, country, league}` | 201 | 400 validation, 409 title taken |
| GET | `/api/clubs` | – | 200 | |
| GET | `/api/clubs/{id}` | – | 200 | 404 |
| PUT | `/api/clubs/{id}` | `{"title": "New name"}` | 200 | 400, 404, 409 |
| DELETE | `/api/clubs/{id}` | – | 204 | 404 |
| POST | `/api/players` | `{name, nationality, age, email, salary, debutYear, club:{club_id}}` | 201 | 400, 404 club, 409 email |
| GET | `/api/players` | – | 200 | |
| GET | `/api/players/{id}` | – | 200 | 404 |
| PATCH | `/api/players/{id}` | any subset of the fields above | 200 | 400, 404, 409 |
| DELETE | `/api/players/{id}` | – | 204 | 404 |

> Deleting a club also deletes its players (cascade).

### Quick try
```bash
curl -X POST localhost:8084/api/clubs -H 'Content-Type: application/json' \
  -d '{"title":"Real Madrid","country":"SPAIN","league":"LA_LIGA"}'

curl -X POST localhost:8084/api/players -H 'Content-Type: application/json' \
  -d '{"name":"Jude Bellingham","nationality":"England","age":22,"email":"jude@example.com",
       "salary":10000000,"debutYear":"2019","club":{"club_id":1}}'

curl -X PATCH localhost:8084/api/players/1 -H 'Content-Type: application/json' -d '{"age":23}'
curl -X PUT   localhost:8084/api/clubs/1   -H 'Content-Type: application/json' -d '{"title":"Real Madrid CF"}'
```

Errors share one shape:
```json
{ "timestamp": "...", "message": "Validation failed", "path": "uri=/api/players",
  "errorCode": "VALIDATION_FAILED", "fieldErrors": { "email": "email should be a valid address" } }
```

## Tests
```bash
mvn test        # uses the h2 profile; no Docker needed
```

## Project layout
```
src/main/java/com/vbforge/playersapi
├── controller   REST endpoints
├── service      business logic (+ impl)
├── repository   Spring Data JPA
├── entity       JPA entities & enums
├── dto          request/response models
├── mapper       MapStruct mappers (Spring beans)
└── exception    custom exceptions + @RestControllerAdvice
```

## Troubleshooting
* **`Communications link failure` in Docker** – the app is using `localhost` for the DB; inside a container use `DB_HOST=mysql`.
* **Port 3307/8084 already in use** – set `MYSQL_PORT` in `.env`, or change `server.port`.
* **Fresh DB wanted** – `docker compose down -v`.

---

## starting scenarios

**A. Start MySQL in Docker, then run the jar**
```powershell
docker compose up -d mysql
docker compose ps        # wait until mysql shows "healthy" (~20-30 s)
java -jar target/players-api-0.0.1-SNAPSHOT.jar
```

**B. No Docker and no MySQL (H2 in memory)**
```powershell
java -jar target/players-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

**C. Everything in Docker**
```powershell
docker compose up --build -d
```

If you already have MySQL installed locally on the default port 3306 (not 3307), run:
```powershell
$env:DB_PORT="3306"; $env:DB_USERNAME="root"; $env:DB_PASSWORD="yourpassword"
java -jar target/players-api-0.0.1-SNAPSHOT.jar
```
That database also needs to exist: `CREATE DATABASE players_api_db;`

Once it starts, open http://localhost:8084/swagger-ui.html, then run the Postman collection.

---

### Quick self check:
 - why localhost doesn't work inside a container?
 - what the multi-stage Docker build does?
 - why the entities and DTOs are separate?
 - what the transaction annotations do?
 - how the pipeline decides whether to push?

### Next steps could be considered:
- add controller tests with MockMvc
- Flyway
- pagination
