# Dragon Bot

An automated bot that plays [Dragons of Mugloar](https://dragonsofmugloar.com/) and displays live game progress in a React dashboard.

## Architecture

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 (WebFlux), Maven |
| Frontend | React 19, TypeScript, Redux Toolkit, Vite |
| Live updates | Server-Sent Events (SSE) |

The backend calls the Dragons of Mugloar REST API, runs the game loop in a dedicated thread, and streams status updates to the frontend via SSE on `GET /game/status/stream`.

---

## Prerequisites

- **Java 21**
- **Node.js 20+**

You do **not** need Maven installed — the project includes the Maven wrapper (`mvnw`).

---

## Running in development

Both the backend and frontend must be running at the same time.

### 1 — Start the backend

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

The backend starts on **http://localhost:8080**.

### 2 — Start the frontend

```bash
cd frontend
npm install      # only needed the first time
npm run dev
```

The frontend starts on **http://localhost:5173** and automatically proxies all `/game/*` requests to the backend.

Open **http://localhost:5173** in your browser.

---

## Running tests

```bash
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

## How to use

1. Open the dashboard at **http://localhost:5173**
2. Click **Start Game** — the bot starts a new game and streams all events live
3. Watch the Activity Log for turn-by-turn results (missions, purchases, game over)
4. Click **Stop Game** to end the current game at any time
