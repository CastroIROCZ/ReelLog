# ReelLog — distributed freshwater fishing diary

CS 5800 Advanced Software Engineering | Final project Part 2 | Initial implementation (before refactoring)

ReelLog provides an interactive county fishing map, private fishing diary, public catch feed and monthly lake leaderboards. Two Spring Boot processes communicate over actual HTTP and AMQP; each owns a separate H2 database. The `contracts` module is a plain JAR containing shared message/response records, not a third service.

## Windows setup

Prerequisites: JDK 21+ (JDK 24 may compile with target 21), Maven 3.9+, Docker Desktop in Linux containers mode, internet for Maven dependencies, Leaflet/OSM and public APIs. Run all commands from the repository root. If Docker is not available, install RabbitMQ locally and set `RABBIT_USER`, `RABBIT_PASSWORD`, `RABBIT_HOST` and `RABBIT_PORT` in each service terminal to match your broker.

```powershell
cd "C:\Users\eduar\OneDrive\Documents\CS 5800 Advanced Software Engineering\Final Project\ReelLog"
java -version
mvn -version
docker version
docker compose version
docker compose up -d
docker compose ps
mvn clean verify
```

Wait for RabbitMQ health to become `healthy` (check `docker compose ps`). Tests use isolated in-memory H2 databases and don't need a live broker. `verify` also packages both executable JARs. If using a fresh clone, don't run only a child module without first building/installing the contracts module; use the root reactor build above.

Open two additional PowerShell terminals at the repository root:

```powershell
# terminal 1 — community service
java -jar community-service\target\community-service-1.0.0.jar
```

```powershell
# terminal 2 — fishing service
java -jar fishing-service\target\fishing-service-1.0.0.jar
```

Open http://127.0.0.1:8081 in your browser. Community REST API: http://127.0.0.1:8082/api/posts. RabbitMQ management: http://127.0.0.1:15672 (username `reellog`, password `reellog-local`). All listeners and broker port mappings are loopback-only by default. Local H2 files are created in `data/` relative to the working directory, one file per service. Default demo accounts:

| Username | Password |
|---|---|
| angler | ReelLog123! |
| river | ReelLog456! |

The password values above are **public demo defaults**, not personal secrets. BCrypt hashes are persisted in the Fishing Service H2 database. Set `$env:REELLOG_ANGLER_PASSWORD` and `$env:REELLOG_RIVER_PASSWORD` before the first startup of this account-enabled version to seed alternative demo passwords. Later restarts do not overwrite accounts. New users can register on `/register` and sign in; usernames are normalized to lowercase. No password reset, OAuth or production identity service is included. Do not expose this classroom prototype to the internet.

### Optional trusted local-network demonstration

With the Community Service and RabbitMQ still on loopback, stop Fishing Service and start it with `$env:REELLOG_BIND_ADDRESS="0.0.0.0"` in its PowerShell terminal, then run its normal JAR command. Run `ipconfig` on the host to locate its active Wi-Fi/Ethernet IPv4 address. A second device on the same trusted private network can open `http://<host-ip>:8081` and register a separate account. If necessary allow inbound TCP 8081 only on the Windows Private profile, from LocalSubnet. Do not forward ports on the router. This prototype uses unencrypted HTTP; use unique throwaway passwords only. Remove the firewall rule and run `Remove-Item Env:REELLOG_BIND_ADDRESS` before restarting Fishing Service to restore loopback-only operation. Independent cloned installations do not share data.

## Demonstration

1. Sign in as `angler`. Explore the map, county filter and lake profile. Open directions, look at the county/CDFW schedule and Open-Meteo conditions.
2. Add a private catch; it appears only in My Diary. Use a separate private browser window signed in as `river` to verify isolation.
3. Log a public catch with today's date. Wait a few seconds and refresh Community and Leaders. Show the corresponding public post and rank. Try a photo (PNG/JPEG, <=5 MB).
4. Edit or withdraw a public catch, then refresh to show the update. A private or deleted photo becomes inaccessible immediately to other users.
5. Optional: stop the Community Service (not RabbitMQ), create a public catch, show the queued message in RabbitMQ management, then restart Community Service and refresh. Do not purge the queue. Alternatively stop RabbitMQ, create a public catch, restart broker and show the durable outbox retry. Ensure both processes are running for the live script.

## Tests and verification

```powershell
mvn clean verify 2>&1 | Tee-Object baseline-test-results.txt
# run after both services and RabbitMQ are up, from root
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\smoke-test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\check-public-apis.ps1
```

JUnit/MockMvc tests: 37 test methods (32 original plus 5 registration tests) (see `docs/testing.md`). The smoke script uses real HTTP, session/CSRF and waits for real AMQP publication and withdrawal; it creates and deletes its own catches. Check the actual output rather than assuming pass. External API script prints actual responses and throws only if neither public API responds successfully. See `docs/verification.md` for what has and hasn't been run in the generation environment.

## Source and diagrams

- `contracts/`: shared event contract (`CatchEvent`, `PublicCatch`, `Rank`, `Broker`).
- `fishing-service/`: primary web app, security, lake catalog, diary, public API clients, transactional outbox and UI.
- `community-service/`: RabbitMQ listener, public read projection, filtering, leaderboard and REST controller.
- `docs/`: context, requirements, use cases, architecture, design patterns, API, sources, test plan, AI instruction record, limitations and refactoring baseline.
- `docs/diagrams/`: PlantUML component, class, sequence, use-case and activity diagrams. In VS Code install PlantUML extension; use Alt+D for preview or export SVG. A quick-view architecture SVG is also supplied.
- `docs/file-index.md` and `DIRECTORY_TREE.txt`: exact source-file reference and tree.

## Git

If the repository is empty and this directory is not yet a Git repository:

```powershell
git init -b main
git remote add origin https://github.com/CastroIROCZ/ReelLog.git
git add .
git commit -m "Implement initial distributed ReelLog application"
git push -u origin main
```

If `.git` already exists, check `git status` and `git remote -v`, then add/commit/push without recreating the remote. Do not force-push or overwrite existing commits. If remote has files, clone/merge first. After successful testing, commit the actual baseline test output if desired. Keep the initial commit separate from later refactoring.

Stop services using Ctrl+C in their terminals; `docker compose stop` stops the broker without deleting durable data. `docker compose down -v` deletes broker data: do not use it unless intentionally resetting the demo. Do not delete `data/` unless you want to erase both local databases.
