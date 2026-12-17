# Hookline: project log

Why Hookline is built the way it is, the rules I follow, and the problems I solved.
**Hookline** delivers other companies' events to the URLs their customers registered, as signed webhooks, with retries, an audit trail and replay.

**Jump to:** [How to use](#how-to-use-this-file) · [The app](#the-app) · [Coding rules](#coding-rules) · [Design decisions](#design-decisions) · [Database principles](#database-principles) · [Design patterns](#design-patterns) · [Issues](#issues-i-faced) · [Open questions](#open-questions)

## How to use this file

Spend 5 minutes on it at the end of a build day, before the last commit.

| What happened today | Where it goes |
|---|---|
| I chose one option over another | Design decisions (a big one also gets an ADR in `docs/adr/`) |
| I broke something on purpose and fixed it | One row in `docs/experiments.md`; a surprise also goes under Issues |
| I got stuck for 30+ minutes, or fixed a bug that surprised me | Issues |
| I used a pattern or database principle for the first time | Change its status to **Used** and link the code |

- **Only write what really happened.** Numbers must be measured.
- Never delete an old decision. Mark it "Replaced by R…", so the history stays.
- This repo is public: no passwords, keys, tokens, webhook secrets or private details.

## The app

Companies (**tenants**) send Hookline their events, such as `invoice.paid`. Hookline delivers each one as a signed HTTP request to every URL (**endpoint**) that subscribed to it, and keeps trying when the endpoint is slow or down. Every try is recorded, and a failed delivery can be replayed. It's what Stripe and GitHub do for their own webhooks, built as a service.

| Word | What it means in Hookline |
|---|---|
| Tenant | A company that uses Hookline to send its webhooks |
| Endpoint | A URL a tenant registered to receive events |
| Subscription | Which event types an endpoint receives, such as `invoice.paid` |
| Event | One thing that happened, sent by a tenant to `POST /v1/events` |
| Delivery | One event on its way to one endpoint |
| Attempt | One HTTP try of a delivery; a delivery may need several |

| Part | Built with | Arrives |
|---|---|---|
| ingest-service: endpoints, events, idempotency keys, replays | Java, Spring Boot, Postgres | Day 1 (16 Dec) |
| dispatcher-service: signs and sends, retries, per-endpoint circuit breakers | Java, Spring Boot | Day 5 (21 Dec) |
| delivery-log-service: searches attempts, shows dead letters (read-only) | Java, Spring Boot | Day 6 (22 Dec) |
| billing-service: usage, plan-upgrade saga, invoices | Java, Spring Boot, AWS Lambda | 11–16 Jan (invoices 18–23 Jan) |
| gateway-service: token check, per-tenant rate limits, routing | Spring Cloud Gateway, Redis | Day 14 (2 Jan) |
| insights-service: Hookline AI. Health summaries, failure explanations, runbook answers, and an agent that suggests replays | Spring AI, Ollama, pgvector | Day 19 (8 Jan); runbooks and the agent 28–30 Jan |
| Event pipeline: outbox → Debezium → Kafka | Kafka, Debezium | Days 15–16 (4–5 Jan) |
| Dashboard | Angular (`ui/`) | Day 2 (17 Dec) onward |

"Day N" means a day of the 20-day Java plan (16 Dec – 9 Jan) in my study roadmap.

**Status:** chosen on 14 Dec 2026 (R1). First code: Wed 16 Dec.

**Goal:** the whole flow works by Sat 9 Jan, with five services: log in on the dashboard, add an endpoint, send events, break the endpoint, fix it, replay. All six services, AWS, Kubernetes and the rest of Hookline AI by the end of January.

**The limit:** before an offer, Hookline stays this size: six services, one region, sample tenants, a fake payment provider (WireMock), and test endpoints I own.

**Learning comes first:** if a day runs over, skip that day's Break → fix and do it in January. Never drop a service or a topic.

**Later list (after an offer):** a portal for tenants' customers, real payments, more regions, ordering guarantees for every endpoint, a schema registry in the main path.

## Coding rules

**How I work**
1. Claude writes Java code where I ask it to (R4, carried over from Wearabouts D17). Since 15 Dec that's most of it (R18). I read and run every line, type the day's key part myself, and rebuild the week's main ones on Sundays. Claude builds most of the Angular dashboard as small pull requests: I read, run and explain each one, and type one key part.
2. Stuck for 30 minutes: read the whole error, print the real values, then ask for a hint, not the code.
3. One feature branch and one pull request per feature, named for what it adds, e.g. `feature/events-api`. No days or dates in branch names. Short commit messages ("Add events API").
4. Finish one feature, with its tests, before starting the next.
5. Keys and secrets live in `.env`, and `.env` is never committed. Docker ports bind to `127.0.0.1` only.
6. Every Break → fix gets a row in `docs/experiments.md`, with the number before and after.

**Java** *(suggested; edit to taste)*

7. Each layer has one job: the controller handles HTTP, the service holds the rules, the repository talks to the database.
8. The API sends and receives DTOs (records), never database entities.
9. Constructor injection only.
10. Check input at the edge with `@Valid`. Handle errors in one place, with `ProblemDetail`.
11. Never swallow an exception with an empty `catch`.
12. **Every query is filtered by tenant.** A missing tenant filter is a security bug, not a style issue.
13. Names say what things are. One method does one thing.
14. Comments explain *why*. The code already shows *what*.

**Angular** *(suggested)*

15. Components show things. Services call the API.
16. No `any` type. Every API response has an interface.
17. Every screen handles loading, empty and error.

## Design decisions

**Status:** *Decided* = agreed. *Proposed* = suggested, not confirmed yet. *Later* = after an offer. *Replaced* = changed later. Decision ids start with R because the project was first called Relay.

| # | Decision | Why | What we didn't pick | Status |
|---|---|---|---|---|
| R1 | Hookline replaces Wearabouts as the main project (14 Dec 2026) | Its hard parts are the backend topics postings ask for (retries, idempotency, Kafka, security, resilience), and each can be broken and fixed on purpose with the 60-day sheet | Keep Wearabouts as the main project (it's paused: Wearabouts D23) | Decided |
| R2 | Build all six services, plus the Kafka pipeline | Each service teaches a topic interviews ask about (gateway, saga, Spring AI) | Three services, the rest as reading | Decided |
| R3 | The roadmap sets the order and the dates; the experiments come from the 60-day sheet and are written out in the roadmap's build guide | One plan, no second schedule | Following the sheet's day order | Decided |
| R4 | Claude writes Java code where I ask; I rebuild the key parts by hand | Gets Hookline working on time while I still learn the code (Wearabouts D17) | Writing every Java file myself first | Decided |
| R5 | One Maven repo with modules: `hookline-domain`, then one module per service | One build, shared types, one CI file | One repo per service | Decided |
| R6 | At first the services share one database, and the dispatcher polls it with `FOR UPDATE SKIP LOCKED`. Days 15–16 move to Kafka and a database per service | I feel the problem before the fix, and get a before/after story | Kafka from the start | Decided |
| R7 | The tenant comes from an `X-Tenant-Id` header at first, then only from the Keycloak token (Day 11) | Security is Day 11's topic; the header keeps every query tenant-scoped until then | Security from day one | Decided |
| R8 | `POST /v1/events` returns 202 and needs an `Idempotency-Key`, unique on (tenant, key) | Delivery happens later; senders retry after timeouts | 201, and no key | Decided |
| R9 | `delivery_attempts` is insert-only | Full history for replay and audit; in Postgres every update leaves a dead row version | One status row per delivery, updated in place | Decided |
| R10 | Delivery guarantee: at-least-once, with a stable `webhook-id` | Exactly-once to someone else's HTTP endpoint is impossible; customers drop duplicates by id | Promising exactly-once | Decided |
| R11 | Signing follows Standard Webhooks (`webhook-id`, `webhook-timestamp`, `webhook-signature`) | A published spec, so customers can use existing verifiers | My own header format | Decided |
| R12 | Only ingest-service writes events, deliveries and replays; delivery-log-service is read-only | One writer for each table | Replays written by delivery-log | Decided |
| R13 | The gateway uses Spring Cloud Gateway's WebFlux variant | Its Redis rate limiter is documented there; the MVC variant uses Bucket4j | The MVC variant | Decided |
| R14 | Group id `com.hookline`, and one package per feature inside each service | Same reasons as Wearabouts D18 | Package by layer | Decided |
| R15 | The name is **Hookline** (it was Relay until 14 Dec 2026) | Meta has a well-known JavaScript library called Relay (for GraphQL), so the old name was hard to search for and easy to confuse. Hookline: webhook, plus "hook, line and sinker" | Keeping Relay | Decided |
| R16 | Hookline AI becomes a small failure explainer inside insights-service, written mostly by Claude. The bigger AI project is separate: Faulthound (15 Dec 2026) | The Python agent would have waited for three services; now both projects can grow on their own | A Python agent in its own repo that calls Hookline's APIs and replays deliveries | Replaced in part by R17: Faulthound stays separate, but Hookline AI is bigger again |
| R17 | Hookline AI is Java with Spring AI, inside insights-service: the failure explainer, runbook answers with sources (pgvector), an agent that looks things up through tool calling, and a test set with prompt injection (15 Dec 2026) | One service, one language, and it shows Java + AI together. Local models only, so it's free | A separate Python service. Also left out: reranking, hybrid search, long-term memory and an MCP server, which Faulthound covers | Decided |
| R18 | Claude writes most of the Java, one pull request a day, beside 4 hours of theory. I type one key part a day. billing-service comes after Day 20, together with AWS (15 Dec 2026) | Five services by 9 Jan, while I still learn every topic. Billing's invoices need Lambda anyway | Writing it all myself by 20 Feb; dropping a service | Decided |
| R19 | The agent only suggests a replay. Nothing is sent until an admin clicks Approve, and the replay uses that admin's own token (15 Dec 2026) | A model can be tricked by text in a customer's error body, so it must not be able to act | Giving the model a `replay` tool | Decided |
| R20 | Dashboard look: neutral greys and one deep teal accent (`#0F5C6E`). Green, amber and red only for delivery status. IBM Plex Sans, with IBM Plex Mono for ids and JSON (15 Dec 2026) | Color carries meaning, so a failed delivery stands out, and ids are easy to read | White with indigo and the Inter font, which looks like every generated dashboard | Decided |

For a bigger decision, add a full entry under the table, or an ADR in `docs/adr/`:

```
### R<next number>: <the decision, in one line> (YYYY-MM-DD)
- Problem:
- Options I looked at:
- What I chose and why:
- The downside I accept:
- How I tested it (numbers before → after):
- Link (pull request):
```

## Database principles

**Planned** until the code exists.

| Principle | In plain words | Where in Hookline | Status |
|---|---|---|---|
| Normalization | Store each fact once | A tenant's name lives in `tenants`, not in every endpoint | **Used**: [tables](ingest-service/src/main/resources/db/changelog/001-create-tables.sql) |
| Keys and constraints | The database also refuses bad data | `subscriptions` unique on (endpoint, event type); `events` unique on (tenant, idempotency key); a check on `status` | **Used**: [tables](ingest-service/src/main/resources/db/changelog/001-create-tables.sql); the event key is used from Day 3 |
| Transaction | All the steps succeed, or none do | An event and its deliveries are saved together | Planned, Day 3 |
| Avoiding N+1 | Don't run one extra query per row | Endpoints loaded with their subscriptions | Planned, Day 2 |
| Optimistic locking | If two people change the same row, the second is told to retry | `Endpoint.version` with `If-Match` → 412 | Planned, Day 2 |
| Versioned schema changes | Every table change is a Liquibase changeset; a merged one is never edited | All tables | **Used**: [changelog](ingest-service/src/main/resources/db/changelog/db.changelog-master.yaml) |
| Insert-only history | Never update a history row; add a new one | `delivery_attempts` | Planned, Day 5 |
| Composite index | One index on the columns a query filters and sorts by, in that order | `(endpoint_id, attempted_at DESC)` | Planned, Day 6 |
| Keyset paging | "After this row", not "skip N rows" | The delivery-log search | Planned, Day 6 |
| A table as a queue | Workers take rows other workers haven't locked | The dispatcher's `FOR UPDATE SKIP LOCKED` | Planned, Day 5 |
| Transactional outbox | Save the message in the same transaction as the data | ingest's outbox table, read by Debezium | Planned, Day 15 |
| Database per service | Each service owns its tables | delivery-log and billing get their own databases | Planned, Day 16 |

## Design patterns

Use a pattern only when it solves a real problem here. **Planned** until then.

| Pattern | The problem it solves | Where in Hookline | Status |
|---|---|---|---|
| Value object | Ids and URLs passed as plain strings get mixed up or spelled two ways | `TenantId`, `EndpointId`, `EndpointUrl` records in `hookline-domain` | **Used**: [EndpointUrl](hookline-domain/src/main/java/com/hookline/domain/EndpointUrl.java) |
| Layered architecture | Mixed-up code is hard to change and test | Controller → service → repository in each service | **Used**: [endpoint package](ingest-service/src/main/java/com/hookline/ingest/endpoint/) |
| Repository and DTO | Database code and internal fields stay out of the API | `EndpointRepository`; request and response records | **Used**: [EndpointRepository](ingest-service/src/main/java/com/hookline/ingest/endpoint/EndpointRepository.java) |
| Idempotency key | A retried request must not do the work twice | `POST /v1/events` | Planned, Day 3 |
| Sealed result type | Every outcome must be handled, checked by the compiler | `DeliveryResult` (`Delivered`, `Retryable`, `Permanent`) | Planned, Day 5 |
| Auto-configuration | The same setup copied into every service drifts apart | `hookline-starter` | Planned, Day 8 |
| Interceptor | Don't repeat login-token code in every call | Angular HTTP calls | Planned, Day 11 |
| Saga (orchestrated) | Several services must all succeed, or undo what they did | billing's plan upgrade | Planned, 11–16 Jan |
| API gateway | Every service checking tokens and limits on its own | gateway-service | Planned, Day 14 |
| Cache-aside | The same slow read again and again | Endpoint settings in Redis | Planned, Day 17 |
| Circuit breaker and bulkhead | One failing endpoint or noisy tenant slows everyone | Per endpoint and per tenant in the dispatcher | Planned, Day 17 |
| Publish/subscribe with retry and dead-letter topics | Slow or failing work blocks everything behind it | `hookline.events`, `hookline.deliveries`, `hookline.attempts` | Planned, Days 15–16 |

## Issues I faced

Newest first.

```
### YYYY-MM-DD: <what went wrong, in one line>
- What I saw (the real error message):
- What I tried that didn't work:
- The real cause:
- The fix (link):
- What I learned:
```

## Open questions

- [x] Are R3 and R5–R14 OK? Yes: all approved on 14 Dec.
- [x] The dashboard's colors and fonts: teal accent and IBM Plex (R20).
- [x] Side project on Sun 20 Dec: the PR review bot, tried on a Hookline pull request.
- [x] The name: renamed to Hookline on 14 Dec, before the repo went public (R15).
