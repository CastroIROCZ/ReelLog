# REST API
All Fishing `/api/**` endpoints require a session. Public HTML routes `GET /register`, `POST /register`, and `/login` support account creation and authentication. Registration is form-encoded (`username`, `password`, `confirmation`), CSRF-protected, and redirects to `/login?registered` on success. Mutating requests require the CSRF header returned by `GET /api/session`. Create/edit requests use multipart `entry` (application/json) and optional `photo` file. Community is a loopback public-data read service; do not expose it directly to the internet.

| Method | Fishing endpoint (8081) | Purpose |
|---|---|---|
| GET | /api/session | authenticated username and CSRF header/token |
| GET | /api/lakes | supported locations |
| GET | /api/lakes/{id} | lake metadata |
| GET | /api/lakes/{id}/stocking | listed past/current/next weeks and source/status |
| GET | /api/lakes/{id}/weather | Open-Meteo current conditions |
| GET | /api/diary | own diary |
| POST | /api/diary | create catch |
| PUT | /api/diary/{id} | edit catch |
| PATCH | /api/diary/{id}/visibility | JSON `{ "publicEntry": false }` |
| DELETE | /api/diary/{id} | delete own catch |
| GET | /api/photos/{id} | owner or currently public photo |
| GET | /api/community/posts?lakeId=&window=7d | proxy community feed |
| GET | /api/community/lakes/{id}/leaderboard | proxy monthly board |

| Method | Community endpoint (8082) |
|---|---|
| GET | /api/posts?lakeId=&window=7d |
| GET | /api/lakes/{id}/posts?window=7d |
| GET | /api/lakes/{id}/leaderboard |
| GET | /api/lakes/{id}/leader |

Feed windows: `24h`, `7d`, `30d`, `all`. Missing lake filter means all. Diary create returns 201, delete 204, unauthorized API 401, missing/nonowned 404, bad input 400, CSRF 403, community unavailable 503.

RabbitMQ exchange `reellog.catches`, routing key `catch.changed`, durable queue `reellog.community`, dead-letter queue `reellog.community.dead`. JSON event: `id` (UUID string), `version` (monotonic per catch), `post` (public metadata or null for withdrawal). Community service upserts by ID/version. Public events never contain diary notes or photo bytes.
