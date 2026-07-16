---
name: appeals-system
description: Use this skill whenever working on the Customer Appeal Auto-Close system (backend/, frontend/) - adding endpoints, changing the sync or auto-close jobs, or touching appeal status. Ensures the two-datasource architecture and job idempotency rules aren't violated.
---

# Appeals System Skill

## What this system is

A council appeals workflow with two intentionally separate databases:
`internet_db` (raw public submissions) and `intranet_db` (staff workflow:
status, officer response, close reason). A `SyncJob` copies new appeals
from the former to the latter every 5 minutes; an `AutoCloseJob` closes
appeals that have sat in `AWAITING_CUSTOMER` for more than 7 days.

Full architecture: `TECHNICAL.md`. Plain-language behaviour:
`FUNCTIONAL.md`. Hard rules: `CLAUDE.md` at the repo root - read that
file in full before making changes here.

## Checklist before touching this code

1. Which datasource does this change belong to - `internet.*` or
   `intranet.*`? Don't let a change straddle both except inside
   `SyncJob`.
2. Does this change affect `IntranetAppeal.status`? If so, update the
   Mermaid state diagram in `TECHNICAL.md` in the same commit.
3. Does this change affect what `SyncJob` or `AutoCloseJob` selects or
   writes? Re-derive the idempotency argument by hand (don't just trust
   that it compiles) - specifically: could running the job twice in a
   row now produce a different result the second time? If yes, that's a
   bug.
4. Add/update the corresponding case in the testing checklist in
   `NOTES.md`, even if you don't write the test itself.

## Common task recipes

**Add a new field to an appeal**: decide which of the two databases it
belongs to first. If it's something the customer stated, it's
`internet_db` and needs to flow through `SyncJob`'s copy step. If it's
part of staff workflow, it's `intranet_db` only.

**Add a new status**: update the `AppealStatus` enum, the Mermaid
diagram in `TECHNICAL.md`, the status table in `FUNCTIONAL.md`, and
double check `AutoCloseJob`'s query still only targets the states it
should.

**Change a cron schedule**: edit `application.yml` only if it's a
genuine spec change to production behaviour. For anything demo-related,
edit `application-demo.yml` instead and call it out in `README.md`.
