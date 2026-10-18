# Match-Me Web

A dog adoption matching app: adopters are matched with shelter dogs based on lifestyle and needs, can connect, and chat in real time. //Kood match-me project.

## Project overview

TODO: short description, the two roles (adopter and dog), and how matching works.

## Tech stack

| Part | Technology | Version |
| --- | --- | --- |
| Backend | Java + Spring Boot | Java 21, Spring Boot 4.1.1 |
| Frontend | Next.js + TypeScript + Tailwind CSS + shadcn/ui | Node 24 LTS, Next.js 16.4.1, Tailwind v4, TypeScript strict |
| Database | PostgreSQL (with PostGIS) in Docker | PostgreSQL 17, PostGIS 3.5 |

## Setup and installation

You need: Git, Java 21, Node.js 24 LTS and Docker Desktop.

1. Clone the repo and go into the folder.
2. Copy `.env.example` to `.env` in the repo root and change the values:

```bash
   cp .env.example .env                  # Windows: Copy-Item .env.example .env
```

3. Copy `frontend/.env.local.example` to `frontend/.env.local`:

```bash
   cp frontend/.env.local.example frontend/.env.local   # Windows: Copy-Item frontend\.env.local.example frontend\.env.local
```

4. Make sure Docker Desktop is running, then start the database (from the repo root):

```bash
   docker compose up -d
   docker compose ps
```

   Wait until the database shows `healthy`. It runs on port **5433** (not the default 5432), so it doesn't clash with a local PostgreSQL.

    **Apple Silicon Macs (M1 and newer):** If `docker compose up -d` fails with "no matching manifest for linux/arm64/v8", run this once in the same terminal first, then run the compose command again:

```bash
   export DOCKER_DEFAULT_PLATFORM=linux/amd64
```

5. Start the backend in a new terminal:

```bash
   cd backend
   sh mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

   We use `sh mvnw` because `./mvnw` can fail with "permission denied" on some systems. The backend runs on http://localhost:8080. On first start it creates the `matching` schema and tables.

6. Start the frontend in another terminal:

```bash
   cd frontend
   npm install
   npm run dev
```

   The frontend runs on http://localhost:3000.

Stop the database with `docker compose down` (your data is kept).

### Reset and test data

TODO: the commands to drop the database and to load 100+ fictitious users (two separate steps).

## Usage guide

TODO

### How to test matching

TODO: matches are between an adopter and a dog. Example good pair and poor pair to create in an empty system.

## Notes

- Dog profiles are visible only when recommended, requested or connected, because the assignment requires it.
- Each dog is its own account in this version; on a real adoption platform, dogs would be listings owned by shelters.

## Extra and bonus features

TODO