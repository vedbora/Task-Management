# Smart Task Manager API

A clean, minimal Spring Boot backend API for managing tasks with AI-powered priority suggestions.

Built as a technical assignment to demonstrate clean architecture, RESTful design, and extensible AI integration — all within a realistic time constraint.

## Tech Stack

| Layer        | Technology                     |
|--------------|--------------------------------|
| Framework    | Spring Boot 3.2.5              |
| Language     | Java 17                        |
| Build Tool   | Maven                          |
| Validation   | Jakarta Bean Validation        |
| Boilerplate  | Lombok                         |
| Storage      | In-Memory (`ConcurrentHashMap`)|

## Features

- **Task Management** — Create, list, and mark tasks as completed via REST endpoints.
- **AI Priority Suggestion** — Automatically analyzes task title and description to suggest a priority level (`LOW` / `MEDIUM` / `HIGH`) with reasoning.
- **In-Memory Storage** — Uses `ConcurrentHashMap` with `AtomicLong` ID generation for thread-safe, database-free execution.
- **Input Validation** — Enforces required fields using Jakarta validation annotations.
- **Global Exception Handling** — Returns structured error responses for missing resources, validation failures, and unexpected errors.
- **Structured Logging** — Detailed SLF4J logs for task operations and AI analysis.

## Project Structure

```
src/main/java/com/smarttaskmanager/
├── controller/       # REST API endpoints (TaskController, RootController)
├── service/          # Business logic (TaskService) and AI integration (AIService)
├── model/            # Task entity and enums (TaskStatus, TaskPriority)
├── dto/              # Request/Response DTOs (TaskCreateRequest, TaskResponse, AIPriorityResponse)
└── exception/        # Custom exceptions and global error handler
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## How to Run

1. **Clone the repository**:
    ```bash
    git clone <repository-url>
    cd smart-task-manager
    ```

2. **Build the project**:
    ```bash
    mvn clean install
    ```

3. **Run the application**:
    ```bash
    mvn spring-boot:run
    ```

The API will be available at `http://localhost:8080`.

## Postman Collection

A pre-configured Postman collection is included for quick testing: `smart_task_manager_postman.json`.

1. Open Postman.
2. Click **Import**.
3. Drag and drop the `smart_task_manager_postman.json` file.
4. All endpoints will be pre-configured with sample request bodies.

## API Endpoints

### 1. Create a Task
- **URL**: `POST /tasks`
- **Request Body**:
  ```json
  {
    "title": "Fix critical production bug",
    "description": "The checkout page is crashing for some users."
  }
  ```
- **Response**: `201 Created`
  ```json
  {
    "id": 1,
    "title": "Fix critical production bug",
    "description": "The checkout page is crashing for some users.",
    "status": "PENDING",
    "priority": "HIGH",
    "priorityReasoning": "The task contains urgent keywords suggesting high priority."
  }
  ```

### 2. List All Tasks
- **URL**: `GET /tasks`
- **Response**: `200 OK`
  ```json
  [
    {
      "id": 1,
      "title": "Fix critical production bug",
      "description": "...",
      "status": "PENDING",
      "priority": "HIGH",
      "priorityReasoning": "..."
    }
  ]
  ```

### 3. Mark Task as Completed
- **URL**: `PATCH /tasks/{id}`
- **Response**: `200 OK`
  ```json
  {
    "id": 1,
    "title": "Fix critical production bug",
    "description": "...",
    "status": "COMPLETED",
    "priority": "HIGH",
    "priorityReasoning": "..."
  }
  ```

## AI Usage Strategy

The `AIService` currently uses a **keyword-based heuristic** to mock AI behavior. This was a deliberate choice:

- **No external API key required** — the application runs immediately out of the box with zero configuration.
- **Deterministic and testable** — keyword matching produces consistent, predictable results that are straightforward to validate.
- **Demonstrates the integration pattern** — the service layer is cleanly separated, so swapping the implementation has no impact on the controller or model layers.

**Extending to a real AI provider:**

To integrate with OpenAI (or any LLM provider), the only file that changes is `AIService.java`:

1. Add `openai.api.key` to `application.properties`.
2. Add an HTTP client dependency (e.g., Spring `WebClient` or `RestTemplate`).
3. Replace the keyword logic in `suggestPriority()` with an API call that sends the task title/description as a prompt and parses the response into the existing `AIPriorityResponse` DTO.

No other layers need to change — the controller, DTOs, and service interface remain identical.

## Trade-offs

| Decision | Rationale |
|----------|-----------|
| **In-memory storage over a database** | Eliminates setup friction (no Docker, no DB install). Acceptable for a demo — the `ConcurrentHashMap` is thread-safe and sufficient for showcasing the API contract. |
| **Mock AI over real OpenAI integration** | Avoids API key management and rate-limit concerns during review. The keyword heuristic is good enough to demonstrate the feature's intent. |
| **No unit/integration tests** | Time was prioritized on clean architecture and a working API. The codebase is small enough to verify manually via Postman. |
| **No pagination on `GET /tasks`** | Not needed for a demo dataset. Would be essential at scale. |
| **No authentication/authorization** | Out of scope for the assignment. Would be added via Spring Security in production. |
| **PATCH only marks complete** | A full update endpoint (`PUT`) was deferred to keep scope tight. |

## Future Improvements

Given more time, the following would be prioritized:

1. **Real OpenAI Integration** — Replace the keyword mock with actual GPT API calls, including retry logic and graceful fallback if the API is unavailable.
2. **Persistent Storage** — Swap `ConcurrentHashMap` for Spring Data JPA with H2 (dev) and PostgreSQL (prod), using Flyway for schema migrations.
3. **Unit & Integration Tests** — JUnit 5 + MockMvc for controller tests, Mockito for service-layer tests. Target critical paths: task creation, AI suggestion, and error handling.
4. **Filtering & Pagination** — Add query parameters to `GET /tasks` for filtering by status/priority and paginated responses.
5. **Full Task Update** — `PUT /tasks/{id}` to allow editing title, description, and manual priority override.
6. **API Documentation** — Integrate SpringDoc OpenAPI (Swagger UI) for auto-generated, interactive API docs.
7. **Containerization** — Add a `Dockerfile` and `docker-compose.yml` for one-command setup.
