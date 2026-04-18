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
