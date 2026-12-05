Here is the simplest setup: one workflow file, one job to test, one job to push the image.

## 1. Create the workflow file

In your project, create `.github/workflows/ci-cd.yml` (the folders must be named exactly that):

```yaml
name: CI/CD

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
          cache: maven

      # compiles and runs the tests (H2 in memory, no database needed)
      - run: mvn -B verify

  docker:
    needs: test                                   # only runs if tests passed
    if: github.event_name == 'push'               # not on pull requests
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: docker/login-action@v3
        with:
          username: ${{ secrets.DOCKERHUB_USERNAME }}
          password: ${{ secrets.DOCKERHUB_TOKEN }}

      - uses: docker/setup-buildx-action@v3

      - uses: docker/build-push-action@v6
        with:
          context: .
          push: true
          tags: |
            ${{ secrets.DOCKERHUB_USERNAME }}/players-api:latest
            ${{ secrets.DOCKERHUB_USERNAME }}/players-api:${{ github.sha }}
```

What it does:
- On every push or pull request to `main`, it runs the tests.
- On a push to `main` only, and only if the tests pass, it builds the image and pushes it to Docker Hub as `latest` and as the commit SHA.

## 2. Create the GitHub repository

1. On github.com, click **New repository**. Name it `players-api`, leave it empty (no README or .gitignore), and create it.
2. Copy the repo URL it shows you. (https://github.com/vbforge/players-api.git)

## 3. Add the Docker Hub secrets

1. On Docker Hub, go to Account settings → Personal access tokens → Generate new token, with Read & Write permission. Copy it.
2. In your GitHub repo, go to **Settings → Secrets and variables → Actions → New repository secret**, and add two:
   - `DOCKERHUB_USERNAME` = `vladbogdadocker`
   - `DOCKERHUB_TOKEN` = the token you just copied

## 4. Push your code

In PowerShell, from the project folder:
```powershell
git init -b main
git add .
git status        # check that .env and target/ are NOT listed
git commit -m "Initial commit"
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/players-api.git
git push -u origin main
```

## 5. Watch it run

Open the repo's **Actions** tab. You should see the "CI/CD" workflow running. Wait until both jobs, `test` and `docker`, show green checks. The first run takes a few minutes. Then check https://hub.docker.com/r/vladbogdadocker/players-api for the new `latest` and SHA tags.

## 6. Try the full loop

1. Make a small change, such as a text edit in the README.
2. Commit and push:
   ```powershell
   git add .
   git commit -m "Test pipeline"
   git push
   ```
3. Watch Actions run again, then pull and run the new image:
   ```powershell
   docker compose -f docker-compose.remote.yml pull
   docker compose -f docker-compose.remote.yml up -d
   ```
4. Run the Postman collection.

## Troubleshooting
- **`test` job fails:** open the failed step's log. It's the same output as running `mvn verify` locally.
- **`docker` job fails with `denied` or `unauthorized`:** the secrets are missing, misspelled, or the token lacks write permission.
- **Workflow doesn't start:** the file must be at `.github/workflows` (with the leading dot) and your branch must be called `main`. If yours is `master`, change `main` in the YAML.

This setup is enough for learning: automatic tests, plus an automatic image push on every change to `main`.