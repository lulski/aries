# Aries Backend

This is the backend service for the Aries project, built with Spring Boot and Project Reactor. It provides RESTful and reactive APIs for authentication, user management, and post handling.

## Features

- Reactive REST API using Spring WebFlux
- User authentication and authorization
- Post creation, listing, and management
- MongoDB integration
- Batch processing support

## Requirements

- Java 17+
- Gradle
- MongoDB

## Getting Started

1. **Clone the repository:**
   ```sh
   git clone https://github.com/your-org/aries.git
   cd aries/backend
   ```

2. **Configure environment variables:**
   - Copy `.env.example` to `.env` and update values as needed.

3. **Run MongoDB:**  
   Make sure MongoDB is running locally or update the connection string in `application.yml`.

4. **Build and run the backend:**
   ```sh
   ./gradlew bootRun
   ```

5. **API Documentation:**  
   Visit `http://localhost:8080/swagger-ui.html` (if Swagger is enabled).

## Run Self-Hosted Traceway

The Traceway Compose file runs the self-hosted server on host port `8080` by default.
It reuses the persistent Docker volumes `traceway-storage`, `traceway-ch`, and
`traceway-pg`, so existing projects and telemetry are retained when the container
is recreated.

```sh
cd docker
cp .env.traceway.example .env
```

Edit `.env` and set `TRACEWAY_JWT_SECRET` to a stable secret. When migrating the
existing Traceway container, reuse its existing JWT secret from your secret store
to preserve active login sessions. Do not commit `.env`.

Validate the Compose configuration and start Traceway:

```sh
docker compose --env-file .env -f docker-compose-traceway.yaml config --quiet
```

If a container named `traceway` is already running, stop and remove only that
container before starting the Compose-managed one; do not remove its volumes:

```sh
docker stop traceway
docker rm traceway
docker compose --env-file .env -f docker-compose-traceway.yaml up -d
```

Open <http://localhost:8080>. To use another host port, change
`TRACEWAY_HOST_PORT` in `.env`; the container continues listening on port `80`.
Set `TRACEWAY_URL` to the URL users and applications use to reach the server.

### Aries projects and application credentials

Use the existing Traceway projects:

| Component | Traceway project | Framework |
|---|---|---|
| Spring Boot backend | `Aries Backend` | OpenTelemetry |
| Next.js browser app | `Aries Web` | React |

Compose starts the Traceway server; it does not create dashboard accounts or
projects. Register/login in the Traceway UI, and create or approve projects there
if using a fresh Traceway data volume. Usernames and passwords are managed by the
Traceway registration/login flow, not by Compose environment variables.

Keep project ingest and source-map upload tokens in the apps' ignored env files,
not in this Compose file:

- `backend/.env`: `TRACEWAY_BACKEND_TOKEN` and `TRACEWAY_URL`
- `frontend/ram/.env.local`: `NEXT_PUBLIC_TRACEWAY_TOKEN`,
  `NEXT_PUBLIC_TRACEWAY_URL`, `TRACEWAY_BACKEND_TOKEN`, and `TRACEWAY_URL`
- `frontend/ram/.env.sourcemaps`: `TRACEWAY_SOURCEMAP_TOKEN` and `TRACEWAY_URL`

All URL variables should match `TRACEWAY_URL` in the Compose `.env` file. The web
browser uses the Aries Web token; the backend and Next.js server use the Aries
Backend token. Restart the backend and Next.js processes after changing the URL
or tokens.

## Project Structure

- `src/main/java/com/lulski/aries/`  
  Main source code for controllers, services, repositories, and configuration.
- `src/test/java/com/lulski/aries/`  
  Unit and integration tests.

## Useful Commands

- **Run tests:**  
  ```sh
  ./gradlew test
  ```
- **Build JAR:**  
  ```sh
  ./gradlew build
  ```

## Contributing

1. Fork the repo and create your branch.
2. Make your changes and add tests.
3. Submit a pull request.

## License

MIT License.
