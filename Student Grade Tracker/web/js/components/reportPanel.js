/**
 * Report section — visualizes /api/report (GradeCalculator + pass/fail counts).
 */

export function renderReportPanel(container, report) {
  if (!container || !report) return;

  const total = report.totalStudents || 0;
  const passing = report.passingCount || 0;
  const failing = report.failingCount || 0;
  const passPct = total ? Math.round((passing / total) * 100) : 0;
  const failPct = total ? Math.round((failing / total) * 100) : 0;

  const avg = report.averageGrade ?? 0;
  const high = report.highestGrade ?? 0;
  const low = report.lowestGrade ?? 0;
  const maxBar = Math.max(high, 100, 1);

  container.innerHTML = `
    <article class="report-card">
      <h3>Grade Summary</h3>
      <p class="report-metric">${formatNum(avg)}</p>
      <p class="stat-label">Average grade (GradeCalculator.calculateAverage)</p>
      <div class="chart-bars" aria-label="Grade chart">
        <div class="chart-bar">
          <div class="bar" style="height: ${(low / maxBar) * 100}%"></div>
          <span>Low ${low}</span>
        </div>
        <div class="chart-bar">
          <div class="bar" style="height: ${(avg / maxBar) * 100}%"></div>
          <span>Avg ${formatNum(avg)}</span>
        </div>
        <div class="chart-bar">
          <div class="bar" style="height: ${(high / maxBar) * 100}%"></div>
          <span>High ${high}</span>
        </div>
      </div>
    </article>

    <article class="report-card">
      <h3>Passing Students</h3>
      <p class="report-metric">${passing}</p>
      <p class="stat-label">${passPct}% of class (grade ≥ 60)</p>
      <div class="progress-bar">
        <div class="progress-fill pass" style="width: ${passPct}%"></div>
      </div>
    </article>

    <article class="report-card">
      <h3>Failing Students</h3>
      <p class="report-metric">${failing}</p>
      <p class="stat-label">${failPct}% of class (grade &lt; 60)</p>
      <div class="progress-bar">
        <div class="progress-fill fail" style="width: ${failPct}%"></div>
      </div>
    </article>

    <article class="report-card">
      <h3>At a Glance</h3>
      <ul style="list-style: none; margin-top: 0.5rem; color: var(--text-muted); font-size: 0.9rem;">
        <li>Highest: <strong style="color: var(--accent)">${high}</strong></li>
        <li>Lowest: <strong style="color: var(--accent)">${low}</strong></li>
        <li>Total enrolled: <strong style="color: var(--text-primary)">${total}</strong></li>
      </ul>
    </article>
  `;
}

function formatNum(n) {
  return Number.isInteger(n) ? n : Number(n).toFixed(2);
}
