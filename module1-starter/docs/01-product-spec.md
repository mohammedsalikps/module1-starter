# 01 — Product spec (condensed from architecture Pass 1)

## Vision and principles

A career-direction reflection app for students in India. Not a test, a
mirror: the student expresses themselves through 8 ambiguous illustrated
images and 9 open questions; the AI mirrors back patterns with evidence from
their own words, then grows career directions from who they demonstrably are.

Principles: (1) evidence over inference — no insight without the student's
quoted words behind it; (2) reflection, not diagnosis — no clinical language
ever; (3) the user owns the data — consent, deletion, export are first-class;
(4) every interaction deepens understanding — resonance feedback is the moat.

North star: insight resonance rate (target ≥70% of insights marked true).
Guardrail: session completion rate.

## Scope

MVP (6 weeks): Android API 26+; Google Sign-In + email OTP; DPDP consent flow;
profile capture with an age BRANCH (no gate — under-18 routes through guardian
OTP consent, then proceeds); 8-image session; 9 questions; server-managed
versioned content packs; one LLM provider behind a gateway; async analysis;
schema-validated structured report; evidence-linked insights with resonance
feedback; report library; account deletion; English UI, answers in any
language, report in the student's chosen language. Capped free beta.

Fast-follow: payment unlock (Razorpay), shareable strengths card, day-30
follow-up reflection, Kannada + Hindi UI, data export.

Out of MVP: voice, chat, iOS/web, self-hosted models, institutional
dashboards, notifications engine, long-term memory beyond artifacts+feedback.

Permanent non-goals: psychometric/clinical claims, stream-selection
guarantees, comparing students to each other.

## The 9 reflection questions (question-set v1)

1. What did you want to become when you were a child?
2. What do you do now?
3. What are your hobbies?
4. What are your passions?
5. What interests you?
6. What motivates you?
7. What do you want to achieve in life?
8. What frustrates you?
9. What kind of life do you want?

## Functional requirements

Identity and onboarding
- FR-1 Sign in with Google (primary) or email OTP; account required before a
  session (enables data rights + cross-device resume).
- FR-2 Plain-language consent screen; acceptance recorded with timestamp and
  consent-text version.
- FR-3 Profile capture: name, age, education level, course/occupation, report
  language. Age under 18 routes to the guardian consent flow (OTP to a
  guardian's phone/email; consent recorded, versioned, revocable). No user is
  blocked by age; minors proceed after guardian consent.

Reflection session
- FR-4 Image and question sets served as versioned content packs; content
  changes never require an app release.
- FR-5 Eight images sequentially, free-text answers; soft nudge under ~10
  chars; skips allowed but flagged to analysis.
- FR-6 Every answer autosaves immediately (local + server); sessions resume
  across restarts and devices at the exact next unanswered screen.
- FR-7 Nine questions, one per screen, same autosave semantics.
- FR-8 Review screen before submit; any answer editable.
- FR-9 Offline capture: answers queue locally and sync when online; only final
  submission requires connectivity.

AI analysis
- FR-10 Submission enqueues an async job with honest progress states.
- FR-11 Every run records input artifact ids, prompt versions, model id,
  token usage, latency, cost.
- FR-12 Output must conform to the report JSON schema, validated server-side;
  one automatic retry on schema failure, then a readable error state.
- FR-13 Pseudonymisation: name/contact never sent to the model provider.
- FR-14 Safety screen before analysis; acute distress signals → career
  sections withheld, supportive message with Tele-MANAS (14416) and iCall
  resources shown instead.

Report
- FR-15 Sections: summary, observed patterns, strengths, growth
  opportunities, interests, career suggestions, learning recommendations,
  reflection questions, roadmap. Rendered natively from the schema.
- FR-16 Every insight shows evidence — the student's quoted phrases, tappable
  to reveal the full original answer.
- FR-17 Career suggestions capped at 3–5, each with "why this fits you"
  evidence and one concrete first step. Direction, never prescription.
- FR-18 Per-insight resonance feedback (true / partly / not really + optional
  comment), stored as feedback artifacts.
- FR-19 Reports persist in an in-app library, readable offline once loaded.

Data rights and operations
- FR-20 Account deletion: immediate soft-delete, hard purge within 30 days,
  confirmation sent. Schema supports JSON export from day one.
- FR-21 Admin: upload content packs, activate versions per cohort.
- FR-22 Pipeline kill switch: provider degradation holds submissions in queue
  with honest status, never errors.

## Non-functional requirements (summary)

Cold start <2.5s on 2GB devices; autosave <100ms perceived; analysis p90
<90s; APK <25MB; no data loss on crash; idempotent retried jobs; comfortable
to 10K MAU on one Postgres + one app server; TLS everywhere, encryption at
rest, row-ownership on every query; DPDP consent records, pseudonymised LLM
calls, data minimisation, India-region hosting; per-report LLM cost
instrumented (target <₹10, alert at 2×); every report traceable to artifacts
+ prompt versions + model; TalkBack + font scaling on the core flow; all
strings externalised.

Minor mode additionally: guardian consent gate before session start, no
behavioural analytics (server refuses events), report tone variant with
exploration framing.

## User flow (linear spine)

Sign in → consent → profile (age branch: under-18 → guardian OTP consent) →
images 1–8 → questions 1–9 → review → submit → analysing (poll) → report →
resonance → home/library. Exception paths: distress → resources; resume at
first gap; offline queue.

## Domain model / information architecture

User, Profile; ContentPack (image_set | question_set, versioned);
ReflectionSession (in_progress → submitted → analyzing → complete | withheld
| failed); SessionAnswer (mutable drafts); Artifact (append-only, typed:
image_response | question_response | resonance_feedback; common envelope +
JSONB payload); AnalysisRun (prompt versions, model id, cost, safety flag);
Report (schema-versioned payload); Insight (category, claim, evidence
artifact refs, resonance).

Insight categories (fixed): theme, strength, growth_area, interest,
career_direction, learning_recommendation, reflection_prompt.

Binding rules: artifacts are immutable; insights are derived and re-derivable
from artifacts + prompt version; feedback is itself an artifact.
