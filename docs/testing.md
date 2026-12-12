# Test plan

`mvn clean verify` from root runs all JUnit tests and packages both services. Tests use in-memory H2 and disable broker listener/outbox scheduler. API adapter test uses local JSON; no network required for the automated suite once dependencies are available. Acceptance tests exercise real Spring controllers, security, services and persistence; Community acceptance invokes the consumer directly, not a real broker.

| Test class | Methods | Coverage |
|---|---:|---|
| DiaryUnitTest | 10 | Builder, duration, validation, local observer/template behavior, image signature |
| StockingAdapterTest | 3 | JSON conversion, API error, county fallback |
| FishingAcceptanceTest | 8 | real login, auth, catalog, private ownership, publication/withdrawal, deletion, CSRF, edit |
| CommunityUnitTest | 6 | timeframe strategy, ties, month boundaries |
| CommunityAcceptanceTest | 5 | consumer to REST, duplicate/stale events, filters, leaderboard, invalid query |
| RegistrationAcceptanceTest | 5 | public registration page, hashed persistence and login, duplicates, invalid input, CSRF |
| Total | 37 | 19 unit / 18 acceptance |

`scripts/smoke-test.ps1` exercises real HTTP and RabbitMQ across both running services; it tests publication and removal, isolation, duration, leaderboard, and public API call. `scripts/check-public-apis.ps1` tests both upstream APIs directly. Manual UI acceptance: map loads/filters; hovering displays source information; click and directions; photo upload and owner/other-user check; edit and toggle visibility; both accounts rank; stop/restart service and verify eventual delivery. Save real console output as baseline evidence; do not claim that an unexecuted test passed.

The original 32 tests passed on the user machine on December 10, 2026. The five additional registration tests require a new local Maven run. Manually verify rapid marker hovers near all map edges, county switching, existing accounts, fresh signup, sign-in after restart, and cross-account public/private catch behavior.
