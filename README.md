# BookVault

BookVault is a Spring Boot 3 backend for a small library management system. It implements CRUD APIs for books and members, JWT-secured borrowing and returns, dynamic book filtering, member search, overdue loan processing, Caffeine caching, and the required test coverage from the assignment.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring Security with JWT
- Spring Data JPA
- H2 in-memory database
- Caffeine cache
- Maven Wrapper

## How To Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Useful URLs:

- H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bookvault`

Seeded login credentials:

- Librarian: `librarian` / `librarian123`
- Member: `member` / `member123`

## Design Decisions

- All API responses use a consistent envelope with `data`, `error`, and `timestamp`.
- Validation lives on request DTOs, while cross-entity rules such as active-loan limits and suspended-member checks are enforced in the service layer.
- H2 runs in PostgreSQL compatibility mode so moving to PostgreSQL later is mostly a datasource change.
- The book catalogue endpoint is cached with Caffeine. Cache eviction uses `allEntries = true` on book create, update, and delete so filtered list variants never return stale data.
- JWT auth is stateless, and authorization is enforced both in Spring Security and in service/controller checks for member-specific actions.
- Overdue processing is handled by a scheduled scan that marks active loans as overdue and publishes an application event. The event listener runs asynchronously and logs a notification message.

## Trade-Offs

- I used `schema.sql` and `data.sql` for speed instead of adding Flyway migrations.
- The member role has one seeded linked member account, which keeps the ownership checks simple for the practical round.
- Caching is applied to the book list endpoint rather than individual entities because that is the catalogue endpoint explicitly called out in the assignment.

## Testing

The project includes:

- `@WebMvcTest` for the book controller
- `@DataJpaTest` for dynamic filtering with Specifications
- `@SpringBootTest` integration coverage for borrow and return
- A negative integration test for unavailable copies
- A transactional rollback test that proves partial borrow changes do not persist on failure

Run tests with:

```bash
./mvnw test
```

## Improvements With More Time

- Add Flyway migrations and environment-specific config profiles
- Introduce OpenAPI documentation and request/response examples
- Add refresh-token support and stronger audit logging
- Expand member-specific APIs beyond the seeded demo account
- Add more fine-grained monitoring and structured domain events
