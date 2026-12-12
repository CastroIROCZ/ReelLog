# Seven Gang of Four design patterns

| # | Pattern / category | Files and actual usage | Why it fits |
|---|---|---|---|
| 1 | Builder / creational | Fishing `DiaryEntry.Builder`; `DiaryService.save()` calls `builder().details().image().publication().build()` | Constructs a diary entity containing many optional attributes without a long constructor call at service level. |
| 2 | Adapter / structural | Fishing `CdfwStockingAdapter.fetch()` and `adapt()`; `LakeInformation` consumes internal `StockingInfo.Plant` records | Converts an incompatible external ArcGIS JSON schema into the application's domain representation. |
| 3 | Strategy / behavioral | Community `FeedFilter` interface, `Recent`, `All`; `CommunityService.posts()` selects a strategy | Interchangeable filtering behavior at runtime; duration parameterizes 24-hour, 7-day and 30-day strategies. |
| 4 | Observer / behavioral | Fishing `CatchSubject`, `CatchObserver`, `OutboxObserver`; `CatchSubmission` and `DiaryService.delete()` notify subject | Separates local publication notification from outbox serialization/persistence. The explicit subject-observer relationship exists independently of RabbitMQ. |
| 5 | Facade / structural | Fishing `FishingFacade`, used by `FishingController` | Presents a single application-facing interface over lake, weather, diary and community operations. |
| 6 | Template Method / behavioral | Fishing abstract `CatchSubmission.submit()` and subclasses `Public`, `Private` overriding `afterSave()` | Keeps the common save workflow fixed, varying public, private and withdrawal behavior in subclasses. |
| 7 | Chain of Responsibility / behavioral | Fishing `CatchValidation.Handler` with `Required`, `Measurements`, `TextLimits` | Passes the same input through independent handlers, each validating its concern and stopping on failure. |

The outbox and read projection are additional architectural patterns, not counted as GoF patterns. Each listed GoF pattern is called by the running application. See class and sequence diagrams for relationships. No later refactoring is included in this baseline.
