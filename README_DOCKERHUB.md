# Docker Hub Deployment Guide

Image: `vladbogdadocker/players-api` — https://hub.docker.com/r/vladbogdadocker/players-api

## Files

| File | Purpose |
|---|---|
| `docker-compose.yml` | **Local** – builds the image from source (`build: .`) |
| `docker-compose.remote.yml` | **Remote** – pulls `vladbogdadocker/players-api:latest` from Docker Hub; needs no source code. Copy just this file to another machine |

Keep both. The local one is for development, the remote one is what you hand to someone else.

> **Important:** the Dockerfile is multi-stage and runs Maven *inside* the image build,
> so you do **not** need to run `mvn package` before `docker build`.
> Whatever is pushed as `latest` must be built from the *refactored* code – the old image
> contains the bugs described in CHANGES.md.

## Prerequisites
- Docker Desktop running (use `docker compose`, v2 syntax; `docker-compose` v1 is deprecated)
- A Docker Hub account (`vladbogdadocker`). Prefer a **Personal Access Token** over your password:
  Docker Hub → Account settings → Personal access tokens, then `docker login -u vladbogdadocker` and paste the token.

---

## 1. Build and test locally (before pushing)

```bash
docker compose up --build -d        # builds players-api:latest from source and starts MySQL + API
docker compose ps                   # wait until both are "healthy"
# open http://localhost:8084/swagger-ui.html  (or run the Postman collection)
docker compose down                 # add -v to wipe the DB
```

## 2. Build the Hub-tagged image and push

Single architecture (what your machine is, usually amd64):
```bash
docker login -u vladbogdadocker
docker build -t vladbogdadocker/players-api:1.0.0 -t vladbogdadocker/players-api:latest .
docker push vladbogdadocker/players-api:1.0.0
docker push vladbogdadocker/players-api:latest
```

Multi-architecture (recommended if anyone uses Apple Silicon / ARM; otherwise they get an
`exec format error` or platform warning):
```bash
docker buildx create --use --name multi   # once
docker buildx build --platform linux/amd64,linux/arm64 -t vladbogdadocker/players-api:1.0.0 -t vladbogdadocker/players-api:latest --push .
```
(`--push` builds and pushes in one step; multi-arch images can't be loaded into the local image store.)

## 3. Run from Docker Hub

On any machine with only `docker-compose.remote.yml`:
```bash
docker compose -f docker-compose.remote.yml up -d
docker compose -f docker-compose.remote.yml ps
docker compose -f docker-compose.remote.yml logs -f players-api-service
```
`pull_policy: always` makes Compose fetch the newest `latest` on every `up`.
Swagger UI: http://localhost:8084/swagger-ui.html

To test the *pushed* image on your own machine, first remove the local copy so you are sure it comes from Hub:
```bash
docker compose down
docker rmi vladbogdadocker/players-api:latest
docker compose -f docker-compose.remote.yml up -d
```
Note: the local and remote files use the same container names and network, so run only one at a time (`down` the other first).

## 4. Update after code changes

```bash
docker build -t vladbogdadocker/players-api:1.0.1 -t vladbogdadocker/players-api:latest .
docker push vladbogdadocker/players-api:1.0.1
docker push vladbogdadocker/players-api:latest
# on the deployment machine
docker compose -f docker-compose.remote.yml pull
docker compose -f docker-compose.remote.yml up -d
```

## Configuration (.env)

Compose reads a `.env` file next to the compose file. Variables actually used:

```
MYSQL_PORT=3307
DB_USERNAME=players
DB_PASSWORD=change_me
MYSQL_ROOT_PASSWORD=change_me_too
```
Create it with any editor (PowerShell: `Copy-Item .env.example .env`). Keep `.env` out of git
(it is in `.gitignore`). The image itself contains no secrets – only the defaults `players/players`
that are overridden by these variables. Note: changing DB credentials after the first start has no
effect on an existing volume; run `docker compose down -v` to recreate the database.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Communications link failure` / `Connection refused` in API logs | The API is pointing at `localhost`. In Compose it must be `mysql:3306` (as in the files here). Make sure you pushed an image built from the refactored code |
| `pull access denied` / `repository does not exist` | Not pushed yet, wrong name, or the repo is private and you are not logged in (`docker login`) |
| `denied: requested access to the resource is denied` on push | Logged in as a different user, or image name does not start with `vladbogdadocker/` |
| `exec format error` / platform mismatch warning | Image is amd64-only on an ARM machine → push multi-arch (step 2) |
| Container name already in use | The other compose file is still running: `docker compose down` |
| Port 8084 / 3307 in use | Change `MYSQL_PORT` in `.env`, or stop whatever uses the port |
| Check who you are logged in as | `docker info` (PowerShell: `docker info \| findstr Username`; bash: `docker info \| grep Username`) |
| Old `latest` is being used | `docker compose -f docker-compose.remote.yml pull` |

## Quick reference

| Command | Description |
|---|---|
| `docker login -u vladbogdadocker` | Log in (use an access token) |
| `docker build -t vladbogdadocker/players-api:latest .` | Build image |
| `docker push vladbogdadocker/players-api:latest` | Push |
| `docker compose up --build -d` | Local: build and start |
| `docker compose -f docker-compose.remote.yml up -d` | Remote: run from Docker Hub |
| `docker compose -f docker-compose.remote.yml pull` | Fetch newest image |
| `docker compose down` / `down -v` | Stop / stop and wipe DB |

---

## steps to push into DockerHub and test it:

Run these from the project folder (the one with `Dockerfile` and `pom.xml`) in PowerShell.

**1. Check Docker is running**
```powershell
docker version
```
Both "Client" and "Server" sections should print. If "Server" errors, start Docker Desktop.

**2. Log in to Docker Hub**

Create an access token first: Docker Hub → Account settings → Personal access tokens, with Read & Write permission.
```powershell
docker login -u vladbogdadocker (need passwowrd to access)
```
Paste the token when it asks for a password. You should see `Login Succeeded`.

**3. Build the image**

There is no need to run `mvn package` first, because the Dockerfile builds the app inside the image. The first build downloads Maven dependencies, so it takes a few minutes.
```powershell
docker build -t vladbogdadocker/players-api:1.0.0 -t vladbogdadocker/players-api:latest .
docker images vladbogdadocker/players-api
```

**4. Push to Docker Hub**
```powershell
docker push vladbogdadocker/players-api:1.0.0
docker push vladbogdadocker/players-api:latest
```
You can check the result at https://hub.docker.com/r/vladbogdadocker/players-api.

**5. Run it from the Hub image**

To be sure it really comes from Hub, remove your local copy first:
```powershell
docker rmi vladbogdadocker/players-api:1.0.0 vladbogdadocker/players-api:latest
docker compose -f docker-compose.remote.yml up -d
docker compose -f docker-compose.remote.yml ps
```
Wait until both services show `healthy`. That takes about 30–60 seconds, because MySQL starts first. You can follow the logs with:
```powershell
docker compose -f docker-compose.remote.yml logs -f players-api-service
```
Look for `Started PlayersApiApp`, then press Ctrl+C. That only stops the log view, not the containers.

**6. Test with Postman**
1. Open http://localhost:8084/swagger-ui.html to confirm the app is up.
2. In Postman, run the whole collection with the Collection Runner. It should pass all 24 tests.

**7. Stop when you're done**
```powershell
docker compose -f docker-compose.remote.yml down       # keeps the DB data
docker compose -f docker-compose.remote.yml down -v    # also wipes the DB
```

**If something goes wrong**
- **Push fails with `denied`:** you're not logged in as `vladbogdadocker`, or the image name doesn't start with `vladbogdadocker/`.
- **API container keeps restarting:** check `docker compose -f docker-compose.remote.yml logs players-api-service`. MySQL may not have been ready yet. It usually recovers on its own.
- **Port already in use:** stop whatever uses 8084 or 3307. Or set `MYSQL_PORT=3308` in a `.env` file for MySQL.

