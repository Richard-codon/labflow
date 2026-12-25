import { useEffect, useState } from 'react';
import { apiGet } from '../api/client';

function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiGet('/dashboard/stats').then(setStats).catch(e => setError(e.message));
  }, []);

  if (error) return <p className="error">Error: {error}</p>;
  if (!stats) return <p>Loading...</p>;

  return (
    <div>
      <h1>Dashboard</h1>
      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-label">Test Cases</div>
          <div className="stat-value">{stats.totalTestCases}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Total Executions</div>
          <div className="stat-value">{stats.totalExecutions}</div>
        </div>
        <div className="stat-card stat-pass">
          <div className="stat-label">Pass Rate</div>
          <div className="stat-value">{stats.passRate}%</div>
        </div>
        <div className="stat-card stat-open">
          <div className="stat-label">Open Defects</div>
          <div className="stat-value">{stats.openDefects}</div>
        </div>
      </div>
      <h2>Executions Breakdown</h2>
      <div className="stat-grid">
        <div className="stat-card stat-pass">
          <div className="stat-label">Passed</div>
          <div className="stat-value">{stats.passed}</div>
        </div>
        <div className="stat-card stat-fail">
          <div className="stat-label">Failed</div>
          <div className="stat-value">{stats.failed}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Blocked</div>
          <div className="stat-value">{stats.blocked}</div>
        </div>
      </div>
    </div>
  );
}

export default DashboardPage;
