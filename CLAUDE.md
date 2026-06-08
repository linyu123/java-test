# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Run unit tests only
./mvnw test

# Run a single test class
./mvnw test -Dtest=UserServiceTest

# Run a specific test method
./mvnw test -Dtest=UserServiceTest#createUser_Success

# Run all tests including integration tests
./mvnw verify

# Run integration tests only (requires MySQL)
./mvnw failsafe:integration-test

# Build the application
./mvnw package

# Run the application (requires MySQL on localhost:3306)
./mvnw spring-boot:run

# Generate code coverage report
./mvnw verify
# Report at: target/jacoco/index.html
```

## Architecture

**Spring Boot 3.2.3 + MyBatis 3.0.3 + Java 21** application with standard layered architecture:

```
Controller → Service → Mapper (MyBatis interface + XML)
                ↓
         DTO/Entity objects
                ↓
         GlobalExceptionHandler
```

**Package structure:**
- `controller/` - REST endpoints (`/api/users`)
- `service/` - Business logic, transactional
- `mapper/` - MyBatis interfaces (XML in `src/main/resources/mapper/`)
- `entity/` - Domain objects (User, Car)
- `dto/` - Request/Response DTOs (CreateUserRequest, UpdateUserRequest, UserResponse)
- `exception/` - Custom exceptions + GlobalExceptionHandler
- `config/` - Configuration properties (XssProperties)
- `util/` - Utilities: Base62 encoding, XSS sanitizers (JsoupXssSanitizer, AntiSamyXssSanitizer), image detection

**Database:**
- Production: MySQL (configured in `application.yml`)
- Tests: H2 in-memory (configured in `application-test.yml`)
- Schema initialized via `schema.sql` / `data.sql`

## Key Configuration

**XSS Protection:** Configurable sanitizer via `xss.sanitizer` property (values: `jsoup` or `antisamy`). See `XssProperties.java` and `XSS_CONFIGURATION.md`.

**MyBatis:** XML mappers in `src/main/resources/mapper/`, auto-camelCase mapping enabled.

## Test Conventions

- Unit tests use Mockito with `@ExtendWith(MockitoExtension.class)` - no Spring context
- Integration tests use `@SpringBootTest` with H2 database
- Test files mirror source structure: `src/test/java/com/example/usermanagement/`
- `*Test.java` - unit tests (run with `mvn test`)
- `*IntegrationTest.java` - integration tests (run with `mvn verify`)