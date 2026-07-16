# Notes

## Ambiguities and what I decided

- **How internet_db and intranet_db are linked.** No cross-datasource
  foreign key is possible, so I used a shared-id convention:
  `IntranetAppeal.id` is not auto-generated, it's explicitly set to the
  source `InternetAppeal.id` at sync time. Simple, and makes the
  idempotency check a plain set-difference.
- What happens when a customer actually replies.** The brief only
  specifies the auto-close path (7 days silence -> closed) and doesn't
  describe a "customer replied" endpoint or UI. I assumed that's out of
  scope for this build test (there's no public UI at all, per the brief)
  and left `AWAITING_CUSTOMER -> CLOSED` as the only transition, driven
  solely by `AutoCloseJob`. An officer can still post an updated response
  while an appeal is `AWAITING_CUSTOMER`, which resets `responded_at` and
  therefore the 7-day clock.
- **Auto-close job frequency.** Brief says daily is correct, 1-minute is
  "fine for demo". I made this a Spring profile (`demo`) rather than a
  permanent change, so the checked-in default matches the spec (daily)
  and the demo behaviour is opt-in and clearly documented.
- **Sync job scope.** "Idempotent - running twice must not duplicate" - I
  read this as also covering concurrent runs, not just sequential ones,
  so I didn't rely on job-level locking; the set-difference plus
  explicit-id insert is naturally safe either way for this demo (a real
  production version behind multiple app instances would want a unique
  constraint on `intranet_db.appeal.id`, which JPA `@Id` already gives it
  for free, so a genuine race would fail one insert loudly rather than
  duplicate silently).

 How I'd test that the cron closes the right appeals (and not the wrong ones)

1. **Unit-test the query, not the scheduler.** `AutoCloseJob` takes the
   reply-window as a constructor value, so a test can build one with a
   1-second window, seed `intranet_db` with appeals at various
   `respondedAt` ages (just-responded, 6 days, exactly 7 days, 8 days,
   and one `OPEN` with no `respondedAt`, and one already `CLOSED`), call
   `autoCloseStaleAppeals()` directly (no need to wait on the real cron
   trigger), then assert exactly the >7-day `AWAITING_CUSTOMER` rows
   flipped to `CLOSED` and every other row is untouched.
2. **Boundary case explicitly**: an appeal responded to at exactly
   `now - 7 days` - decide and test which side of the boundary it falls
   on (`findByStatusAndRespondedAtBefore` is strictly `<`, so exactly 7
   days is *not yet* closed; the query would need to run again on a later
   tick to catch it once it's just past).
3. **Negative cases matter as much as positive ones**: an `OPEN` appeal
   with no `respondedAt` must never be selected (the query on `status`
   already rules it out structurally, but I'd still assert it isn't
   touched, since a future refactor could silently break that
   guarantee), and an already-`CLOSED` appeal must not be re-closed or
   have its `closedAt` overwritten.
4. **Idempotency of SyncJob**: seed `internet_db` with N appeals and an
   empty `intranet_db`, run `syncNewAppeals()` twice back-to-back, assert
   `intranet_db` has exactly N rows (not 2N) after the second run.
5. For a closer-to-production check I'd also spin up the full app with
   the `demo` profile and just watch the logs for a few minutes - each
   job logs one line per row it touches, so a mismatch is visible
   immediately without needing to query H2 by hand.

No test classes are included in this submission (time-boxed), but the
above is exactly how I'd structure `AutoCloseJobTest` / `SyncJobTest` -
both jobs are already written as small, dependency-injected classes with
directly callable methods for that reason, rather than doing everything
inline in a `@Scheduled` lambda.

## Where AI helped, and where it got in the way

**Helped:**
- Scaffolding the "two JPA datasources in one Spring Boot app" config
  (`@EnableJpaRepositories` x2 with distinct `entityManagerFactoryRef` /
  `transactionManagerRef`) - this is fiddly boilerplate I'd otherwise
  have gone back and forth on with the Spring docs.
- Writing the seed data covering all six appeal states in one pass, which
  is the kind of tedious-but-important test-fixture work that's easy to
  under-invest in by hand.
- Drafting the Mermaid diagrams for TECHNICAL.md.

**Got in the way / needed correcting:**
- First draft had `IntranetAppeal.id` as `@GeneratedValue`, which breaks
  the whole "shared id" linking idea and would have made the sync
  idempotency check meaningless. Had to explicitly redirect it to an
  assigned (non-generated) id.
- First draft of the auto-close query used `>` instead of `<` for the
  cutoff comparison (i.e. backwards), which would have closed *recent*
  appeals and left stale ones open - the opposite of the spec. Caught by
  re-reading the generated query against the spec by hand rather than
  trusting it because it compiled.

## Short AI conversation snippet

1. Saya memiliki file pom.xml tetapi tidak memiliki Maven terinstal dan kehilangan file Maven Wrapper. Tolong buatkan/generate folder .mvn dan file mvnw.cmd di dalam direktori backend saya sekarang.



