# StudentDB

StudentDB is a Spring Boot CRUD application for managing student records. It provides a simple Thymeleaf-based web UI at the root route and a REST API for creating, listing, updating, retrieving, and deleting students stored in PostgreSQL.

## Features

- Create, view, update, and delete student records
- Search students by ID from the web UI
- Validation for required fields, email uniqueness, date of birth, and class range
- REST API under `/api/students`
- PostgreSQL persistence through Spring Data JPA
- Environment-based configuration through `.env`

## Stack

- Java 25
- Spring Boot 4.1
- Spring Web MVC
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Maven Wrapper

## Project Structure

```text
StudentDB/
|- src/main/java/com/crud/StudentDB/
|  |- controller/
|  |- entity/
|  |- error/
|  |- ft/
|  |- repository/
|  |- service/
|- src/main/resources/
|  |- static/
|  |- templates/
|  |- application.yaml
|- src/test/java/com/crud/StudentDB/
|- .env.example
|- .gitignore
|- mvnw
|- mvnw.cmd
|- pom.xml
```

## Environment Setup

Create a local `.env` file in the project root based on `.env.example`.

Example values:

```env
SPRING_PROFILES_ACTIVE=local
DB_URL=jdbc:postgresql://localhost:5432/studentdb
DB_USERNAME=studentdb_user
DB_PASSWORD=change_me
DB_MAX_POOL_SIZE=5
DB_MIN_IDLE=0
PORT=8080
```

Required variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Optional variables:
- `SPRING_PROFILES_ACTIVE`
- `DB_MAX_POOL_SIZE`
- `DB_MIN_IDLE`
- `PORT`

## Running Locally

Start PostgreSQL and create a database, then run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Once the app is running:
- UI: `http://localhost:8080/`
- API: `http://localhost:8080/api/students`

## REST API

### List all students

```http
GET /api/students
```

### Get one student

```http
GET /api/students/{id}
```

### Create a student

```http
POST /api/students
Content-Type: application/json

{
  "name": "Ava Thomas",
  "dob": "2010-04-12",
  "email": "ava@example.com",
  "studentClass": 8
}
```

### Update selected fields

```http
PATCH /api/students/{id}
Content-Type: application/json

{
  "email": "ava.updated@example.com"
}
```

### Delete a student

```http
DELETE /api/students/{id}
```

## Notes

- The homepage is served by `PageController` and rendered from `src/main/resources/templates/index.html`.
- The frontend currently calls the backend at `http://localhost:8080/api/students` from `src/main/resources/static/script.js`.
- JPA schema mode is currently set to `update`, which is convenient for development but should be reviewed before production use.

## Security and Repo Hygiene

This cleanup removed the previous local `.env` file with live database credentials and replaced the checked-in example values with safe placeholders.

Additional hygiene changes:
- tightened `.gitignore` for Java, Maven, IDE, and local secret files
- removed editor-specific workspace files
- removed Spring Initializr boilerplate docs that were not project documentation
- preserved the existing `target/` build directory on disk as requested

Before sharing the repo publicly, do a final check that no real database credentials are present in `.env`, logs, or copied build/test artifacts.
