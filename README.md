# Krikbuzz Live

A real-time cricket match centre built with Spring Boot, MySQL, React and WebSockets. It includes a continuously simulated demo match, replayable live delivery feed, scoreboard, fan predictions and leaderboard, authenticated fan chat, AI match Q&A and AI-generated ball commentary.

## Features

- **Live match:** persisted ball-by-ball data with a monotonically increasing sequence number; demo match automatically restarts in a new match cycle.
- **Real-time delivery:** WebSocket endpoint replays missed deliveries after reconnect and then streams live events.
- **Scoreboard:** runs, wickets, legal-ball overs and run rate are calculated from persisted deliveries for the current match cycle.
- **Predictions:** one prediction per fan/innings/over/cycle; predictions lock when the first delivery of the over is recorded. Exact bucket = 10 points; adjacent bucket = 3 points. Only completed overs are scored.
- **Chat:** JWT-authenticated fan chat, message length validation, in-memory rate limiting and moderation.
- **AI:** match-context-only Ask Match and asynchronous ball commentary with a deterministic fallback when the AI provider is unavailable or rate-limited.
- **Innings summary:** current-cycle summary with three data-derived highlights per innings.
- **Multi-instance fanout (G1):** optional Redis pub/sub broadcasts saved ball events to WebSocket clients connected to any backend instance.

## Stack

- Java 21, Spring Boot 4.2.x, Spring MVC, Spring Security, Spring Data JPA
- MySQL 8+
- Spring WebSocket; optional Spring Data Redis
- React 19, Vite
- JJWT, BCrypt
- Groq-compatible chat completions API (optional; app has local fallbacks for commentary/moderation)

## Local setup

### 1. Database

Create the database and a dedicated user. Example:

```sql
CREATE DATABASE krikbuzz_live;
CREATE USER 'krikbuzz_user'@'localhost' IDENTIFIED BY 'change-me';
GRANT ALL PRIVILEGES ON krikbuzz_live.* TO 'krikbuzz_user'@'localhost';
FLUSH PRIVILEGES;
```

Set environment variables before starting the backend. `.env.example` lists all supported variables; Spring Boot does not automatically load a plain `.env` file.

PowerShell example:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/krikbuzz_live"
$env:DB_USERNAME="krikbuzz_user"
$env:DB_PASSWORD="change-me"
$env:JWT_SECRET="replace-with-a-long-random-secret"
$env:AI_CHAT_COMPLETIONS_URL="https://api.groq.com/openai/v1/chat/completions"
$env:AI_API_KEY="your-provider-key"
$env:AI_MODEL="openai/gpt-oss-20b"
```

### 2. Apply the prediction-cycle migration

For an existing database created before match-cycle predictions, inspect the current index first:

```sql
SHOW COLUMNS FROM predictions LIKE 'match_cycle';
SHOW INDEX FROM predictions;
```

If `match_cycle` is absent and the old unique index is named `uk_user_match_innings_over`, run `backend/src/main/resources/db/migration/V2__prediction_match_cycle.sql` once. If the column/index have already been migrated, do not run it again. Existing predictions are assigned to cycle 1.

### 3. Start backend

From `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend: `http://localhost:8080`

### 4. Start frontend

From `frontend`:

```powershell
npm install
npm run dev
```

Open `http://localhost:5173`.

## API

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/api/health` | Public | Health check |
| POST | `/api/auth/signup` | Public | Create FAN account (`email`, `password`, `name`) |
| POST | `/api/auth/login` | Public | Login (`email`, `password`) |
| GET | `/api/matches` | Public | List matches |
| GET | `/api/matches/{id}/balls?since=0` | Public | Persisted deliveries after sequence |
| GET | `/api/matches/{id}/scoreboard` | Public | Current-cycle scoreboard |
| GET | `/api/matches/{id}/summary` | Public | Current-cycle innings summary and highlights |
| GET | `/api/matches/{id}/commentary` | Public | Latest AI commentary |
| POST | `/api/matches/{id}/predictions` | FAN/ADMIN | Submit over prediction |
| GET | `/api/matches/{id}/leaderboard` | Public | Current-cycle leaderboard |
| GET | `/api/matches/{id}/chat` | Authenticated | Latest chat messages |
| POST | `/api/matches/{id}/chat` | Authenticated | Send chat message (`text`) |
| POST | `/api/matches/{id}/ask` | Authenticated | Ask match question (`question`) |
| POST | `/api/matches/{id}/simulate` | ADMIN | Admin simulation control endpoint |
| WS | `/ws?matchId=demo&since=0` | Public | Replay and stream ball events |

All authenticated HTTP endpoints use `Authorization: Bearer <token>`. Signup always creates a FAN; public signup cannot create an ADMIN.

### Promote an administrator

First sign up normally, then promote that account through a trusted database/admin process:

```sql
UPDATE app_users SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

Log in again after promotion to obtain a JWT containing the ADMIN role. Never expose this SQL as a public endpoint.

## Redis pub/sub (G1)

Redis is disabled by default for single-instance local development. For multi-instance deployment:

1. Provide a shared Redis instance reachable by every backend instance.
2. Set `REDIS_ENABLED=true`, `REDIS_HOST`, `REDIS_PORT`, and `REDIS_PASSWORD` on every backend instance.
3. Run the same database-backed application on each instance. Each instance subscribes to `krikbuzz:match:balls`; a saved delivery is published once and each instance fans it out to its local WebSocket subscribers.
4. Ensure your load balancer supports WebSocket upgrades.

For local Redis testing, run `docker compose -f docker-compose.redis.yml up -d`, then set `REDIS_ENABLED=true` in each backend process.

## Security and deployment notes

- Never commit `.env`, provider keys, database passwords or production JWT secrets.
- Set a unique, high-entropy `JWT_SECRET` in deployment. The fallback in `application.properties` is for local development only.
- Configure HTTPS/WSS, CORS, database credentials and Redis network access for the deployment environment.
- The chat rate limiter is in-memory; for strict multi-instance enforcement, move its counter to Redis before production.
- AI commentary uses a provider quota. The fallback commentary remains available when the provider is unavailable.
- The demo simulator runs every 3 seconds and writes one delivery per tick. Disable or guard the simulator in a real match-data deployment.

## Verification checklist

- [ ] `/api/health` returns `{"status":"ok"}`.
- [ ] Signup/login returns `{token,user}`; FAN can access predictions/chat/ask.
- [ ] FAN receives 403 from the ADMIN-only simulation endpoint; no token receives 401.
- [ ] Ball sequence increases; scoreboard overs count legal deliveries only.
- [ ] Reconnect with `since=<last-seq>` replays subsequent deliveries in order, then live events.
- [ ] A prediction is rejected after the over starts and duplicate prediction is rejected within a cycle.
- [ ] Exact and adjacent prediction scoring is correct after six legal balls.
- [ ] Chat moderation returns 422 and rate limiting returns 429.
- [ ] Ask Match refuses to invent details absent from current-cycle match data.
- [ ] Two backend instances with Redis enabled both deliver the same new ball to their local WebSocket clients.
- [ ] Production build and public/incognito smoke test pass.
