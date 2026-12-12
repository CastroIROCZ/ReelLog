# File index — initial baseline

Use a filename or module-qualified path to refer to an implementation file. Repeated names (POM, BrokerConfig, properties) must include module and main/test scope. This index is not a substitute for the source itself.

| Path | Purpose |
|---|---|
| `.gitignore` | Exclude local data, build outputs and IDE files |
| `DIRECTORY_TREE.txt` | Full directory tree |
| `README.md` | Setup, commands, demo, Git and overview |
| `SOURCE_SHA256.txt` | SHA-256 snapshot manifest |
| `community-service/pom.xml` | Maven build definition |
| `community-service/src/main/java/edu/cpp/reellog/community/BrokerConfig.java` | Declare durable RabbitMQ exchange, queue, binding and DLQ |
| `community-service/src/main/java/edu/cpp/reellog/community/CatchEventConsumer.java` | RabbitMQ consumer and idempotent version handling |
| `community-service/src/main/java/edu/cpp/reellog/community/CommunityApplication.java` | Community Service executable entry point |
| `community-service/src/main/java/edu/cpp/reellog/community/CommunityController.java` | Community REST endpoints |
| `community-service/src/main/java/edu/cpp/reellog/community/CommunityPost.java` | Public projection entity and version tombstone |
| `community-service/src/main/java/edu/cpp/reellog/community/CommunityRepository.java` | Public projection persistence and lake queries |
| `community-service/src/main/java/edu/cpp/reellog/community/CommunityService.java` | Public read queries and rankings |
| `community-service/src/main/java/edu/cpp/reellog/community/FeedFilter.java` | Time-window Strategy implementations |
| `community-service/src/main/java/edu/cpp/reellog/community/LeaderboardCalculator.java` | Pacific-month count, sort and shared ranks |
| `community-service/src/main/resources/application.properties` | Runtime or isolated-test configuration |
| `community-service/src/test/java/edu/cpp/reellog/community/CommunityAcceptanceTest.java` | Spring/MockMvc consumer and community acceptance tests |
| `community-service/src/test/java/edu/cpp/reellog/community/CommunityUnitTest.java` | Feed and ranking unit tests |
| `community-service/src/test/resources/application.properties` | Runtime or isolated-test configuration |
| `compose.yaml` | Local RabbitMQ container configuration |
| `contracts/pom.xml` | Maven build definition |
| `contracts/src/main/java/edu/cpp/reellog/contracts/Broker.java` | Shared exchange, routing and queue names |
| `contracts/src/main/java/edu/cpp/reellog/contracts/CatchEvent.java` | Versioned public change or withdrawal contract |
| `contracts/src/main/java/edu/cpp/reellog/contracts/PublicCatch.java` | Public catch DTO, excludes private notes/photo bytes |
| `contracts/src/main/java/edu/cpp/reellog/contracts/Rank.java` | Leaderboard response record |
| `docs/ai-prompts.md` | AI-assisted development record |
| `docs/api.md` | REST and message contract reference |
| `docs/architecture.md` | Service boundaries and communication diagram or description |
| `docs/context.md` | Project context |
| `docs/data-sources.md` | Official catalog and public API source links |
| `docs/design-patterns.md` | Seven GoF patterns and rationale |
| `docs/diagrams/architecture.puml` | Service boundaries and communication diagram or description |
| `docs/diagrams/architecture.svg` | Service boundaries and communication diagram or description |
| `docs/diagrams/catch-activity.puml` | UML catch workflow activity |
| `docs/diagrams/classes.puml` | UML class relationships and patterns |
| `docs/diagrams/public-catch-sequence.puml` | UML public catch sequence |
| `docs/diagrams/use-cases.puml` | Use cases and/or UML use case diagram |
| `docs/file-index.md` | Exact file reference |
| `docs/limitations.md` | Prototype decisions and limitations |
| `docs/refactoring-baseline.md` | Initial version preservation instructions |
| `docs/requirements.md` | Functional/non-functional requirements traceability |
| `docs/testing.md` | Automated and live test plan |
| `docs/use-cases.md` | Use cases and/or UML use case diagram |
| `docs/verification.md` | Actual validation and remaining checks |
| `fishing-service/pom.xml` | Maven build definition |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/ApiErrors.java` | HTTP error mapping |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/BrokerConfig.java` | Declare durable RabbitMQ exchange, queue, binding and DLQ |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/CatchSubject.java` | Observer subject and observer interface |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/CatchSubmission.java` | Template Method and public/private publication policies |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/CatchValidation.java` | Required, measurement and text validation chain |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/CdfwStockingAdapter.java` | External ArcGIS query and JSON-to-domain adapter |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/CommunityClient.java` | HTTP REST calls to Community Service |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/DiaryEntry.java` | JPA diary entity, Builder, elapsed-time calculation and DTO projections |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/DiaryInput.java` | Multipart JSON catch input record |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/DiaryRepository.java` | Diary persistence, owner lookup and write lock |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/DiaryService.java` | Owner-authorized CRUD, photo access and event workflow |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/DiaryView.java` | Owner-facing catch response record |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/FishingApplication.java` | Fishing Service executable entry point |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/FishingController.java` | User-facing custom REST endpoints |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/FishingFacade.java` | Application-facing facade |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/HttpClients.java` | Bounded-timeout HTTP client factory |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/Lake.java` | Curated lake metadata record |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/LakeCatalog.java` | Loads JSON catalog and validates lake IDs |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/LakeInformation.java` | Stocking cache, county fallback and date classification |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/OutboxMessage.java` | Persistent pending event entity |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/OutboxObserver.java` | Serialize events into outbox in diary transaction |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/OutboxRelay.java` | Scheduled RabbitMQ sender and confirm-based retry |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/OutboxRepository.java` | Ordered pending-event persistence |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/PageController.java` | Thymeleaf page routing |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/SecurityConfig.java` | BCrypt, demo accounts, sessions, CSRF and route security |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/StockingInfo.java` | Internal stocking response and plant record |
| `fishing-service/src/main/java/edu/cpp/reellog/fishing/WeatherClient.java` | Open-Meteo modeled conditions and cache |
| `fishing-service/src/main/resources/application.properties` | Runtime or isolated-test configuration |
| `fishing-service/src/main/resources/lakes.json` | Curated location/fee/schedule seed catalog |
| `fishing-service/src/main/resources/static/app.js` | Browser interaction, REST calls, Leaflet map and forms |
| `fishing-service/src/main/resources/static/style.css` | Responsive navy/teal stylesheet |
| `fishing-service/src/main/resources/templates/index.html` | Four-tab application HTML |
| `fishing-service/src/main/resources/templates/login.html` | Thymeleaf login screen |
| `fishing-service/src/test/java/edu/cpp/reellog/fishing/DiaryUnitTest.java` | Unit tests for diary, validation and publication policies |
| `fishing-service/src/test/java/edu/cpp/reellog/fishing/FishingAcceptanceTest.java` | Spring/MockMvc fishing acceptance tests |
| `fishing-service/src/test/java/edu/cpp/reellog/fishing/StockingAdapterTest.java` | Adapter and fallback unit tests |
| `fishing-service/src/test/resources/application.properties` | Runtime or isolated-test configuration |
| `pom.xml` | Maven build definition |
| `scripts/check-public-apis.ps1` | Direct public API verification |
| `scripts/smoke-test.ps1` | Live HTTP/AMQP acceptance workflow |

## Account and hover update
| Path (relative to fishing-service/src) | Purpose |
|---|---|
| `main/java/edu/cpp/reellog/fishing/UserAccount.java` | Persistent account entity |
| `main/java/edu/cpp/reellog/fishing/AccountRepository.java` | Account lookup and uniqueness |
| `main/java/edu/cpp/reellog/fishing/AccountService.java` | Registration, BCrypt, authentication and demo seeding |
| `main/resources/templates/register.html` | Create account form |
| `test/java/edu/cpp/reellog/fishing/RegistrationAcceptanceTest.java` | Five new registration acceptance tests |
