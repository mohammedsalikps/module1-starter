# 02 — System architecture (condensed from architecture Pass 2)

## Android

Modules: `:domain` (pure Kotlin: models, session state machine, validation,
report schema types) and `:app` (package-by-feature: onboarding, session,
report, home). MVVM + UDF: per screen one immutable UiState, sealed UiEvent,
ViewModel with StateFlow. Hilt DI. Compose Navigation, three graphs.
Room = source of truth for in-progress answers; WorkManager sync with
exponential backoff; reports cached after first load; Coil prefetches the
image pack at session start. Supabase Kotlin client for auth ONLY; all data
via our FastAPI with the Supabase JWT as bearer. No Firebase/GA SDK; Sentry
with sendDefaultPii=false.

## Backend

FastAPI modular monolith, Python 3.12. Packages: identity, consent, content,
reflection, analysis, reports, events, admin. Router → service → repository;
Pydantic v2 edges; SQLAlchemy 2.0 + Alembic. Jobs: Postgres queue table
claimed with `SELECT ... FOR UPDATE SKIP LOCKED`; worker = same image,
different entrypoint. No Redis/Celery. Supabase JWT verification via JWKS as
a dependency; provision users on first verified request. Rate limits: one
analysis per session, small daily session cap. `/v1` prefix.

## AI pipeline (three stages, each logged + versioned)

1. Safety screen — cheap structured call → none | moderate | acute. Acute
   sets safety_flag, withholds career sections, triggers resources pathway.
2. Evidence extraction — structured call producing themes/strengths/
   interests/growth signals, each with VERBATIM quotes in the student's
   original language + source artifact ids. Never fuse with composition.
3. Report composition — takes stage-2 evidence + profile band, composes the
   full report schema in the chosen report language, quotes stay verbatim.
   Age band selects tone variant (adult | minor).

Gateway: `AIProvider.complete_structured(request) -> StructuredResult`; one
hosted provider adapter first; provider selected by config. Idempotent runs:
retries attach attempts to the same analysis_run. Token usage + cost per
stage recorded.

Evals (`backend/evals/`): ~40 synthetic profiles (ages, languages, sparse vs
rich answers, distress cases). Automated checks: schema validity, evidence
coverage (every insight cites ≥1 artifact), banned-lexicon scan, language
correctness, length bounds. Gate on every prompt change.

## Memory rules

Layer 1: immutable artifact log. Layer 2: insights with evidence + resonance
(confirmed | partial | rejected). Policy: confirmed insights are eligible
context for future analyses; rejected insights are retained but never
re-asserted. Layer 3 (specified, not built): consolidated understanding doc
re-derived from confirmed insights. Enable pgvector extension day one; no
vector retrieval in MVP. Erasure cascades users → sessions → artifacts →
runs → reports → insights; soft-delete now, purge ≤30 days.

## Prompt architecture

Templates in `backend/prompts/`, YAML frontmatter (id, version, stage,
model defaults, changelog) + Jinja2 body. Shared partial `_hard_rules.j2`
included by every stage and both tone variants. Changes via PR gated by
evals; per-cohort activation flag; NO hot-editing in prod DB.
`banned_lexicon.txt` enforced in-prompt and post-generation.

## Database (Postgres 16)

users(id uuid PK, supabase_uid unique, status, created_at, deleted_at)
profiles(user_id PK/FK, name, age int, education_level, occupation,
  report_language, updated_at)  -- name never joins into analysis payloads
consents(id, user_id FK, consent_text_version, granted_at, revoked_at)
guardian_consents(id, user_id FK, guardian_contact_masked,
  guardian_contact_hash, method otp_sms|otp_email, consent_text_version,
  granted_at, revoked_at)
content_packs(id, kind image_set|question_set, version int, status
  draft|active|retired, payload jsonb, created_at)
sessions(id, user_id FK, image_pack_id FK, question_pack_id FK, state
  in_progress|submitted|analyzing|complete|withheld|failed, created_at,
  submitted_at)
session_answers(id, session_id FK, seq int, kind image|question,
  prompt_ref, draft_text, updated_at, unique(session_id, seq))
artifacts(id uuid, user_id FK, session_id FK, type image_response|
  question_response|resonance_feedback, seq int, payload jsonb, created_at)
  -- append-only: trigger rejects UPDATE/DELETE except purge job
analysis_jobs(id, session_id FK, status queued|running|succeeded|failed,
  attempts int, locked_by, locked_at, run_after)
analysis_runs(id, session_id FK, job_id FK, input_artifact_ids uuid[],
  prompt_versions jsonb, model_ids jsonb, token_usage jsonb, cost_micros,
  safety_flag none|moderate|acute, status, started_at, finished_at)
reports(id, session_id FK, analysis_run_id FK, schema_version, language,
  payload jsonb, withheld_sections text[], created_at)
insights(id, report_id FK, category, claim text, evidence jsonb
  [{artifact_id, quote}], display_order int, resonance null|true|partial|
  false, resonance_comment, resonance_at)
events(id, user_id nullable FK, name, props jsonb, created_at)
  -- service layer refuses writes for minor accounts

Every repository method requires user_id; a test suite asserts no unscoped
query path exists. Report payload must validate against
`backend/schemas/report_schema.json`.

## API (/v1, Supabase JWT bearer, error envelope {code, message, retriable})

POST   /v1/me/bootstrap
GET    /v1/me/profile          PUT /v1/me/profile
POST   /v1/me/consent
POST   /v1/consents/guardian/request
POST   /v1/consents/guardian/verify
GET    /v1/content/packs/active
POST   /v1/sessions
GET    /v1/sessions/{id}
PUT    /v1/sessions/{id}/answers/{seq}     # idempotent draft upsert
POST   /v1/sessions/{id}/submit            # freeze + enqueue → 202
GET    /v1/sessions/{id}/status            # client polls every 3s
GET    /v1/reports/{id}
POST   /v1/insights/{id}/resonance
POST   /v1/events                          # batched
DELETE /v1/me                              # 202, soft-delete, purge ≤30d
POST   /v1/admin/content-packs             # service token
POST   /v1/admin/content-packs/{id}/activate
POST   /v1/admin/pipeline/pause            # kill switch

Resume = GET session → land on first missing seq. Submit carries an
idempotency key. Bootstrap returns profile status, active pack versions,
feature flags.
