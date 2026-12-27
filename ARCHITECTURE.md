# Krikbuzz Live — Architecture

## Runtime components
React + Vite browser
  |-- REST /api/* --------------------------> Spring Boot controllers
  |                                             |-- Auth / JWT / roles
  |                                             |-- Match / scoreboard / summary
  |                                             |-- Predictions / leaderboard
  |                                             |-- Chat / moderation / rate limit
  |                                             |-- Ask Match / AI commentary
  |
  |-- WebSocket /ws ------------------------> MatchWebSocketHandler
                                                |
                                                v
                                         BallBroadcaster (local sessions)
                                                ^
                                                |
MatchSimulator -> MySQL (persist first) -> BallEventPublisher
                                            |              |
                                      local mode       Redis mode
                                         |                |
                                         +---------- Redis Pub/Sub
                                                          |
                                               every instance listener
                                                          |
                                               local BallBroadcaster


## Delivery lifecycle

1. `MatchSimulator` calculates the next legal-ball/over position using current-cycle deliveries.
2. It assigns the next globally increasing `seq` and persists the `Ball` row.
3. The persisted ball is converted to a `BallEvent` and published locally or through Redis.
4. Each application instance sends the event to its local WebSocket subscribers.
5. New/reconnecting clients subscribe before database replay begins. Live events arriving during replay are buffered and flushed in sequence order after replay completes.
6. Commentary generation runs asynchronously and stores one commentary row per match/ball sequence.

## Match cycles

The demo match restarts after completion. `seq` remains globally increasing, while `match_cycle` starts a new logical match. Scoreboard, Ask Match, summary, prediction locking and leaderboard calculations use only the latest cycle. Predictions are unique per `(user_email, match_id, match_cycle, innings, over_number)`.

## Prediction scoring

- Buckets: `0-5`, `6-10`, `11+`.
- One prediction per fan per innings/over/match cycle.
- Lock when the first delivery (including an illegal delivery) for that over is persisted.
- Score only after six legal deliveries: exact bucket = 10 points; adjacent bucket = 3 points.

## Redis multi-instance fanout

When `REDIS_ENABLED=true`, each backend publishes serialized `BallEvent` messages to `krikbuzz:match:balls`. Every instance subscribes to that channel and passes received events to its own `BallBroadcaster`. Redis pub/sub is transient; MySQL remains the source of truth and reconnect replay reads persisted balls. When Redis is disabled, the local publisher sends directly to the local broadcaster.

## AI boundaries

- Ask Match builds its prompt from persisted current-cycle match data and instructs the model to refuse when information is absent.
- Ball commentary is asynchronous and based on the saved delivery fields. A deterministic fallback is used when the AI provider is unavailable or rate-limited.
- AI output is not the source of truth for scores; persisted delivery data is.

## Known limitations before production

- Chat rate limiting is in-memory and is not shared across instances.
- Redis pub/sub is at-most-once transient delivery; reconnect replay from MySQL is the recovery mechanism.
- Admin provisioning is a trusted database operation, not public signup.
- The simulator is a demo generator, not a real scoring provider.
