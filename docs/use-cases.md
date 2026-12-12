# Use cases
Primary actor: authenticated angler. Supporting actors: CDFW, Open-Meteo, RabbitMQ, Community Service. Authentication is a precondition for user-facing API access.

| ID | Use case | Main flow | Alternate / exception |
|---|---|---|---|
| UC-01 | Sign in | Enter credentials; server verifies BCrypt hash and creates session. | Invalid credentials: return to login. |
| UC-02 | Explore lakes | Load catalog, filter by county, hover/select marker, retrieve stocking/weather/leader information, optionally open directions. | API failure: display unavailable; catalog/list remains usable. |
| UC-03 | Log private catch | Select lake and fill required data; optionally add photo/weight/time; save privately. | Invalid input: reject; no event published. |
| UC-04 | Publish catch | Mark entry public; Fishing Service saves catch and outbox event in one transaction; relay publishes; Community Service consumes; feed/rank update. | Broker unavailable: outbox retries. |
| UC-05 | View or edit diary | Retrieve own catches; select edit; validate and save updates; optionally change visibility. | Other user's ID: 404; public updates emit a new version. |
| UC-06 | Withdraw or delete catch | Make public catch private or delete; write withdrawal event; community projection clears public data. | Asynchronous delivery can delay feed removal; photo is protected immediately. |
| UC-07 | View community | Select timeframe and/or lake; Fishing Service calls community REST endpoint and renders public posts. | Community unavailable: show error; diary remains functional. |
| UC-08 | View leaderboard | Select lake; community counts public catches by current Pacific month; display shared ranks. | Empty month: no leader. |
| UC-10 | Create account | Open registration, enter username and matching passwords; validate and hash; persist account; redirect to login. | Invalid or duplicate name, invalid password, or missing CSRF: reject. |
| UC-09 | Sign out | Submit CSRF-protected logout; session ends. | Reauthentication required for protected routes. |

One fish equals one diary entry. Private diary notes and raw images are not sent over RabbitMQ. Public image requests are authorized by Fishing Service at retrieval time.
