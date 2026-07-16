# Technical Overview

## Architecture

```mermaid
flowchart LR
    subgraph Public
      A[POST /appeals] --> B[(internet_db)]
    end

    subgraph Backend[Spring Boot]
      B -.->|SyncJob, every 5 min| C[(intranet_db)]
      D[Staff React app] -->|GET /api/appeals| C
      D -->|POST /api/appeals/id/respond| C
      E[AutoCloseJob, daily] --> C
    end
```

Two separate JPA persistence units / H2 datasources, wired in
`config/InternetDataSourceConfig` and `config/IntranetDataSourceConfig`.
They are never joined in a query or a shared transaction - the only bridge
between them is `SyncJob`, which reads one and writes the other.

## Databases

### `internet_db` (public-facing, source of truth for new appeals)

Table `appeal`:

| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK, auto-increment | |
| customer_name | VARCHAR | |
| subject | VARCHAR | |
| message | VARCHAR(4000) | |
| submitted_at | TIMESTAMP | |

Written only by `POST /appeals`. Never updated afterwards.

### `intranet_db` (staff workflow)

Table `appeal`:

| Column | Type | Notes |
|---|---|---|
| id | BIGINT, PK | **not** auto-generated - set explicitly by SyncJob to match the source row's id in internet_db. This is the link between the two tables (no cross-datasource FK is possible). |
| customer_name | VARCHAR | copied at sync time |
| subject | VARCHAR | copied at sync time |
| message | VARCHAR(4000) | copied at sync time |
| submitted_at | TIMESTAMP | copied at sync time |
| status | VARCHAR (enum) | `OPEN` / `AWAITING_CUSTOMER` / `CLOSED` |
| officer_response | VARCHAR(4000) | nullable |
| responded_at | TIMESTAMP | nullable, set when an officer responds |
| closed_at | TIMESTAMP | nullable |
| close_reason | VARCHAR | nullable, e.g. `"auto-closed: no customer reply"` |
| last_updated | TIMESTAMP | bumped on every write, used to sort the staff list |

## Endpoints

| Method | Path | Reads/writes | Purpose |
|---|---|---|---|
| `POST` | `/appeals` | writes `internet_db` | Public submission of a new appeal. |
| `GET` | `/api/appeals` | reads `intranet_db` | Staff list view (id, customer, subject, status, lastUpdated). |
| `GET` | `/api/appeals/{id}` | reads `intranet_db` | Full appeal detail. |
| `POST` | `/api/appeals/{id}/respond` | writes `intranet_db` | Officer posts a response; sets status = `AWAITING_CUSTOMER`, stamps `responded_at`. Returns 409 if the appeal is already `CLOSED`. |

## Scheduled jobs

### `SyncJob` (`job/SyncJob.java`)

- Schedule: `sync.cron` in `application.yml` (`0 */5 * * * *` = every 5 minutes; overridden to every 30s under the `demo` profile).
- Reads: all rows in `internet_db`.
- Reads: all ids currently in `intranet_db`.
- Writes: inserts an `IntranetAppeal` (status `OPEN`) for every `internet_db` id not already present in `intranet_db`.
- **Idempotency**: the insert set is computed as `internet_ids - intranet_ids`, and `IntranetAppeal.id` is set explicitly to the source id rather than auto-generated. Running the job twice (or concurrently) with no new appeals in between produces zero new rows, because the second run's set-difference is empty.
- Logs one line per copied appeal, plus a summary line.

### `AutoCloseJob` (`job/AutoCloseJob.java`)

- Schedule: `autoclose.cron` in `application.yml` (`0 0 2 * * *` = daily at 02:00; overridden to every 1 minute under the `demo` profile, as suggested by the brief).
- Reads: `intranet_db` rows where `status = AWAITING_CUSTOMER` and `responded_at < now - reply-window-days` (default 7, `autoclose.reply-window-days`).
- Writes: sets `status = CLOSED`, `closed_at = now`, `close_reason = "auto-closed: no customer reply"`.
- Only ever selects `AWAITING_CUSTOMER` rows, so `OPEN` appeals (clock hasn't started) and already-`CLOSED` appeals are structurally excluded from being touched.
- Logs one line per closure, plus a summary line.

## Status flow

```mermaid
stateDiagram-v2
    [*] --> OPEN: SyncJob copies from internet_db
    OPEN --> AWAITING_CUSTOMER: officer posts a response
    AWAITING_CUSTOMER --> AWAITING_CUSTOMER: officer posts an updated response
    AWAITING_CUSTOMER --> CLOSED: AutoCloseJob, 7+ days no reply
```

(There is no explicit "customer replied" transition in this build - the
brief describes fine dispute appeals as one-way officer responses with the
7-day silence auto-close as the only closing mechanism. See `NOTES.md` for
this and other assumptions.)

## Running two JPA datasources - the pattern

`@EnableJpaRepositories` is applied twice, once per config class, each
pointed at a different repository package (`internet.repo` /
`intranet.repo`) and each declaring its own
`entityManagerFactoryRef`/`transactionManagerRef`. Entity classes live in
`internet.entity` / `intranet.entity` respectively, and each
`LocalContainerEntityManagerFactoryBean` is scoped to only its own entity
package via `.packages(...)`. This is the standard Spring Boot
multiple-DataSource pattern; without splitting into distinct
packages/persistence units, Spring can't tell which entity belongs to
which datasource.
