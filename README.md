# Customer Appeal Auto-Close - Build Test

Spring Boot + two H2 in-memory databases (`internet_db`, `intranet_db`) +
React staff intranet. See `FUNCTIONAL.md` for what it does, `TECHNICAL.md`
for how it's wired, `NOTES.md` for decisions/assumptions and AI usage.

## Prerequisites

- Java 17+
- Maven 3.8+ (or use the included `mvnw` if you add one - not bundled here)
- Node 18+

## 1. Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API comes up on `http://localhost:8080`. On startup, `DemoDataSeeder`
seeds 6 sample appeals across every state (unsynced, open, awaiting reply
within the window, awaiting reply past the window, already closed) so
there's something to look at immediately - see `TECHNICAL.md` for exactly
what's seeded.

H2 consoles (for poking at the data directly):
- `http://localhost:8080/h2-console` - JDBC URL `jdbc:h2:mem:internet_db` or `jdbc:h2:mem:intranet_db`, user `sa`, empty password. Only one datasource is inspectable at a time depending on which JDBC URL you connect with.

## 2. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Opens on `http://localhost:5173`. It talks to the backend on
`http://localhost:8080` (CORS is already configured for this origin in
`WebConfig.java`).

## 3. Submitting a test appeal (public API)

There's no public UI (per the brief) - use curl or Postman:

```bash
curl -X POST http://localhost:8080/appeals \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Test User","subject":"Test appeal","message":"Testing the sync job."}'
```

It will show up in the staff list once `SyncJob` next runs.

## Speeding up the cron jobs for demo

By default the jobs run at production intervals: sync every 5 minutes,
auto-close once daily. To watch them work live instead of waiting, run
with the `demo` profile, which shortens sync to every 30 seconds and
auto-close to every 1 minute:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

(See `backend/src/main/resources/application-demo.yml`.) The reply window
itself stays at 7 days either way - only how often the jobs check is
sped up, so the seeded "responded 10 days ago" appeal will close on the
next run, and the "responded 2 days ago" one will correctly stay open.

## Project layout

```
backend/    Spring Boot API - controllers, two datasources, two jobs
frontend/   React staff intranet page (Vite)
FUNCTIONAL.md, TECHNICAL.md, NOTES.md   see above
.claude/skills/appeals-system/   Claude Code skill used to steer this build
```
