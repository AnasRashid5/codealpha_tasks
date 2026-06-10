# Student Grade Tracker — Frontend ↔ Backend Integration

## Project structure (after integration)

```
Student Grade Tracker/
├── web/                              # VIEW (HTML/CSS/JS)
│   ├── index.html
│   ├── css/
│   │   ├── variables.css
│   │   ├── layout.css
│   │   └── components.css
│   └── js/
│       ├── app.js                    # Event wiring
│       ├── api.js                    # HTTP calls to Java
│       └── components/
│           ├── statsCards.js
│           ├── studentForm.js
│           ├── studentTable.js
│           └── reportPanel.js
├── src/main/java/
│   ├── Main.java                     # Starts WebServer
│   ├── model/
│   │   ├── Student.java              # Data + validation
│   │   └── StudentList.java          # ArrayList storage + CRUD
│   ├── service/
│   │   └── GradeCalculator.java      # Average / highest / lowest (unchanged logic)
│   ├── controller/
│   │   └── GradeTrackerController.java   # UI/business orchestration (MVC Controller)
│   ├── server/
│   │   └── WebServer.java            # HTTP routes → controller
│   ├── util/
│   │   └── JsonHelper.java
│   └── view/
│       └── App.java                  # Original console demo (optional)
└── INTEGRATION.md
```

## MVC roles

| Layer | Class / folder | Responsibility |
|--------|----------------|----------------|
| **Model** | `Student`, `StudentList` | Data, validation, `ArrayList<Student>` storage |
| **Service** | `GradeCalculator` | Math: average, highest, lowest (existing methods) |
| **Controller** | `GradeTrackerController` | **Controls UI logic on the server** — add/update/delete, pass/fail, calls model + service |
| **View** | `web/*` | Renders DOM; sends user actions via `fetch()` |
| **HTTP adapter** | `WebServer` | Maps URLs to controller (not business logic) |

**Which class should control UI logic?**  
→ **`GradeTrackerController`** on the backend (rules, pass threshold, orchestration).  
→ **`app.js` + components** on the frontend (validation, DOM, events only).  
→ Do **not** put grade math in JavaScript — use `GradeCalculator` via API.

## How frontend sends data to backend

1. User fills the form and clicks **Add Student**.
2. `studentForm.js` validates (non-empty, numeric grade 0–100).
3. `api.js` sends:

```http
POST /api/students
Content-Type: application/json

{"studentId":"S005","name":"Ali","grade":92}
```

4. `WebServer` reads the body, parses JSON with `JsonHelper`.
5. `GradeTrackerController.addStudent()` builds a `Student` and calls `StudentList.addStudent()`.
6. `Student.setName()` / `setGrade()` enforce the same rules as the console app.

## How backend updates the UI

The backend does **not** push HTML. It returns **JSON**; the frontend re-renders:

1. After any change, `app.js` calls `refreshDashboard()`.
2. `GET /api/students` → JSON array from `ArrayList<Student>`.
3. `GET /api/stats` → `{ totalStudents, averageGrade, highestGrade, lowestGrade }` from `GradeCalculator`.
4. `GET /api/report` → averages + pass/fail counts.
5. Components update `#statsCards`, `#studentTableBody`, `#reportPanel`.

## How `ArrayList` data is rendered in the table

```text
StudentList.getStudents()  →  ArrayList<Student>
        ↓
GradeTrackerController.getAllStudents()
        ↓
JsonHelper.studentsToJson()  →  "[{studentId,name,grade,status}, ...]"
        ↓
fetch('/api/students')  →  studentsCache in app.js
        ↓
renderStudentTable()  →  one <tr> per student
```

## Event flow (step by step) — Add Student

1. **Browser:** `submit` on `#studentForm`
2. **JS:** `validateStudentForm()` — client validation
3. **JS:** `createStudent()` → `POST /api/students`
4. **Java:** `WebServer.handleAddStudent()`
5. **Java:** `GradeTrackerController.addStudent()`
6. **Java:** `new Student(id, name, grade)` → `StudentList.addStudent()`
7. **Java:** Response `201` + student JSON
8. **JS:** `refreshDashboard()` → GET stats, students, report
9. **JS:** `renderStatsCards`, `renderStudentTable`, `renderReportPanel`

## Event flow — Delete Student

1. Click **Delete** → `deleteStudent(id)` → `DELETE /api/students?id=S001`
2. `GradeTrackerController.deleteStudent()` → `StudentList.removeStudentById()`
3. `refreshDashboard()` updates the table

## Run the application

From the project root (`Student Grade Tracker`):

```bash
# Compile (Windows PowerShell)
javac -d out (Get-ChildItem -Recurse -Filter *.java).FullName

# Run server
java -cp out main.java.Main
```

Open **http://localhost:8080** in your browser.

## API reference

| Method | URL | Controller method |
|--------|-----|-------------------|
| GET | `/api/students` | `getAllStudents()` |
| POST | `/api/students` | `addStudent()` |
| PUT | `/api/students` | `updateStudent()` |
| DELETE | `/api/students?id=` | `deleteStudent()` |
| GET | `/api/stats` | `getDashboardStats()` → uses `GradeCalculator` |
| GET | `/api/report` | `getReport()` → uses `GradeCalculator` + pass/fail counts |

## What was NOT rewritten

- `GradeCalculator` methods are used as-is.
- `StudentList.addStudent`, `update` (console), `display`, `removeStudent` remain.
- New **UI-only** helpers: `findIndexByStudentId`, `updateStudentById`, `removeStudentById`.
