# Sun Baby Student Service (`sunbaby-student-service`)

**Student, Authentication, Batch, and Attendance Microservice** for the **Sun Baby English Student Management System** (ITS 2130 – Enterprise Cloud Architecture).

## Role in Architecture
- **Parent Repository:** `sunbaby-backend-services` (Git submodule)
- **Port:** `8081`
- **Database:** MySQL 8.0 (`db_student`, managed via Flyway `db/migration`)
- **Stack:** Java 25, Spring Boot `4.0.10`, Spring Cloud `2025.1.5`, Spring Data JPA, Spring Security (RS256 JWT + BCrypt), Nimbus JOSE+JWT

## Implemented Capabilities (Phase 2)
- **RS256 JWT Auth & JWKS:** `/api/v1/auth/login`, `/refresh`, `/logout`, `/me`, `/change-password`, and `/.well-known/jwks.json`
- **RBAC & Ownership Guards:** `ROLE_ADMIN`, `ROLE_TEACHER`, `ROLE_STUDENT`, `ROLE_PARENT` with `@studentAccessGuard`
- **User & Academic Management:** Users, Academic Levels, Class Batches, Students (`SBE-YYYY-XXXX`), Guardians, Attendance Sessions & Summaries
- **Internal Inter-Service APIs:** `/internal/v1/students/{studentId}`, `/internal/v1/batches/{batchId}/roster`, `/internal/v1/students/active-summary`

## Build, Test & Run (Java 25, Non-Containerized)

```powershell
$env:JAVA_HOME = "C:\Users\USER\.jdks\jdk-25.0.5.1+2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# Build & run all unit, repository, controller, security, and integration tests
mvn clean test package

# Run against MySQL 8.0 (provide credentials via environment variables)
$env:MYSQL_HOST = "localhost"
$env:MYSQL_DATABASE = "db_student"
$env:MYSQL_USERNAME = "root"
$env:MYSQL_PASSWORD = "<your-mysql-password>"
java -jar target/sunbaby-student-service-0.1.0-SNAPSHOT.jar
```
