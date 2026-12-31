# Architecture and design notes

How the service is put together, and the ideas behind the parts that are not
obvious from the code alone. Endpoint list, storage formats and run
instructions are in the [README](../README.md); ready-made requests are in
the [Postman collection](../postman/TicTacToe.postman_collection.json).

## Layers and packages

```
controller -> service (interface + impl) -> repository (interface + impl) -> flat files / memory
     \               \                            \
      DTO request     DTO response                  model records (never returned by an endpoint)
           \_____________ mapper (model <-> DTO) _______________/
```

| Package | Contents | Stereotype |
|---|---|---|
| `controller` | HTTP endpoints only: receive, validate, delegate. No business logic. | `@RestController` |
| `service` / `service.impl` | Game rules and use cases (interfaces in `service`, implementations in `service.impl`, shared helpers like `BoardRules`/`GameKeys`/`Page`/`KeyedLocks` in `service.support`). No `ResponseEntity`/`HttpStatus` — outcomes are DTOs or exceptions. | `@Service` |
| `repository` / `repository.impl` | The only classes that read or write files (or hold in-memory state). | `@Repository` |
| `dto.request` / `dto.response` | Records at the API boundary, with validation constraints. Responses are grouped by feature (`game`, `room`, `dice`, `signal`, plus `shared` for cross-cutting ones like `MessageResponse`). | — |
| `mapper` | Model/DTO translation. | `@Component` |
| `model` | Stored records: `Move`, `Room`, `RollState`, `SignalState`. | — |
| `config` | `AppProperties` (file path, CORS origins from `application.properties`), CORS, STOMP broker, actuator health indicator. | `@Configuration`, `@Component` |
| `exception` | `DomainException` hierarchy (knows nothing about HTTP) and the one `@RestControllerAdvice`. | `@RestControllerAdvice` |
| `validation` | `Patterns`, `Limits`, and the custom `@ValidDateTime` constraint. | — |
| `aspect` | `LoggingAspect`: `@Around` logging (method, duration, failures — no request data) and per-method timers (`service.calls`) over all service implementations; metrics exposed at `/actuator/prometheus`. | `@Aspect`, `@Component` |
| `enums` | All enums together: `ErrorMessage`/`ResponseMessage` (message texts and codes), `GameStatus`, `RollStatus`, `Symbol` (`X`/`O`). | — |

Dependencies are constructor-injected everywhere; there is no field
injection and no `@Bean` methods.

## Request flow

Example — save a move (`POST /api/v1/games/save`):

1. `GameController` receives the request; `@Valid` checks the
   `SaveMoveRequest` constraints (UUIDs, symbol `[XO]`, location 0–8, strict
   date-time). Path/query parameters carry their own constraints and are
   checked because the controller is `@Validated`.
2. `GameServiceImpl.saveMove` maps the request to a `Move` (`MoveMapper`),
   applies the rules (game not over, cell free, turns alternate — either
   symbol may open, since the dice decide who starts), then saves through
   `MoveRepository`.
3. `FlatFileMoveRepository` appends the record to the flat files.
4. The service returns a `SaveMoveResponse` DTO with the resulting
   `GameStatus`.

Errors from any layer (`RecordNotFoundException`, `GameRuleException`,
storage failures, validation failures, Spring's own 404/405/415) are turned
into the consistent `{"msg": "...", "code": "..."}` shape by
`GlobalExceptionHandler` (stable codes from the `ErrorMessage` enum, e.g.
`GEN-400`, `REC-404`, `GAME-CELL-TAKEN`):
400 invalid input, 404 not found, 409 game rule, 503 storage unavailable,
500 unexpected.

## Game rules (`BoardRules`)

- The board is 3×3. Cells are stored row by row as a list of 9 strings;
  an empty string is a free cell.
- Win = any of the 8 lines (3 rows, 3 columns, 2 diagonals) holds three
  equal marks; a full board with no line is a draw.
- Either `X` or `O` may move first (the dice roll decides), then the two
  alternate. Moves on a finished game, on a taken cell, or out of turn are
  rejected (409).

## Keys and rounds (`GameKeys`)

- Room/game keys are **case-insensitive**: they are normalised to upper
  case before use, so `abc123` and `ABC123` are the same room.
- Dice and signal data belong to one *round* of a room and are keyed
  `KEY#round` (`GameKeys.roundId`).

## Persistence

- **Rooms and moves survive a restart** (flat files, see README for the
  formats). `FlatFileRoomRepository` keeps one file per room; a room file
  is deleted on reset/delete, and lazily expires after `tictactoe.room-ttl`
  (default 1h) since its last write — expired rooms read as absent and
  their files are removed on access.
- **Dice rolls and rematch/leave signals are short-lived sync data** and
  stay in memory (`InMemoryStore`, shared by both repositories). The
  service layer expires them: waiting dice rolls and signals after
  10 minutes, a completed dice "GO" after 1 minute. The backend decides
  who moves first when both players roll (seeded by `key#round`) and
  returns it as `first` in the dice response.
- Flat-file repositories lock **per file** (one lock object per path in a
  `ConcurrentHashMap`, shared via `FileLocks`), so different games/rooms
  never block each other; the in-memory store is a plain
  `ConcurrentHashMap`. Services guard their check-then-act rule sequences
  with per-key locks (`service.support.KeyedLocks`, one lock per game, room or
  round); lobby snapshots are serialized separately so STOMP lobby
  messages stay in order.
- List endpoints are paginated: `?page=0&size=20` (size max 100), with
  `page`/`size`/`total` in the response. Slicing is shared via
  `service.support.Page`; the lobby STOMP payload always carries all rooms.
- Repository contracts worth knowing:
  - `MoveRepository.findByGame` returns moves in the order they were saved.
  - `RoomRepository.delete` returns `false` when there was nothing to
    delete (mapped to 404).
  - The records folder must be writable; `MoveRepository.isAvailable()`
    backs both `/actuator/health` (custom indicator) and the old health
    check semantics.

## Validation

- Format rules live in `validation/Patterns` (UUID, symbol, room key
  `A-Za-z0-9{3,16}`, player name without commas/control characters,
  date-time shape) and ranges in `validation/Limits`.
- `@ValidDateTime` is stricter than the shape check: the value must be a
  real calendar date-time (`yyyy-MM-dd HH:mm:ss`, strict resolution), so
  `2026-02-30 10:00:00` is rejected.
- Validation messages are the default Bean Validation texts; API-level
  failures use the `ErrorMessage` enum texts via the exception handler.

## Real-time updates (STOMP)

`WebSocketConfig` exposes `/ws` (SockJS fallback) with origins taken from
`application.properties`. `RoomServiceImpl` publishes after every room
change:

- `/topic/rooms/{KEY}` — board updates as `RoomDto`; after deletion,
  `{"msg": "Room deleted."}`.
- `/topic/rooms` — lobby updates as the full `RoomListResponse`. The
  snapshot is built only while at least one client is subscribed
  (`LobbySubscriptionTracker`); with no lobby subscribers, mutations skip it.

## Migration notes (Java 8/JAX-RS → Spring Boot 4/Java 25)

See the table in the [README](../README.md). In short: `javax.ws.rs`
resources became `@RestController`s, CDI scopes became Spring stereotypes
with constructor injection, exception mappers became one
`@RestControllerAdvice`, the WAR on Payara became an executable JAR with
embedded Tomcat, and settings moved from a config file loader to
`application.properties` + `@ConfigurationProperties`. All imports are
`jakarta.*`.
