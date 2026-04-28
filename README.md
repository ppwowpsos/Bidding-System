# ClearBid Railway Deployment

This repository contains the ClearBid Spring Boot backend application under `Bidding System 2.0/backend`.

## Railway deployment

### Option 1: Use Docker

1. Push the repo to GitHub.
2. In Railway, create a new project and connect the GitHub repository.
3. Railway will detect the `Dockerfile` and build the app automatically.
4. The app binds to the port provided by the `PORT` environment variable.

### Option 2: Use build/start commands

1. Push the repo to GitHub.
2. In Railway, create a new project and connect the GitHub repository.
3. Set the build command to:
   ```bash
   cd "Bidding System 2.0/backend" && mvn -DskipTests package
   ```
4. Set the start command to:
   ```bash
   java -jar backend/target/clearbid.jar
   ```

## Notes

- The application already supports Railway's dynamic port with `server.port: ${PORT:8084}` in `backend/src/main/resources/application.yml`.
- If you want to use PostgreSQL or another database, configure the corresponding `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` variables in Railway.
- The repository is already linked to GitHub via `https://github.com/ppwowpsos/Bidding-System.git`.

## Local build

```bash
cd "Bidding System 2.0/backend"
mvn clean package
java -jar target/clearbid.jar
```
