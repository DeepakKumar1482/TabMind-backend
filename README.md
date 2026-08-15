# TabMind — Backend

Spring Boot API. MongoDB.

## Scope

Backend is optional/support layer — TabMind core is local-first (IndexedDB + on-device AI in extension). Backend handles anything needing server persistence or cross-device sync, e.g.:

- User accounts / auth (if sync added)
- Cloud sync of workspaces/sessions/notes (optional, excluded from MVP per phased plan)
- MongoDB persistence layer mirroring frontend's local schema (workspaces, sessions, pages, notes, tags)

## Tech Stack

- Java 21 + Spring Boot
- MongoDB (Spring Data MongoDB)
- REST API
- Maven (wrapper included — `./mvnw`)

## Run

```
./mvnw spring-boot:run
```

Set `MONGODB_URI` env var to point at your MongoDB instance (defaults to `mongodb://localhost:27017/tabmind`).

For Phase 2 AI, put your Gemini key in `backend/.env` (gitignored, `.env.example` shows the shape):

```
GEMINI_API_KEY=your-key-here
```

Loaded automatically via [`spring-dotenv`](https://github.com/paulschwarz/spring-dotenv) into `${GEMINI_API_KEY}` (`application.yml` → `gemini.api.key`). Never commit `.env` or put the key in any file that gets `git add`ed — it's a live external API credential.

## Structure

```
backend/
├── src/main/java/com/tabmind/backend/
│   ├── controller/      # WorkspaceController, SessionController, PageController
│   ├── repository/      # WorkspaceRepository, SessionRepository, PageRepository (Spring Data MongoDB)
│   ├── model/            # Workspace, Session, Page, ReadStatus
│   ├── config/           # CorsConfig (chrome-extension://, localhost)
│   └── service/          # GeminiService — proxies summarization/tags to Gemini
└── src/main/resources/
    └── application.yml
```

## API (v1, CRUD only — no auth yet)

```
GET    /api/workspaces
POST   /api/workspaces
GET    /api/workspaces/{id}
DELETE /api/workspaces/{id}

GET    /api/sessions?workspaceId=
POST   /api/sessions
GET    /api/sessions/{id}
GET    /api/sessions/{id}/pages
DELETE /api/sessions/{id}          # cascades to its pages

GET    /api/pages
POST   /api/pages
POST   /api/pages/bulk
GET    /api/pages/{id}
PATCH  /api/pages/{id}             # note, readStatus, tags, summary
DELETE /api/pages/{id}

POST   /api/ai/process              # { title, content } -> { summary, tags[] } — proxies to Gemini
```

`id`, `createdAt`/`capturedAt` are server-assigned — set explicitly in each controller's create method (client-supplied values are ignored, not just defaulted, since Lombok's `@AllArgsConstructor` used by Jackson during deserialization silently nulls out field-initializer defaults for any property missing from the request body).

## Phase 2 — Gemini proxy (`GeminiService`, `AiController`)

Embeddings/semantic search stay on-device in the extension (Transformers.js, MiniLM — see `frontend/README.md` → Phase 2). Summarization + auto-tags go through this backend so the Gemini API key never ships inside the extension bundle (which anyone can unpack and read).

`POST /api/ai/process` (`AiController`) takes `{ title, content }`, calls `GeminiService.process()`, which:
1. Truncates combined title+content to 8000 chars.
2. Calls `generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent` with `responseMimeType: application/json` + a JSON schema (`{ summary: string, tags: string[] }`) so Gemini returns structured output directly — one call, no separate summarize/classify round trips.
3. Parses and returns `{ summary, tags }`.

Throws `IllegalStateException` (→ 500) if `GEMINI_API_KEY` isn't set — confirmed via smoke test that this fails cleanly with a clear message rather than crashing the app or leaking a stack trace with the key in it.

## Status

Model/repository/controller layer implemented and smoke-tested end-to-end against a local MongoDB (workspace → session → bulk pages → fetch by session). Phase 2 Gemini proxy implemented and compile/boot-verified (endpoint routes correctly, fails cleanly without a key); not yet smoke-tested with a real Gemini call end-to-end — do that once `GEMINI_API_KEY` is set in `.env`. Not yet done: service layer for the CRUD resources (only AI has a service so far), auth, Note/Tag as separate collections (tags currently inline on Page), tests beyond context-load.
