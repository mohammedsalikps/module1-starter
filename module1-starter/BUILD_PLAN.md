# BUILD_PLAN.md — Module 1 MVP, six weeks, vertical slices

## Kickoff prompt (paste this as your first message in Claude Code)

> Read CLAUDE.md fully, then docs/01-product-spec.md and
> docs/02-system-architecture.md. Then open BUILD_PLAN.md and implement
> Slice 0 only. Plan first: show me your plan for the slice before writing
> any code. Follow every convention in CLAUDE.md, write tests alongside the
> code, stop when the slice's acceptance criteria pass, and summarize what
> you built.

For every later slice, the message is simply: "Implement Slice N from
BUILD_PLAN.md. Plan first." Review the plan, then let it run.

## Slice 0 — Scaffolding (target: days 1–2)

Backend skeleton with the package layout from CLAUDE.md, health endpoint,
pydantic-settings config, Alembic initialized, docker-compose with Postgres 16
and the app + worker entrypoints, ruff + pytest wired, GitHub Actions running
lint and tests. Android project with `:domain` and `:app`, Hilt, Compose
Navigation with the three empty graphs, CI building a debug APK.

Done when: `docker compose up` serves `/v1/health`; `pytest` and `ruff` pass
in CI; the Android app builds and shows a placeholder screen per graph.

## Slice 1 — Identity and consent (days 3–6)

Supabase JWT verification dependency (JWKS), user provisioning on first
request, `POST /v1/me/bootstrap`, profile GET/PUT, self-consent recording with
consent-text versioning, and the guardian branch: `consents/guardian/request`
(OTP via a pluggable sender interface, stub implementation logging the code)
and `consents/guardian/verify`. Android: auth via Supabase SDK, consent
screen, profile form, age-branch routing to the guardian consent screen.

Done when: an 18+ test user reaches "ready for session"; an under-18 test user
cannot create a session until guardian consent is verified; consent rows carry
version + timestamps; all covered by API tests.

## Slice 2 — Content packs (days 6–8)

`content_packs` table, admin create/activate endpoints behind a service token,
`GET /v1/content/packs/active`, and a seed script loading image-set v1 (8
placeholder image URLs + metadata) and question-set v1 (the 9 questions from
docs/01). Android: pack fetch on session start, Coil prefetch.

Done when: activating a new pack version changes what a fresh session serves,
with no client change.

## Slice 3 — Session capture (days 8–13)

Sessions with pinned pack versions, draft answer autosave
(`PUT /v1/sessions/{id}/answers/{seq}`, idempotent upsert), resume via session
GET, review, and submit → freeze drafts into append-only artifacts (DB trigger
blocking artifact UPDATE/DELETE) → enqueue analysis job → 202. Android: the 8
image screens and 9 question screens with Room-first autosave, WorkManager
sync, resume-at-first-gap, review screen, submit with idempotency key,
offline queue behavior.

Done when: kill the app mid-session and resume exactly; toggle airplane mode
and lose nothing; after submit, artifacts exist, are immutable, and match the
drafts; a second submit with the same idempotency key is a no-op.

## Slice 4 — Analysis pipeline (days 13–20)

The Postgres job queue + worker loop, the AI gateway interface with one hosted
provider adapter using enforced structured output, the three stages (safety
screen → evidence extraction → report composition) with per-stage prompt
versions, token/cost recording, one automatic retry on schema failure, the
`withheld` pathway for acute safety flags, status polling endpoint, and the
kill switch. Plus the eval harness: ~40 synthetic profiles under
`backend/evals/`, checks for schema validity, evidence coverage, banned
lexicon, language correctness; runnable as `make evals` and in CI on prompt
changes.

Done when: a submitted seed session produces a schema-valid report end to end
against the real provider in a dev environment; a distress-case synthetic
profile produces `withheld`; evals pass; every run row shows prompt versions,
model id, tokens, cost.

## Slice 5 — Report and resonance (days 20–26)

Report retrieval, insight rows with evidence, resonance endpoint writing a
feedback artifact and caching the value on the insight. Android: the report
screens per docs/01 (sections, tappable evidence sheets showing the original
answer, resonance controls), report caching in Room, the home/library screen.

Done when: a student can read the full report offline after first load, tap
any insight to see their own quoted answer, and mark resonance; feedback
artifacts appear in the artifact log.

## Slice 6 — Rights, events, hardening (days 26–32)

`DELETE /v1/me` with soft-delete + purge job (cascade per docs/02), first-party
`/v1/events` with server-side refusal for minor accounts, rate limits (one
analysis per session, daily session cap), Sentry wiring both sides, load
smoke-test of the queue, and a pass of the ownership-scoping test suite.

Done when: erasure removes every user row within the purge job run; a minor
account's events are refused; unscoped-query test suite passes.

Remaining days are beta polish, real image pack integration, and Play Console
submission — human tasks, tracked outside this file.
