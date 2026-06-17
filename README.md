# NayePankh VIMS — Swing Desktop Client

A staff/admin-facing **Java Swing** desktop client for the
[NayePankh VIMS REST API](../Backend). It is a thin client — the backend is the
single source of truth; this app holds no local database.

## Requirements
- **Java 21+**
- **Maven** (or use the backend's `./mvnw` if you prefer a wrapper)

## Configure the backend URL
The API base URL is read from `src/main/resources/config.properties`:

```properties
api.base.url=https://nayepankh-vims.onrender.com/api/v1
```

You can override it at runtime without rebuilding:

```bash
java -Dapi.base.url=http://localhost:8080/api/v1 -jar target/vims-client.jar
```

## Build & run
```bash
mvn clean package      # produces target/vims-client.jar (fat jar)
java -jar target/vims-client.jar
```

> First call after the backend has been idle may take 30–60s — Render's free tier
> cold-starts the service. The client uses a 60s timeout to accommodate this.

## Features
- **Dashboard** — active volunteers, upcoming campaigns, total hours, average fill
  rate, and top volunteers.
- **Volunteers** — list with city/skill/status filters + pagination; create, edit,
  toggle ACTIVE/INACTIVE (soft-delete), and view per-volunteer summary.
- **Campaigns** — list with status/type/upcoming filters + pagination; create
  (past dates blocked), edit, change status, and open a detail view.
- **Campaign details** — enrolled volunteers, attendance report, and actions to
  enroll an active volunteer, mark attendance (hours enabled only for ATTENDED),
  and cancel an enrollment.

## Server rules reflected in the UI
- Enroll only offered for UPCOMING/ACTIVE campaigns and ACTIVE volunteers.
- Hours can only be logged when an enrollment is marked ATTENDED.
- 400/404/409 responses from the server are shown as readable dialogs (validation
  field errors are listed inline), never stack traces.
- All network calls run off the Event Dispatch Thread via `SwingWorker`.

## Project layout
```
src/main/java/com/nayepankh/vims/client/
├── App.java                 # entry point, sets look & feel
├── api/                     # ApiClient, ApiException, Page<T>
├── model/                   # DTOs + enums mirroring the backend
├── ui/                      # MainFrame + tab panels and dialogs
└── util/SwingAsync.java     # background-call + error-dialog helper
```
