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

## Structure

```
backend/
├── src/main/java/com/tabmind/backend/
│   ├── controller/      # WorkspaceController, SessionController, PageController
│   ├── repository/      # WorkspaceRepository, SessionRepository, PageRepository (Spring Data MongoDB)
│   ├── model/            # Workspace, Session, Page, ReadStatus
│   ├── config/           # CorsConfig (chrome-extension://, localhost)
│   └── service/          # not yet needed — controllers call repositories directly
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
```

`id`, `createdAt`/`capturedAt` are server-assigned — set explicitly in each controller's create method (client-supplied values are ignored, not just defaulted, since Lombok's `@AllArgsConstructor` used by Jackson during deserialization silently nulls out field-initializer defaults for any property missing from the request body).

## Phase 2 — Local AI (no backend changes)

TabMind's AI (summarization, embeddings, semantic search, auto-tags) runs **entirely on-device in the extension's dashboard** via Transformers.js — see `frontend/README.md` → Phase 2. Nothing in this repo changes: no new endpoints, no embedding storage server-side, no model calls. `Page.embedding` / `Page.summary` fields already existed in the `model/Page.java` schema from Phase 1 and are only ever written by the frontend directly to IndexedDB — this API doesn't touch them yet.

This backend stays relevant only if/when cloud sync is added later (out of MVP scope) — at that point `Page.embedding`/`summary`/`tags` synced from a client would flow through the existing `PATCH /api/pages/{id}` endpoint, no schema change needed.

## Status

Model/repository/controller layer implemented and smoke-tested end-to-end against a local MongoDB (workspace → session → bulk pages → fetch by session). Phase 2 (local AI) is a frontend-only phase — no backend work required, confirmed above. `.env` loading (`DotenvEnvironmentPostProcessor`, `MONGODB_URI` override) still available for future server-side config, unrelated to AI. Not yet done: service layer, auth, Note/Tag as separate collections (tags currently inline on Page), tests beyond context-load.
