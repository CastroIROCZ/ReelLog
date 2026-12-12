# Requirements and traceability

| ID | Requirement | Initial implementation |
|---|---|---|
| FR-01 | Interactive map of supported county-managed freshwater lakes | `lakes.json`, `app.js`, Leaflet |
| FR-02 | Lake information, available stocking and fees | `LakeCatalog`, `LakeInformation`, `CdfwStockingAdapter` |
| FR-03 | Directions | Google Maps directions URL in `app.js` |
| FR-04 | County filter | Map/list filtering in `app.js` |
| FR-05 | Authentication | `SecurityConfig`, `AccountService`, login template |
| FR-06 | Create, view, edit, delete personal catches | `FishingController`, `DiaryService` |
| FR-07 | Required/optional catch information and photos | `DiaryInput`, `DiaryEntry`, `CatchValidation` |
| FR-08 | Time-to-catch | `DiaryEntry.minutes()`; same-day trips |
| FR-09 | Private by default; user controls visibility | `DiaryService`, form |
| FR-10 | RabbitMQ public catch events | `CatchSubject`, `OutboxObserver`, `OutboxRelay` |
| FR-11 | Public feed by lake/timeframe | `CommunityController`, `FeedFilter` |
| FR-12 | Monthly lake-specific leaderboard | `LeaderboardCalculator` |
| FR-13 | Leader of the Lake, shared ties | `CommunityController.leader`, UI |
| FR-14 | Reflect edits, deletion and visibility changes | `CatchEventConsumer`, versioned projection |
| FR-15 | Public API call | CDFW and Open-Meteo clients; live verification pending |
| FR-16 | Create a persistent user account | `PageController`, `AccountService`, `AccountRepository`, registration template |
| NFR-01 | Independently deployable services | two Spring Boot executable JARs |
| NFR-02 | Separate database ownership | separate H2 JDBC URLs |
| NFR-03 | REST and AMQP communication | `CommunityClient`, RabbitMQ |
| NFR-04 | Seven actual GoF patterns | `design-patterns.md` |
| NFR-05 | Owner-only private entries/photos | `DiaryRepository`, `DiaryService` |
| NFR-06 | BCrypt password hashes | `AccountService`, `SecurityConfig`, BCrypt hashes in H2 |
| NFR-07 | External failure doesn't block diary | independent routes, bounded HTTP timeouts |
| NFR-08 | No fabricated fees/dates | source links and unavailable states |
| NFR-09 | Duplicate delivery doesn't duplicate posts | catch ID/version and tombstones |
| NFR-10 | Navigable GUI | four tabs and responsive layout |
| NFR-11 | Automated unit/acceptance tests | JUnit, Mockito, MockMvc and live script |
| NFR-12 | Local execution without cloud hosting | Maven JARs + local RabbitMQ |

Scope: supported park-level fishing locations rather than a guaranteed complete per-waterbody catalog; known multi-lake parks are grouped. Coordinates approximate. Public feed time windows use publication time, while leaderboards use catch date in the current Pacific month. No fabricated estimates, confirmed stocking dates, social reactions, cloud deployment or overnight catch duration. See limitations and verification.
