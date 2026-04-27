# Decision Log — Smart Task Manager API

This document captures the key decisions, trade-offs, and AI usage throughout the development of the Smart Task Manager API assignment.

---

## 1. Time Breakdown

| Phase | Time Spent | Details |
|-------|-----------|---------|
| **Understanding Requirements & Planning** | ~30 min | Read through the assignment brief, identified the three core endpoints, sketched out the package structure and decided on the AI mock approach before writing any code. |
| **Project Setup & Scaffolding** | ~30 min | Initialized the Spring Boot project via Spring Initializr, configured `pom.xml` dependencies (Web, Validation, Lombok), set up the package structure (`controller`, `service`, `model`, `dto`, `exception`). |
| **Core API Implementation** | ~1.5 hr | Built the `Task` model, enums (`TaskStatus`, `TaskPriority`), DTOs (`TaskCreateRequest`, `TaskResponse`), `TaskService` with `ConcurrentHashMap` storage, and `TaskController` with all three endpoints. |
| **AI Priority Suggestion** | ~45 min | Designed the `AIPriorityResponse` DTO, implemented the keyword-based `AIService`, integrated it into the task creation flow so every new task gets an AI-suggested priority. |
| **Error Handling & Validation** | ~30 min | Added `@NotBlank` validation on the request DTO, built `GlobalExceptionHandler` with handlers for `ResourceNotFoundException`, validation errors, and a generic fallback. |
| **Testing & Polish** | ~45 min | Manual testing of all endpoints via Postman, created the Postman collection export, added the `RootController` welcome endpoint, wrote the README, and cleaned up code formatting. |
| **Total** | **~4.5 hr** | |

---

## 2. Where AI (Coding Assistants) Was Used — and Why

I used AI coding assistants during development for specific, well-scoped tasks:

| Area | How AI Helped | Why |
|------|--------------|-----|
| **Boilerplate generation** | Generated the initial Lombok-annotated model and DTO classes. AI is faster than manually typing `@Data`, `@Builder`, `@AllArgsConstructor`, etc. for multiple classes. | Boilerplate is mechanical — there's no design judgment involved. Saves 10–15 minutes. |
| **Exception handler structure** | Asked AI for a `@RestControllerAdvice` template that handles validation errors and custom exceptions. Adapted the output to fit the project's error response format. | I've written these before but rarely from memory. AI gives a correct starting template faster than searching Stack Overflow. |
| **README drafting** | Used AI to generate a first draft of the README structure and endpoint documentation. Edited it significantly afterward for accuracy and tone. | Documentation is tedious to write from scratch. Getting a draft and editing is 3× faster than writing line by line. |

**Key principle:** AI was used as a *productivity tool* for low-judgment tasks, not as a substitute for architectural decisions or business logic.

---

## 3. Where AI Was NOT Used — and Why

| Area | Why Manual |
|------|-----------|
| **Architecture & package structure** | The decision to separate into `controller → service → model → dto → exception` was based on my own experience with Spring Boot projects. AI tends to dump everything into one or two files unless explicitly prompted otherwise. |
| **`AIService` logic design** | The keyword-matching approach and the decision to return both a priority and a reasoning string were design choices I made to demonstrate extensibility. AI wouldn't know the assignment's intent well enough to make this call. |
| **`ConcurrentHashMap` + `AtomicLong` choice** | Choosing thread-safe in-memory storage over a simple `HashMap` or `ArrayList` was a deliberate trade-off. AI often defaults to `ArrayList` for in-memory storage, which isn't safe for concurrent web requests. |
| **Error handling strategy** | Decided which exceptions to handle, what HTTP status codes to return, and whether to use a record vs. a class for `ErrorResponse`. These are judgment calls that vary per project. |
| **Trade-off decisions** | Every "what to skip" decision (no database, no tests, no auth) was made manually based on time constraints and assignment priorities. |

---

## 4. Bad AI Outputs (Caught and Fixed)

### Bad Output #1: AI suggested using `ArrayList` for in-memory storage

When I asked AI to scaffold the `TaskService`, it initially generated this:

```java
@Service
public class TaskService {
    private final List<Task> tasks = new ArrayList<>();
    private long nextId = 1;

    public TaskResponse createTask(TaskCreateRequest request) {
        Task task = new Task();
        task.setId(nextId++);
        // ...
        tasks.add(task);
        return mapToResponse(task);
    }

    public TaskResponse completeTask(Long id) {
        Task task = tasks.stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        // ...
    }
}
```

**Problems:**
1. **`ArrayList` is not thread-safe.** Concurrent POST requests could cause `ConcurrentModificationException` or data corruption. Spring Boot handles requests on multiple threads by default.
2. **`nextId++` is not atomic.** Two simultaneous requests could receive the same ID.
3. **`completeTask` uses a linear scan** (`stream().filter()`) instead of O(1) map lookup.

**Fix:** Replaced with `ConcurrentHashMap<Long, Task>` for thread-safe storage and `AtomicLong` for atomic ID generation. Lookup by ID becomes a direct `map.get(id)` call — O(1) instead of O(n).

---

### Bad Output #2: AI generated an overly complex AI service with fake OpenAI HTTP calls

When I asked AI to implement the priority suggestion feature, it generated a full `RestTemplate`-based OpenAI integration with hardcoded prompt templates, JSON parsing, and retry logic:

```java
@Service
public class AIService {
    @Value("${openai.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public AIPriorityResponse suggestPriority(String title, String description) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt = "Analyze this task and return priority as JSON: " + title;
        Map<String, Object> body = Map.of(
            "model", "gpt-3.5-turbo",
            "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        ResponseEntity<String> response = restTemplate.exchange(
            "https://api.openai.com/v1/chat/completions",
            HttpMethod.POST, new HttpEntity<>(body, headers), String.class);

        // Parse JSON response...
        return parseResponse(response.getBody());
    }
}
```

**Problems:**
1. **Requires an API key to run.** A reviewer can't test the app without configuring an OpenAI account and adding billing. This is a non-starter for an assignment.
2. **No fallback.** If the API is down or the key is invalid, the entire task creation flow breaks.
3. **Over-engineered for the scope.** The assignment asked for AI-powered suggestions — it didn't mandate a live integration.

**Fix:** Stripped it down to a simple keyword-based heuristic that runs locally with zero configuration. The method signature and return type (`AIPriorityResponse`) stayed the same, so swapping in a real implementation later requires changing only the method body — no interface changes.

---

## 5. Trade-offs Made

### Simplicity vs. Scalability

| Decision | Simplicity Win | Scalability Cost | Justification |
|----------|---------------|-----------------|---------------|
| `ConcurrentHashMap` over JPA/H2 | Zero config, no database setup, instant startup | Data is lost on restart, no query capabilities, no relationships | For a demo API with 3 endpoints, persistence adds complexity without demonstrating any new skill. The API contract is identical regardless of storage. |
| Keyword-based AI mock | Works offline, deterministic, no API key needed | Only catches a few keywords, no semantic understanding | The mock proves the architecture works. Real AI is a config change, not a redesign. |
| No tests | Saved ~1 hour of development time | No regression safety net, harder to refactor | With only 3 endpoints and manual Postman testing, the risk is low. Tests would be the first addition given more time. |
| Single `PATCH` action (complete only) | Simple endpoint, clear intent | Can't update title, description, or priority | Full `PUT` support wasn't in the core requirements. Keeping scope tight avoids half-finished features. |
| No DTOs for error responses (used inline record) | Fast to implement, less boilerplate | Inconsistent error shape if more error types are added | The `ErrorResponse` record inside the handler is sufficient for 2-3 error types. Would extract to a standalone class if error handling grows. |

### Architecture vs. Speed

- **Chose clean architecture** (separate packages for controller, service, model, dto, exception) even though it's more files. A flat structure would have been faster to set up but harder to navigate during review. Clean separation also makes it trivial to add features like database persistence or real AI without touching unrelated layers.

---

## 6. What I Would Improve With More Time

### High Priority
1. **Unit & Integration Tests** — `MockMvc` tests for all three endpoints, service-layer tests with Mockito for `AIService`. This is the most impactful missing piece.
2. **Persistent Storage with H2/PostgreSQL** — Replace `ConcurrentHashMap` with Spring Data JPA. H2 for dev, PostgreSQL for production. Add Flyway for schema versioning.
3. **Real OpenAI Integration with Fallback** — Call the OpenAI API in `AIService`, but fall back to keyword matching if the API is unavailable or the key is missing. This gives the best of both approaches.

### Medium Priority
4. **Filtering & Sorting** — `GET /tasks?status=PENDING&priority=HIGH&sort=createdAt,desc`. Essential for any real task manager.
5. **Pagination** — Return paginated results with `page`, `size`, `totalElements` metadata instead of dumping all tasks.
6. **Full Task Update** — `PUT /tasks/{id}` to edit title, description, and allow manual priority override.
7. **Swagger/OpenAPI Docs** — Add `springdoc-openapi-starter-webmvc-ui` for auto-generated, interactive API documentation.

### Lower Priority
8. **Docker Support** — `Dockerfile` + `docker-compose.yml` for one-command setup with database.
9. **Rate Limiting** — Protect the AI endpoint from abuse if using a real paid API.
10. **Audit Fields** — Add `createdAt`, `updatedAt` timestamps to the `Task` model.
