# F1 Betting Service

Spring Boot 3 service for Formula 1 betting with a clean provider interface decoupled from OpenF1. H2 in‑memory DB, full unit + integration tests using Testcontainers (WireMock).

## Endpoints

- `GET /api/v1/events?sessionType=&year=&country=` — list events (sessions) with Driver Market and server‑side odds (2,3,4) deterministically derived from event+driver.
- `POST /api/v1/users/{userId}` — create a user with initial 100.00 EUR balance.
- `POST /api/v1/bets` — place a bet:
  ```json
  { "userId": 1, "eventId": "S1", "driverId": "D1", "amount": 10.00 }
  ```
- `POST /api/v1/events/{eventId}/outcome` — submit outcome:
  ```json
  { "winnerDriverId": "D1" }
  ```
- `GET /api/v1/users/{userId}/balance` — current user balance. Users are auto‑created with 100.00 EUR gift.

## Build & Test

```bash
mvn -v
mvn clean verify
```

Integration tests spin a WireMock container to emulate the third‑party API.

## Run Locally

```bash
mvn spring-boot:run
# or
mvn -DskipTests package && java -jar target/f1-betting-service-0.0.1-SNAPSHOT.jar
```

H2 console at `/h2-console` with url `jdbc:h2:mem:f1db` and user/password `sa/sa`.

## Example

```bash
curl 'http://localhost:8080/api/v1/events?year=2023'
curl -X POST 'http://localhost:8080/api/v1/users/1'
curl -X POST 'http://localhost:8080/api/v1/bets' -H 'Content-Type: application/json' -d '{"userId":1,"eventId":"S1","driverId":"D1","amount":10.0}'
curl 'http://localhost:8080/api/v1/users/1/balance'
curl -X POST 'http://localhost:8080/api/v1/events/S1/outcome' -H 'Content-Type: application/json' -d '{"winnerDriverId":"D1"}'
```

## Notes

- Provider is abstracted via `F1Provider` interface. `OpenF1Provider` uses WebClient and simple field mapping.
- Odds are deterministic by hashing `eventId:driverId` to `{2,3,4}` ensuring market odds match between listing and bet placement.
- Concurrency: user balance updates use PESSIMISTIC_WRITE lock.
