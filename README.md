# Tic Tac Toe Web Service (Spring Boot)

Spring Boot 4.1 and Java 25, migrated from the Jakarta EE 8 version. Data is stored in flat files.

## Run

Set `JAVA_HOME` to a JDK 25, then:

    ./mvnw clean verify
    ./mvnw spring-boot:run

- API: `http://localhost:8081/tictactoeserver/api/v1`
- Health: `http://localhost:8081/tictactoeserver/actuator/health`
- Metrics: `http://localhost:8081/tictactoeserver/actuator/prometheus`

Settings are in `src/main/resources/application.properties`.

Design notes (layers, request flow, game rules, persistence, validation,
STOMP topics) are in [docs/architecture.md](docs/architecture.md).

## Endpoints (under /api/v1)

| Method | Path | Success |
|---|---|---|
| POST | /games/save | 200 |
| GET | /games/{gameid} | 200 |
| GET | /players/{playerid}/games | 200 |
| GET | /rooms, /rooms/{key} | 200 |
| POST | /rooms/{key}/players | 201 |
| POST | /rooms/{key}/moves | 200 |
| DELETE | /rooms/{key} | 204 |
| POST | /dice/roll | 200 |
| POST | /signals/rematch/{key}, /signals/leave/{key} | 200 |
| GET | /signals/{key}?round=n | 200 |

List endpoints (`GET /games/{gameid}`, `GET /players/{playerid}/games`, `GET /rooms`) accept
`?page=0&size=20` (size max 100) and include `page`, `size` and `total` in the response.

Errors are `{"msg": "...", "code": "..."}` (stable codes like `GEN-400`, `REC-404`): 400 invalid input, 404 not found, 405, 415, 409 game rule
(taken cell, wrong turn, game over, room full, not started), 500, 503.

## Game rules

Either X or O may move first (the dice decide), then they alternate. A game ends on three in a
row or a full board.

## Storage

- `records/games/<gameid>.txt`: `gameid,playerid,playerName,symbol,location,datesave`
- `records/players/<playerid>.txt`: one game id per line
- `records/rooms/room-<KEY>.txt`: `key,started,lastTile,cell0..cell8`

Rooms survive a restart until reset or deleted, and expire after `tictactoe.room-ttl` (default 1h) without a join/move — an expired room is treated as absent and its file deleted on next access. Dice and signal syncs are short-lived and stay in memory.

## Real-time updates (STOMP)

Connect to `/ws` (with SockJS fallback) under the context path, e.g.
`http://localhost:8081/tictactoeserver/ws`, then subscribe:

- `/topic/rooms/{KEY}` — the board (`RoomDto`) after every join/move; on delete, `{"msg": "Room deleted.", "code": "ROOM_DELETED"}`
- `/topic/rooms` — the lobby (`RoomListResponse`) after every join/move/delete, built only while a lobby subscriber is connected

Messages are published by `RoomServiceImpl` whenever a room changes.

## Request flow

Controller (receives and validates) → Service (rules, DTO mapping) → Repository (files).
Errors from any layer are turned into responses by `GlobalExceptionHandler`.

## What changed in the migration

| Before | After |
|---|---|
| `javax.ws.rs` (`@Path`, `@GET`) | `@RestController`, `@GetMapping`, `@PostMapping` |
| CDI `@ApplicationScoped`, `@Inject` | `@Service`, `@Repository`, `@Component`, constructor injection |
| Exception mappers | One `@RestControllerAdvice` |
| `CorsFilter` | `WebMvcConfigurer` |
| `AppConfig` loader | `@ConfigurationProperties` |
| Classes with getters | Records |
| WAR on Payara | Executable JAR with embedded Tomcat |
