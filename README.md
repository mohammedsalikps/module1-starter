# Reflection Platform — Module 1

An Android app and FastAPI backend for a career-direction reflection tool for students in India: the student responds to ambiguous images and open questions, and an AI pipeline mirrors back patterns that are grounded in the student's own quoted words.

> **Status: Slice 0 scaffold.** This repository holds the project foundation only: the backend skeleton with a health endpoint, an idle worker, an empty Android shell and the specifications. Sign-in, consent, session capture, the AI pipeline and reports are **planned, not implemented** — see [BUILD_PLAN.md](BUILD_PLAN.md).

## The idea

Most career tools score a student against a test. This one is designed as a mirror instead:

1. The student signs in and gives consent (under-18s go through a guardian consent branch).
2. They write free-text reflections on 8 ambiguous images and answer 9 open questions.
3. On submit, an asynchronous three-stage AI pipeline (safety screen → evidence extraction → report composition) produces a report.
4. Every insight must cite at least one verbatim quote from the student's own answers, and the student marks each insight as true, partly true or not true.

The product rules — no diagnostic language, evidence for every insight, no personal identifiers sent to the model — are written down in [CLAUDE.md](CLAUDE.md) and the specs in [docs/](docs).

## What exists today

| Area | State |
| --- | --- |
| Backend | FastAPI app factory, `/v1/health`, settings via `pydantic-settings`, error handlers, empty feature packages (`identity`, `consent`, `content`, `reflection`, `analysis`, `reports`, `events`, `admin`), Alembic initialised |
| Worker | Entry point that starts and idles; queue claiming is planned for a later slice |
| Android | Two Gradle modules (`:domain`, `:app`), Compose navigation with three placeholder graphs (onboarding, session, home) |
| Tooling | `docker-compose.yml` (PostgreSQL 16, API, worker), `ruff`, `pytest`, GitHub Actions workflow |
| Specifications | [Product spec](docs/01-product-spec.md), [system architecture](docs/02-system-architecture.md), [six-week build plan](BUILD_PLAN.md) |

## Planned architecture

```mermaid
flowchart LR
    App["Android app<br/>Kotlin · Jetpack Compose"] -->|"HTTPS, bearer token"| API["FastAPI<br/>modular monolith"]
    App -.->|"sign-in only"| Auth["Supabase Auth"]
    API -->|"verify token"| Auth
    API --> DB[("PostgreSQL 16")]
    DB -->|"job queue table"| Worker["Worker<br/>same image, other entry point"]
    Worker -->|"safety → evidence → report"| LLM["LLM provider<br/>behind a gateway"]
    Worker --> DB
```

Only the API, worker entry point, database container and Android shell exist so far; the arrows describe the design in [docs/02-system-architecture.md](docs/02-system-architecture.md).

## Technology

- **Backend:** Python 3.12+, FastAPI, SQLAlchemy 2.0, Alembic, Pydantic v2, PostgreSQL 16
- **Android:** Kotlin, Jetpack Compose, min SDK 26
- **Tooling:** Docker Compose, ruff, pytest, GitHub Actions

## Repository structure

```
backend/      FastAPI app (app/), Alembic migrations, prompts, schemas, tests
android/      :domain (pure Kotlin) and :app (Compose UI)
docs/         Product spec and system architecture
BUILD_PLAN.md Slice-by-slice plan with acceptance criteria
CLAUDE.md     Locked architecture and product rules for AI-assisted development
```

## Run locally

```bash
cp backend/.env.example backend/.env
docker compose up --build
```

The API answers at `http://localhost:8000/v1/health`.

`backend/.env.example` lists the two settings in use (`APP_ENVIRONMENT`, `DATABASE_URL`); the values there are local development defaults for the Compose database.

## Checks

```bash
cd backend
python -m pip install -e ".[dev]"
ruff check .
pytest
```

Build the Android debug APK with:

```bash
cd android && gradle --no-daemon :app:assembleDebug
```

CI runs the backend lint and tests and the Android debug build on every push to `main` and every pull request.

## How this project is developed

The project is built slice by slice with Claude Code, following the rules in [CLAUDE.md](CLAUDE.md) and the acceptance criteria in [BUILD_PLAN.md](BUILD_PLAN.md). AI-assisted commits carry a `Co-Authored-By: Claude` trailer and every change is reviewed by the maintainer.

## License

No license has been chosen yet; all rights reserved by the author until one is added.
