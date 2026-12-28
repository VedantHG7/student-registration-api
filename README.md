# Student Registration REST API

Backend REST API enabling college administrators to register and look up students, built with **Java 21**, **Spring Boot 3.4**, **Spring Data JPA**, **Jakarta Bean Validation**, and **MySQL 8.4**.

## Features

- Register students (`POST /api/v1/students`) with required-field validation and trimmed inputs
- Case-insensitive email uniqueness enforced at both the service layer and via a MySQL unique constraint (`uk_students_email`)
- Read endpoints (`GET /api/v1/students` and `GET /api/v1/students/{id}`)
- Consistent error responses (`400 Bad Request`, `404 Not Found`, `409 Conflict`, `500 Internal Server Error`) via `GlobalExceptionHandler`
- Local MySQL 8.4 setup via Docker Compose
- Importable Postman collection and environment with automated test assertions

## Tech Stack

- Java 21
- Spring Boot 3.4.3 (Web, Data JPA, Validation)
- MySQL 8.4 (`mysql-connector-j`)
- Maven 3.9+
- JUnit 5, Mockito, MockMvc, H2 (MySQL compatibility mode for automated tests)

## Project Structure

```text
student-registration-api/
├── docker-compose.yml
├── pom.xml
├── postman/
│   ├── student-registration-api.postman_collection.json
│   └── student-registration-local.postman_environment.json
└── src/
    ├── main/java/com/college/studentregistration/
    │   ├── StudentRegistrationApplication.java
    │   ├── controller/StudentController.java
    │   ├── dto/
    │   │   ├── ApiErrorResponse.java
    │   │   ├── StudentRegistrationRequest.java
    │   │   └── StudentResponse.java
    │   ├── entity/Student.java
    │   ├── exception/
    │   │   ├── DuplicateEmailException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── StudentNotFoundException.java
    │   ├── repository/StudentRepository.java
    │   └── service/
    │       ├── StudentService.java
    │       └── impl/StudentServiceImpl.java
    ├── main/resources/application.yml
    └── test/
        ├── java/com/college/studentregistration/
        │   ├── StudentControllerIntegrationTest.java
        │   └── StudentServiceTest.java
        └── resources/application-test.yml
```

## Getting Started

### 1. Start MySQL

```bash
docker compose up -d
```

Default database settings (overridable via environment variables):

| Variable | Default |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `student_registration_db` |
| `DB_USERNAME` | `student_user` |
| `DB_PASSWORD` | `student_pass` |
| `SERVER_PORT` | `8080` |

### 2. Run Automated Tests

```bash
mvn test
```

### 3. Start the Application

```bash
mvn spring-boot:run
```

The API runs on `http://localhost:8080`.

## API Endpoints

| Method | Path | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/v1/students` | Register a new student | `201 Created` (with `Location` header) |
| `GET` | `/api/v1/students` | List all registered students | `200 OK` |
| `GET` | `/api/v1/students/{id}` | Retrieve a student by ID | `200 OK` |

### Register Student Request

```json
{
  "firstName": "Aarav",
  "lastName": "Sharma",
  "email": "aarav.sharma@college.edu",
  "dateOfBirth": "2004-05-15",
  "phoneNumber": "+91 9876543210",
  "department": "Computer Science",
  "enrollmentYear": 2026
}
```

### Validation Rules

- `firstName`, `lastName`: required, max 50 chars, letters/spaces/hyphens/apostrophes/periods
- `email`: required, valid email format, max 254 chars, normalized to lowercase and unique
- `dateOfBirth`: required, ISO date (`YYYY-MM-DD`), must be in the past
- `phoneNumber`: required, 8–20 chars (`+`, digits, spaces, `-`, `.`, parentheses)
- `department`: required, 2–100 chars
- `enrollmentYear`: required, integer between `1950` and `2100`

### Error Response Format

```json
{
  "timestamp": "2026-12-28T05:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/students",
  "fieldErrors": {
    "email": "Email must be a valid email address"
  }
}
```

## Testing with Postman

1. Import `postman/student-registration-api.postman_collection.json` and `postman/student-registration-local.postman_environment.json` into Postman.
2. Select the **Student Registration Local** environment.
3. Run the collection in order to verify:
   - `201 Created` registration with `Location` header and normalized email
   - `409 Conflict` on duplicate email
   - `400 Bad Request` on invalid fields
   - `200 OK` listing all students and fetching by ID
   - `404 Not Found` on a missing student ID
