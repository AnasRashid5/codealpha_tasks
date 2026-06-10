/**
 * Add Student form — client-side validation, then POST to Java API.
 */

export function getFormValues(form) {
  return {
    studentId: form.studentId.value.trim(),
    name: form.studentName.value.trim(),
    grade: form.studentGrade.value.trim(),
  };
}

export function clearForm(form) {
  form.reset();
  clearFormErrors(form);
}

export function clearFormErrors(form) {
  form.querySelectorAll(".error-msg").forEach((el) => (el.textContent = ""));
  form.querySelectorAll("input").forEach((el) => el.classList.remove("invalid"));
}

/**
 * Validation: no empty fields; grade numeric 0–100.
 */
export function validateStudentForm(form) {
  clearFormErrors(form);
  const values = getFormValues(form);
  let valid = true;

  if (!values.studentId) {
    setError(form, "studentId", "Student ID is required.");
    valid = false;
  }
  if (!values.name) {
    setError(form, "studentName", "Student name is required.");
    valid = false;
  }
  if (!values.grade) {
    setError(form, "studentGrade", "Grade is required.");
    valid = false;
  } else if (!/^\d+$/.test(values.grade)) {
    setError(form, "studentGrade", "Grade must be a number.");
    valid = false;
  } else {
    const gradeNum = Number(values.grade);
    if (gradeNum < 0 || gradeNum > 100) {
      setError(form, "studentGrade", "Grade must be between 0 and 100.");
      valid = false;
    }
  }

  return { valid, values: { ...values, grade: Number(values.grade) } };
}

function setError(form, fieldName, message) {
  const input = form[fieldName] || form.querySelector(`[name="${fieldName}"]`);
  const errorEl = form.querySelector(`[data-for="${fieldName}"]`);
  if (input) input.classList.add("invalid");
  if (errorEl) errorEl.textContent = message;
}
