# Student Mark Management System

A full-stack mini-project following the Student Mark Management System specification.

## Technology
- Java 17, Spring Boot 3.3.5, Maven
- Spring Web, Spring Data JPA, Bean Validation
- **H2 embedded database** (no MySQL installation or server required)
- HTML5, Bootstrap 5, Vanilla JavaScript (`fetch()`)

## Four-layer architecture
1. **Presentation:** `MarkController` exposes REST endpoints; Bootstrap frontend is served from `src/main/resources/static/`.
2. **Business:** `MarkService` and `MarkServiceImpl` perform CRUD, validation and top-scorer ranking.
3. **Persistence:** `StudentMark` entity and `MarkRepository` using Spring Data JPA.
4. **Database:** H2 database with a `StudentMarks` table.

## Database setup
No database installation or manual database creation is needed. The project uses an embedded, file-based H2 database.
- JDBC URL: `jdbc:h2:file:./data/student_marks_db;MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE`
- Username: `sa`
- Password: (blank)
- Data is stored in the project's `data` folder and persists when the application is stopped and restarted.
- Hibernate creates/updates the table automatically from the JPA entity (`spring.jpa.hibernate.ddl-auto=update`).

To inspect the database in a browser while the application is running, open **http://localhost:8080/h2-console** and use:
- JDBC URL: `jdbc:h2:file:./data/student_marks_db;MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE`
- User Name: `sa`
- Password: leave blank

## Run the application
Requirements: JDK 17+ and Maven 3.8+.

From the project folder:
```bash
mvn spring-boot:run
```

Or package and run:
```bash
mvn clean package
java -jar target/student-mark-management-1.0.0.jar
```

Open **http://localhost:8080** in your browser. The frontend and REST API share the same Spring Boot server.

## REST API
Base URL: `/api/v1/marks`

| Operation | Method | Endpoint | Success |
|---|---|---|---|
| Add mark | POST | `/api/v1/marks` | 201 |
| Display all | GET | `/api/v1/marks` | 200 |
| Get by ID | GET | `/api/v1/marks/{studentId}` | 200 |
| Update | PUT | `/api/v1/marks/{studentId}` | 200 |
| Delete | DELETE | `/api/v1/marks/{studentId}` | 204 |
| Threshold report | GET | `/api/v1/marks/reports/threshold?minMarks=60` | 200 |
| Subject report | GET | `/api/v1/marks/reports/subject?subject=Mathematics` | 200 |
| Top scorers | GET | `/api/v1/marks/reports/top?limit=5` | 200 |

### Example JSON request
```json
{
  "studentName": "Ananya Rao",
  "subject": "Mathematics",
  "marks": 88,
  "examDate": "2026-11-20"
}
```

The `studentId` is generated automatically and is not required in POST/PUT request bodies.

## Validation and error handling
- Student name and subject must not be blank.
- Subject is limited to 50 characters; student name to 100 characters.
- Marks must be an integer from 0 through 100.
- Exam date is required and uses ISO format `yyyy-MM-dd`.
- Report parameters are validated: `minMarks` 0–100, `limit` 1–100.
- Missing IDs return HTTP 404. Invalid input returns HTTP 400 with a JSON error body.

## Frontend features
- Add and edit records in a Bootstrap modal.
- List records in a responsive table.
- Delete with confirmation.
- Threshold, subject and top-scorer reports.
- Summary cards for record count, average marks and highest marks.
- Pass/fail/distinction display badges (UI presentation only).

## Suggested evaluation checks
1. Add a valid record and verify it appears in the table and H2 database.
2. Try marks `-1` and `101`; the API should reject them with 400.
3. Submit a blank subject; the API should reject it with 400.
4. Edit an existing record and verify the same ID is updated.
5. Delete a record and verify a 204 response.
6. Try all three report endpoints.
7. Request a nonexistent ID and verify 404.

## Notes
- Bootstrap CSS/JS are loaded from jsDelivr, so an internet connection is needed for the Bootstrap assets.
- This H2 edition is intended for running without MySQL. If your college rubric strictly requires MySQL, use the MySQL edition instead.

---
## 🚀 Live Demo

**Click here to access the application:**

[Student Mark Management System - Live Demo](https://student-mark-management-system-production-6a5660fe.up.railway.app/)


# Project Output Screenshots

### 1. Dashboard
![Dashboard Screenshot](./Screenshots/Dashboard.png)

### 2. Add Student Marks
![Add Student Marks Screenshot](./Screenshots/Add.png)

### 3. Update Student Records
![Update Student Records Screenshot](./Screenshots/Update.png)

### 4. Delete Student Records
![Delete Student Records Screenshot](./Screenshots/Delete.png)


