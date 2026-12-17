# Clean Architecture Plan - Kilasy Project

## Current State Analysis

**Violations of SOLID:**
- **S** - Controllers mix HTTP, business logic, and data access
- **O** - No abstraction, hard to extend without modifying controllers
- **L** - No interfaces, concrete `JdbcTemplate` used directly
- **I** - No interfaces at all
- **D** - High-level modules depend on low-level (`JdbcTemplate`, `JavaMailSender`)

**Violations of CUPID:**
- **C** - Not composable, tight coupling between layers
- **U** - Controllers do too many things (Unix philosophy: "do one thing well")
- **P** - Business logic scattered across 3 places (predictability)
- **I** - Not idiomatic Spring (no `@Service`, `@Repository`, proper layering)
- **D** - Anemic domain model (`Exercise` is just getters/setters)

## Target Architecture

```
hei.school
├── KilasyApplication.java
├── config/                  # Spring configuration
├── controller/              # REST endpoints only (thin)
│   ├── ExerciseController.java
│   ├── SubmissionController.java
│   ├── StudentController.java
│   └── CsvExportController.java
├── dto/                     # Data Transfer Objects (API contracts)
│   ├── request/
│   │   ├── CreateExerciseRequest.java
│   │   ├── SubmitRequest.java
│   │   ├── GradeRequest.java
│   │   └── StartExerciseRequest.java
│   └── response/
│       ├── ExerciseResponse.java
│       ├── SubmissionResponse.java
│       ├── GradeResponse.java
│       ├── TranscriptResponse.java
│       └── StartExerciseResponse.java
├── service/                 # Business logic (use cases)
│   ├── ExerciseService.java
│   ├── SubmissionService.java
│   ├── GradeService.java
│   ├── StudentService.java
│   └── NotificationService.java
├── repository/              # Data access abstractions
│   ├── ExerciseRepository.java
│   ├── SubmissionRepository.java
│   ├── StudentRepository.java
│   └── TeacherRepository.java
├── repository/jdbc/         # JDBC implementations
│   ├── JdbcExerciseRepository.java
│   ├── JdbcSubmissionRepository.java
│   ├── JdbcStudentRepository.java
│   └── JdbcTeacherRepository.java
├── domain/                  # Rich domain models
│   ├── Exercise.java
│   ├── Submission.java
│   ├── Student.java
│   ├── Teacher.java
│   ├── Grade.java
│   └── valueobjects/
│       ├── Email.java
│       ├── Phone.java
│       └── Reference.java
├── exception/               # Custom exceptions
│   ├── EntityNotFoundException.java
│   ├── BusinessRuleViolationException.java
│   └── GlobalExceptionHandler.java
└── util/                    # Shared utilities
    └── GradeCalculator.java
```

## Implementation Steps (Incremental)

### Phase 1: Foundation (No Breaking Changes)

1. **Create package structure** - Add new packages under `hei.school`
2. **Extract domain models** - Create rich `Exercise`, `Submission`, `Student`, `Teacher`, `Grade` classes with behavior
3. **Create DTOs** - Request/Response objects for API contracts
4. **Create repository interfaces** - Define contracts for data access
5. **Implement JDBC repositories** - Move SQL queries from controllers to repository implementations
6. **Add GlobalExceptionHandler** - Centralized error handling

### Phase 2: Service Layer

7. **Create services** - Move business logic from controllers to services:
   - `ExerciseService` - exercise CRUD, start logic
   - `SubmissionService` - submission validation, creation
   - `GradeService` - grading logic, penalty calculation (single source of truth)
   - `StudentService` - student queries, transcript building
   - `NotificationService` - email/SMS sending (abstraction for future providers)
8. **Extract GradeCalculator** - Shared utility for grade/penalty calculation (used by GradeService, CsvExport)

### Phase 3: Controller Refactoring

9. **Refactor controllers** - Make them thin:
   - Only handle HTTP concerns (request mapping, response status, serialization)
   - Delegate to services
   - Map DTOs ↔ Domain objects
10. **Add validation** - Use `@Valid` on DTOs, move validation logic out of controllers

### Phase 4: Testing & Quality

11. **Add unit tests** - For services, repositories, domain logic, GradeCalculator
12. **Add integration tests** - For controllers, repository implementations
13. **Run lint/checks** - Ensure code quality

## Git Workflow (Conventional Commits)

**At each step (1-13):**
```bash
# Stage changes
git add -A

# Commit with conventional message
git commit -m "<type>(<scope>): <description>"

# Push to remote
git push origin <branch>
```

**Commit Types:**
- `feat` - New feature (new service, repository, DTO)
- `refactor` - Code restructuring (moving logic, extracting classes)
- `test` - Adding tests
- `fix` - Bug fixes
- `chore` - Build/config changes

**Example commits per phase:**

| Step | Commit Message |
|------|----------------|
| 1 | `refactor(arch): create layered package structure` |
| 2 | `feat(domain): add rich Exercise, Submission, Student, Teacher, Grade models` |
| 3 | `feat(dto): add request/response DTOs for API contracts` |
| 4 | `feat(repo): add repository interfaces for Exercise, Submission, Student, Teacher` |
| 5 | `feat(repo): implement JDBC repositories with SQL queries` |
| 6 | `feat(exception): add GlobalExceptionHandler and custom exceptions` |
| 7 | `feat(service): add ExerciseService, SubmissionService, GradeService, StudentService, NotificationService` |
| 8 | `feat(util): extract GradeCalculator for shared penalty logic` |
| 9 | `refactor(controller): thin controllers delegating to services` |
| 10 | `feat(validation): add @Valid DTO validation` |
| 11 | `test(unit): add unit tests for services, repositories, domain, GradeCalculator` |
| 12 | `test(integration): add integration tests for controllers and repositories` |
| 13 | `chore(lint): run lint and type checks` |

**Branch strategy:** Create feature branch `refactor/clean-architecture` from `main`, push each commit, open PR at the end.

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| **Layered packages** | Clear separation of concerns, follows Spring conventions |
| **Interfaces for repositories** | Dependency Inversion - services depend on abstractions |
| **Rich domain models** | Encapsulate behavior (e.g., `Submission.isLate()`, `Exercise.isTimed()`) |
| **Single GradeCalculator** | Eliminates duplicate penalty logic in 3 places |
| **NotificationService interface** | Open/Closed - can add WhatsApp, Push without changing grading logic |
| **DTOs for API** | Decouples API from domain, enables versioning |

## Risk Mitigation

- **Incremental commits** - Each phase can be merged independently
- **Keep old code working** - New code alongside old, then switch
- **Database unchanged** - No schema migrations needed
- **Tests at each phase** - Verify behavior preserved

## Validation Plan

1. **Manual testing** - All existing endpoints work identically
2. **Unit tests** - Cover grade calculation, business rules, domain logic
3. **Integration tests** - Full request/response cycles
4. **Run application** - `./mvnw spring-boot:run` with docker-compose

## Open Questions

- [ ] Should `Exercise` and `Submission` be JPA entities or stay as domain objects with JDBC repositories?
- [ ] Add pagination to list endpoints?
- [ ] Add OpenAPI/Swagger documentation?