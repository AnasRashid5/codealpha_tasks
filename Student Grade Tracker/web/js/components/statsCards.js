/**
 * Reusable stats cards — renders dashboard overview from /api/stats.
 * Backend: GradeTrackerController.getDashboardStats() uses GradeCalculator.
 */

const CARD_CONFIG = [
  { key: "totalStudents", label: "Total Students", suffix: "" },
  { key: "averageGrade", label: "Average Grade", suffix: "" },
  { key: "highestGrade", label: "Highest Grade", suffix: "" },
  { key: "lowestGrade", label: "Lowest Grade", suffix: "" },
];

export function renderStatsCards(container, stats) {
  if (!container) return;

  container.innerHTML = CARD_CONFIG.map(
    ({ key, label, suffix }) => `
      <article class="stat-card">
        <p class="stat-label">${label}</p>
        <p class="stat-value">${formatValue(stats[key])}${suffix}</p>
      </article>
    `
  ).join("");
}

function formatValue(value) {
  if (value === undefined || value === null) return "—";
  if (typeof value === "number") {
    return Number.isInteger(value) ? value : value.toFixed(2);
  }
  return value;
}
