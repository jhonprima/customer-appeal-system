# CLAUDE.md - rules for working on this repo

This file steers Claude Code (or any AI assistant) making changes to the
Customer Appeal Auto-Close system. Read this before editing.

## Non-negotiable architecture rules

1. **Two datasources stay two datasources.** `internet_db` and
   `intranet_db` are separate H2 instances behind separate JPA
   persistence units (`InternetDataSourceConfig` /
   `IntranetDataSourceConfig`). Never introduce a JOIN, a shared
   `EntityManager`, or a foreign key between `internet.entity.*` and
   `intranet.entity.*`. The only code allowed to read one and write the
   other is `job/SyncJob.java`.
2. **`IntranetAppeal.id` is never `@GeneratedValue`.** It's assigned
   explicitly from the matching `InternetAppeal.id` at sync time. This is
   the link between the two tables and the basis of SyncJob's
   idempotency check. If you find yourself wanting to auto-generate it,
   you're solving the wrong problem - look at why you need a different
   id instead.
3. **`AutoCloseJob` only ever selects `status = AWAITING_CUSTOMER`.**
   Don't broaden that query to include `OPEN` (the 7-day clock hasn't
   started for those) or `CLOSED` (already done). If a new status is
   ever added, update this rule and the status-flow diagram in
   TECHNICAL.md together.
4. **Every scheduled job must be callable directly, without going
   through `@Scheduled`.** Keep the cron trigger as a thin wrapper around
   a plain method (e.g. `syncNewAppeals()`, `autoCloseStaleAppeals()`) so
   it's unit-testable without waiting on real time or faking a
   scheduler.
5. **Cron intervals**: the checked-in defaults in `application.yml` must
   match the spec (sync every 5 min, auto-close daily). Faster intervals
   for demoing live belong only in `application-demo.yml` behind the
   `demo` Spring profile - never change the defaults "to make it easier
   to test."

## When adding a feature

- If it touches appeal status, update the Mermaid state diagram in
  `TECHNICAL.md` in the same change.
- If it changes what a job selects or writes, add the new edge case
  (positive and negative) to the testing checklist in `NOTES.md`, even if
  you don't have time to write the actual test.
- Keep `FUNCTIONAL.md` code-free and table/endpoint-free - it's written
  for a non-technical council officer. If a change is user-visible,
  describe it there in plain language; if it's purely internal, it
  doesn't belong in that file at all.

## Style

- Plain Spring Boot, no Lombok - keep entities/DTOs readable without
  needing annotation-processing knowledge.
- Prefer explicit repository query methods (e.g.
  `findByStatusAndRespondedAtBefore`) over building queries in Java
  streams once there's an obvious derived-query name for it.
- Log one line per record a job touches, plus one summary line per run -
  this is the fastest way to eyeball whether a cron run did the right
  thing without querying H2 by hand.
