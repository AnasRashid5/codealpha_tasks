/**
 * Student table — renders ArrayList<Student> JSON as HTML table rows.
 * Pass/Fail status comes from the backend (GradeTrackerController.PASSING_GRADE).
 */

let sortAscending = true;

export function renderStudentTable(tbody, students, { onEdit, onDelete } = {}) {
  if (!tbody) return;

  if (!students.length) {
    tbody.innerHTML =
      '<tr><td colspan="5" class="empty-row">No students yet. Add one above.</td></tr>';
    return;
  }

  tbody.innerHTML = students
    .map(
      (s) => `
    <tr data-id="${escapeHtml(s.studentId)}">
      <td>${escapeHtml(s.studentId)}</td>
      <td>${escapeHtml(s.name)}</td>
      <td>${s.grade}</td>
      <td><span class="badge ${s.status === "Pass" ? "badge-pass" : "badge-fail"}">${s.status}</span></td>
      <td class="action-cell">
        <button type="button" class="btn btn-secondary btn-sm btn-edit" data-id="${escapeHtml(s.studentId)}">Edit</button>
        <button type="button" class="btn btn-danger btn-sm btn-delete" data-id="${escapeHtml(s.studentId)}">Delete</button>
      </td>
    </tr>
  `
    )
    .join("");

  tbody.querySelectorAll(".btn-edit").forEach((btn) => {
    btn.addEventListener("click", () => {
      const student = students.find((s) => s.studentId === btn.dataset.id);
      if (student && onEdit) onEdit(student);
    });
  });

  tbody.querySelectorAll(".btn-delete").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (onDelete) onDelete(btn.dataset.id);
    });
  });
}

/** Client-side search filter (UI only — full list still loaded from backend). */
export function filterStudents(students, query) {
  const q = query.trim().toLowerCase();
  if (!q) return students;
  return students.filter(
    (s) =>
      s.studentId.toLowerCase().includes(q) ||
      s.name.toLowerCase().includes(q)
  );
}

/** Sort by grade — toggles ascending/descending. */
export function sortStudentsByGrade(students) {
  const sorted = [...students].sort((a, b) => a.grade - b.grade);
  if (!sortAscending) sorted.reverse();
  sortAscending = !sortAscending;
  return sorted;
}

export function resetSortToggle() {
  sortAscending = true;
}

function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text;
  return div.innerHTML;
}
