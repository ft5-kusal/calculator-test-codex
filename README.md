# Scientific Calculator

Standalone web calculator with Standard, Scientific, and Graphing modes.

## Structure

- `apps/api` - Spring Boot 3.5 calculator engine and SQLite-backed history
- `apps/web` - Next.js TypeScript frontend with shadcn-style components

## Prerequisites

- Node.js 20.9+
- Java 21+
- Gradle 8.14+ installed locally

## Run

```powershell
npm install
npm run dev
```

The frontend runs on `http://localhost:3000` and proxies calculator calls to the backend on `http://localhost:8080`.

To run services separately:

```powershell
npm run dev:web
gradle :apps:api:bootRun
```

## API

- `POST /api/calculate` evaluates a single expression and stores it in history
- `POST /api/graph` samples an expression over an x range
- `GET /api/history` returns recent calculations
- `DELETE /api/history` clears history
