/**
 * App entry — wires UI events to api.js → Java WebServer → GradeTrackerController.
 *
 * EVENT FLOW (Add Student example):
 * 1. User submits #studentForm
 * 2. studentForm.js validates inputs (empty fields, grade 0–100)
 * 3. api.createStudent() sends POST /api/students with JSON body
 * 4. WebServer.handleAddStudent() parses JSON
 * 5. GradeTrackerController.addStudent() creates Student, calls StudentList.addStudent()
 * 6. Student model validates name/grade; ArrayList stores the student
 * 7. Server responds with JSON; refreshDashboard() re-fetches stats, table, report
 * 8. studentTable.js maps JSON array to <tr> rows (ArrayList → UI)
 *
 * Which class controls UI logic?
 * - Browser: app.js + components (view)
 * - Java: GradeTrackerController (controller) — NOT GradeCalculator or StudentList directly from JS
 */

import {
  fetchStudents,
  createStudent,
  updateStudent,
  deleteStudent,
  fetchStats,
  fetchReport,
} from "./api.js";
import { renderStatsCards } from "./components/statsCards.js";
import {
  validateStudentForm,
  clearForm,
  getFormValues,
} from "./components/studentForm.js";
import {
  renderStudentTable,
  filterStudents,
  sortStudentsByGrade,
} from "./components/studentTable.js";
import { renderReportPanel } from "./components/reportPanel.js";

const studentForm = document.getElementById("studentForm");
const clearFormBtn = document.getElementById("clearFormBtn");
const refreshBtn = document.getElementById("refreshBtn");
const searchInput = document.getElementById("searchInput");
const sortGradeBtn = document.getElementById("sortGradeBtn");
const tableBody = document.getElementById("studentTableBody");
const statsContainer = document.getElementById("statsCards");
const reportContainer = document.getElementById("reportPanel");
const editModal = document.getElementById("editModal");
const editForm = document.getElementById("editForm");
const cancelEditBtn = document.getElementById("cancelEditBtn");
const toast = document.getElementById("toast");

/** Cached copy of students for search/sort without extra API calls. */
let studentsCache = [];

async function refreshDashboard() {
  try {
    const [students, stats, report] = await Promise.all([
      fetchStudents(),
      fetchStats(),
      fetchReport(),
    ]);

    studentsCache = students;
    renderStatsCards(statsContainer, stats);
    applyTableView();
    renderReportPanel(reportContainer, report);
  } catch (err) {
    showToast(err.message, true);
    tableBody.innerHTML = `<tr><td colspan="5" class="empty-row">Cannot reach backend. Run Main.java and open http://localhost:8080</td></tr>`;
  }
}

function applyTableView() {
  let list = [...studentsCache];
  list = filterStudents(list, searchInput.value);
  renderStudentTable(tableBody, list, {
    onEdit: openEditModal,
    onDelete: handleDelete,
  });
}

function showToast(message, isError = false) {
  toast.textContent = message;
  toast.classList.toggle("error", isError);
  toast.classList.add("show");
  setTimeout(() => toast.classList.remove("show"), 3200);
}

function openEditModal(student) {
  document.getElementById("editStudentId").value = student.studentId;
  document.getElementById("editName").value = student.name;
  document.getElementById("editGrade").value = student.grade;
  editModal.showModal();
}

async function handleDelete(studentId) {
  if (!confirm(`Delete student ${studentId}?`)) return;
  try {
    await deleteStudent(studentId);
    showToast("Student deleted.");
    await refreshDashboard();
  } catch (err) {
    showToast(err.message, true);
  }
}

// --- Event listeners (integration points) ---

studentForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const { valid, values } = validateStudentForm(studentForm);
  if (!valid) return;

  try {
    await createStudent({
      studentId: values.studentId,
      name: values.name,
      grade: values.grade,
    });
    clearForm(studentForm);
    showToast("Student added successfully.");
    await refreshDashboard();
  } catch (err) {
    showToast(err.message, true);
  }
});

clearFormBtn.addEventListener("click", () => clearForm(studentForm));

refreshBtn.addEventListener("click", () => refreshDashboard());

searchInput.addEventListener("input", () => applyTableView());

sortGradeBtn.addEventListener("click", () => {
  studentsCache = sortStudentsByGrade(studentsCache);
  applyTableView();
});

editForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const studentId = document.getElementById("editStudentId").value;
  const name = document.getElementById("editName").value.trim();
  const grade = Number(document.getElementById("editGrade").value);

  if (!name || Number.isNaN(grade) || grade < 0 || grade > 100) {
    showToast("Enter valid name and grade (0–100).", true);
    return;
  }

  try {
    await updateStudent({ studentId, name, grade });
    editModal.close();
    showToast("Student updated.");
    await refreshDashboard();
  } catch (err) {
    showToast(err.message, true);
  }
});

cancelEditBtn.addEventListener("click", () => editModal.close());

// Sidebar smooth scroll
document.querySelectorAll(".nav-link").forEach((link) => {
  link.addEventListener("click", () => {
    document.querySelectorAll(".nav-link").forEach((l) => l.classList.remove("active"));
    link.classList.add("active");
  });
});

// Initial load — pulls ArrayList data from Java backend
refreshDashboard();
