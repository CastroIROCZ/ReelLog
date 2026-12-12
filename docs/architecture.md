# Distributed architecture

The application has two separately deployable Spring Boot processes (not two packages in one process). A small common contract JAR defines records and broker names. No service imports the other service's classes or queries its database. The browser communicates only with Fishing Service on 8081. Community Service on 8082 provides public read endpoints. RabbitMQ listens on AMQP 5672 and management 15672; all local ports default to loopback.

## Service boundaries and data ownership
Fishing Service: persistent user accounts (BCrypt hashes)/session, curated lake catalog, external API integration, diary CRUD, image BLOBs, publication policy, transaction outbox. H2 `data/fishing.mv.db`. Community Service: public projection, post filtering and monthly lake ranking. H2 `data/community.mv.db`. It receives only public metadata, not private notes or raw image bytes. A public catch's photo is retrieved from the Fishing Service using authenticated access and the catch ID.

## Communication flow
1. Browser submits multipart JSON and optional image; Spring Security verifies session/CSRF.
2. Facade delegates to DiaryService; chain validates; builder creates entity; template method saves and calls appropriate publication policy.
3. Public changes notify a local observer; OutboxObserver persists JSON alongside the diary in the same transaction. Private-only entries produce no messages. Withdrawal event contains ID/version and null post.
4. Scheduled OutboxRelay sends persistent message with publisher confirmation and mandatory routing; deletes row only after acknowledged routing. If publish fails, row remains. A crash after acknowledgement before deletion can cause replay.
5. Community consumer applies only newer versions. A withdrawal leaves an ID/version tombstone, wiping the public payload. A single consumer serializes processing in this prototype.
6. Browser GETs Fishing REST API; Fishing uses bounded-timeout HTTP GET to Community. Public feed and leaderboard reflect the projection after event processing.

## Why distributed?
Diary transactions and privacy-sensitive information are distinct from community read operations. Community Service can restart independently; the durable broker and outbox decouple write-side requests from public feed processing. Separate database ownership limits direct coupling. Tradeoffs: extra deployment dependencies, eventual consistency, duplicate handling, partial failures and network latency. Single-instance local prototype does not claim exactly-once processing or production resilience. Non-requeue rejected consumer messages are routed to a dead-letter queue for inspection; automatic DLQ replay is not implemented. Public withdrawal is eventually consistent; previously shared information can be visible in stale projection until the event is applied.

Public APIs: CDFW ArcGIS stocking records (exact normalized aliases + county and approximate coordinate window); Open-Meteo current modeled conditions. CDFW historical listings are not proof of actual stocking. OC county schedule data is static and sourced. No invented predicted dates. The local lake catalog is independent of API success. See `data-sources.md` and diagrams.

The hover preview is rendered in the Fishing Service UI sidebar, outside the Leaflet map. Optional trusted-LAN access changes only the Fishing Service bind address; all users access the same deployment, not independent clones. Community Service and RabbitMQ remain loopback-only.
