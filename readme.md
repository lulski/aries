# Project Aries

Aries is a full-stack CRUD web application featuring a reactive backend and a modern frontend.

## Tech Stack

- **Backend**
  - Spring Boot
  - WebFlux (Reactive)
  - Spring Security
  - MongoDB integration
- **Frontend**
  - Next.js (React)
  - Mantine UI
- **Database**
  - MongoDB

---

## Prerequisites

- Java 17+ (JRE 21 recommended)
- MongoDB running on `localhost:27017`
- Node.js & npm

## Getting Started

### Run the database

```
podman volume create aries_mongodb_data && podman volume create aries_mongodb_config

podman run -d \
  --name mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=admin \
  -v aries_mongodb_data:/data/db:Z \
  -v aries_mongodb_config:/data/configdb:Z \
  library/mongo:8.0.4
```

### Run self-hosted Traceway

Traceway Compose setup, persistent volumes, the default `http://localhost:8080`
URL, and Aries project credential wiring are documented in
[`backend/readme.md`](./backend/readme.md#run-self-hosted-traceway).

### Run Ollama for local LLM
```
#this model seems okay for 16GB GPU
ollama run gemma4:e4b-it-q8_0 

#start ollama, make it accessible for podman containers
OLLAMA_HOST=0.0.0.0:11434 OLLAMA_CONTEXT_LENGTH=64000 ollama serve

# stop ollama
sudo systemctl stop ollama


# openweb-ui
podman run -d \
  --name openwebui \
  --restart unless-stopped \
  -p 3030:8080 \
  -v openwebui-data:/app/backend/data \
  -e WEBUI_SECRET_KEY="$(openssl rand -hex 32)" \
  -e OLLAMA_BASE_URL=http://host.containers.internal:11434 \
  ghcr.io/open-webui/open-webui:main




```

### Run the Backend (Development)

```sh
cd ./aries/backend
./gradlew bootRun
```

### Run the Frontend

```sh
cd ./aries/frontend/ram
npm install
npm run dev
```

### Run the Seeder (Optional: Populate Database)

The seeder is a module of the backend. It inserts the users from
`backend/src/main/resources/seed/users.csv` and skips usernames that already exist.

```sh
cd ./aries/backend
./gradlew seedLocal          # local MongoDB (same URI as bootRunLocal), seeds, then exits
```

Against another environment, activate the `seed` profile next to that environment's profile, e.g.
`SPRING_PROFILES_ACTIVE=prod,seed java -jar aries-backend.jar`. Set `USERS_CSV_PATH`
(`classpath:` or `file:` location) to use a different CSV.

### Agentic module (Spring AI)

The `agentic` module (formerly the standalone `laura` project) answers questions through OpenAI
via Spring AI, checks each answer with a `RelevancyEvaluator`, and retries irrelevant answers
(`@Retryable`, up to 2 retries).

```sh
export SPRING_AI_OPENAI_API_KEY=sk-...   # without it the app starts, but /agentic/ask calls fail
curl -u <user>:<password> -H 'Content-Type: application/json' \
  -d '{"question":"How do I win at Catan?"}' http://localhost:8181/api/v1/agentic/ask
```

`SpringAiBoardGameServiceWireMockTests` runs against a WireMock stand-in for OpenAI.
`SpringAiBoardGameServiceTests` calls the real API and only runs when `SPRING_AI_OPENAI_API_KEY` is set.

## Project Structure

- `backend/` — Spring Boot WebFlux backend API, organised as a Spring Modulith:
  - `blog`: the main backend (`auth`, `post`, `user`, `security`, `aws`, `image`, `messaging`, `shared`).
    Its sub-packages are internal; only `blog.user` is exposed, as the `user` named interface
  - `seeder`: seeds users from CSV; may depend only on `blog :: user`
  - `agentic`: Spring AI / OpenAI features (formerly the `laura` project); depends on no other module
  - `ModularityTests` fails the build on module cycles or access to another module's internals, and writes
    module diagrams to `backend/build/spring-modulith-docs`
- `frontend/` — Next.js frontend app

---

## License

MIT License. See [LICENSE](./LICENSE) for details.
