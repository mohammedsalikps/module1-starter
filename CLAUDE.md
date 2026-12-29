# CLAUDE.md — Module 1: Reflection Platform

Read this file fully before writing any code. It encodes locked architecture and
product decisions. Do not deviate from them without asking the human first.

## What this project is

An Android app + FastAPI backend for students in India. Flow: sign in → consent
(guardian OTP consent branch for under-18) → profile → 8 ambiguous-image
reflections (free text) → 9 reflection questions → review → submit → async AI
analysis → evidence-grounded report → per-insight resonance feedback.

Full specs live in `docs/`. The build sequence lives in `BUILD_PLAN.md`.
Implement one slice at a time. Always plan before implementing.

## Locked tech stack

- Android: Kotlin, Jetpack Compose, min SDK 26. Two Gradle modules only:
  `:domain` (pure Kotlin, zero Android imports) and `:app`.
- Backend: Python 3.12, FastAPI, SQLAlchemy 2.0, Alembic, Pydantic v2,
  pydantic-settings, PostgreSQL 16.
- Auth: Supabase (Google Sign-In + email OTP). The app talks ONLY to our
  FastAPI; Supabase is auth-only. Backend verifies Supabase JWTs via JWKS.
- Async jobs: Postgres-backed queue table claimed with
  `SELECT ... FOR UPDATE SKIP LOCKED` by a worker process (same Docker image,
  different entrypoint). NO Redis. NO Celery. Do not introduce them.
- No Kubernetes, no microservices, no message broker. Modular monolith.
- No Firebase/Google Analytics SDK. Analytics are first-party events posted to
  our own `/v1/events` endpoint only.

## Non-negotiable product rules

1. NO DIAGNOSIS. The system never uses clinical or psychological-disorder
   vocabulary anywhere in prompts or generated reports. The banned lexicon is
   `backend/prompts/banned_lexicon.txt` and is enforced (a) inside prompts and
   (b) as a post-generation validation check. Both, always.
2. EVIDENCE RULE. Every insight in a report must cite at least one verbatim
   quote from the student's own answers, with the source artifact id. Quotes
   stay in the student's original language.
3. PII FIREWALL. The student's name and contact details are NEVER included in
   any LLM payload. The analysis context assembler has no access to the name
   column by construction. Only age band + education context + answers go out.
4. ARTIFACT IMMUTABILITY. While a session is in progress, answers are mutable
   drafts in `session_answers`. At submit they freeze into append-only
   `artifacts`. Artifacts are never updated or deleted except by the erasure
   purge job. Enforce with a DB trigger, not convention.
5. MINOR MODE (under 18): guardian OTP consent required before the session can
   start; first-party analytics events are refused server-side for minor
   accounts; report composition uses the minor tone variant ("directions to
   explore" framing, never identity-verdict phrasing). India DPDP applies.
6. SAFETY PATHWAY. The safety screen stage runs before analysis. `acute`
   distress → career-direction sections are withheld, report state `withheld`,
   client shows supportive resources. Never compose career verdicts over
   distress signals.
7. PROMPTS ARE CODE. Templates live in `backend/prompts/` with YAML
   frontmatter (id, version, stage). Every analysis run records exact template
   versions and model ids used. No mechanism may exist to edit prompts in the
   production database.

## Backend conventions

- Package layout (each package owns its tables; routers never import another
  package's repositories):
  `identity/ consent/ content/ reflection/ analysis/ reports/ events/ admin/`
- Layering: router → service → repository. Pydantic models at the edges.
- Every repository method takes `user_id` as a required parameter. Ownership
  filtering is structural. A test asserts no unscoped query path exists.
- All routes under `/v1`. Error envelope: `{code, message, retriable}`.
- Submission endpoints accept an idempotency key. Analysis retries attach new
  attempts to the same run — a session can never yield two reports.
- Migrations via Alembic, one per slice, reversible.
- Lint/format: ruff. Tests: pytest + httpx AsyncClient. Write tests with the
  code, not after the slice.

## Android conventions

- MVVM, unidirectional data flow. Per screen: one immutable `UiState` data
  class, a sealed `UiEvent`, ViewModel exposing `StateFlow`.
- Hilt for DI. Compose Navigation, three graphs: onboarding, session, home.
- Room is the single source of truth for in-progress answers. Write locally
  first; a WorkManager job syncs drafts with exponential backoff. The UI never
  blocks on the network except final submit.
- Networking: Retrofit + OkHttp + kotlinx.serialization.
- Images via Coil; prefetch the full image pack at session start.
- Sentry with `sendDefaultPii = false`. No other third-party data SDKs.
- All user-facing strings in resources (English now; Kannada/Hindi later).

## Working style for Claude Code sessions

- Plan first, then implement. Show the plan before writing code on each slice.
- Small commits with clear messages, one concern per commit.
- When a spec detail is ambiguous, ask; do not invent product behavior.
- Run the eval harness (Slice 4 onward) on any prompt or schema change.
- Never weaken rules 1–7 above to make a test pass.
