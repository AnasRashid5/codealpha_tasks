/**
 * API layer — frontend bridge to Java backend (WebServer → GradeTrackerController).
 *
 * All requests go to the same origin (http://localhost:8080) when the Java server is running.
 * The browser sends JSON; Java returns JSON built from Student / ArrayList data.
 */

const API_BASE = "";

async function request(url, options = {}) {
  const response = await fetch(`${API_BASE}${url}`, {
    headers: { "Content-Type": "application/json", ...options.headers },
    ...options,
  });

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    const message = data?.error || `Request failed (${response.status})`;
    throw new Error(message);
  }

  return data;
}

/** GET /api/students — returns ArrayList<Student> as JSON array */
export function fetchStudents() {
  return request("/api/students");
}

/** POST /api/students — body → controller.addStudent → StudentList.addStudent */
export function createStudent({ studentId, name, grade }) {
  return request("/api/students", {
    method: "POST",
    body: JSON.stringify({ studentId, name, grade }),
  });
}

/** PUT /api/students — body → controller.updateStudent → StudentList.updateStudentById */
export function updateStudent({ studentId, name, grade }) {
  return request("/api/students", {
    method: "PUT",
    body: JSON.stringify({ studentId, name, grade }),
  });
}

/** DELETE /api/students?id= — controller.deleteStudent → StudentList.removeStudentById */
export function deleteStudent(studentId) {
  return request(`/api/students?id=${encodeURIComponent(studentId)}`, {
    method: "DELETE",
  });
}

/** GET /api/stats — GradeCalculator (avg, high, low) + total count */
export function fetchStats() {
  return request("/api/stats");
}

/** GET /api/report — report metrics + pass/fail counts */
export function fetchReport() {
  return request("/api/report");
}
