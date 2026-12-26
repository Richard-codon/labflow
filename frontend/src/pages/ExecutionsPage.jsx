import { useEffect, useState } from "react";
import { apiGet, apiPost, apiDelete } from "../api/client";

const EMPTY = { testCaseId: "", status: "PASS", executedBy: "", notes: "" };

function ExecutionsPage() {
  const [executions, setExecutions] = useState([]);
  const [testCases, setTestCases] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const [execs, tcs] = await Promise.all([
        apiGet("/executions"),
        apiGet("/testcases"),
      ]);
      setExecutions(execs);
      setTestCases(tcs);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      await apiPost("/executions", {
        testCaseId: Number(form.testCaseId),
        status: form.status,
        executedBy: form.executedBy,
        notes: form.notes,
      });
      setForm(EMPTY);
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id) {
    if (!confirm("Delete this execution?")) return;
    try {
      await apiDelete(`/executions/${id}`);
      load();
    } catch (e) {
      alert(e.message);
    }
  }

  if (loading) return <p>Loading...</p>;

  return (
    <div>
      <div className="header-row">
        <h1>Test Executions</h1>
        <a href="/api/executions/export" className="btn btn-primary" download>
          Export CSV
        </a>
      </div>
      {error && <p className="error">Error: {error}</p>}
      <form onSubmit={handleSubmit} className="inline-form">
        <select
          name="testCaseId"
          value={form.testCaseId}
          onChange={handleChange}
          required
        >
          <option value="">Select test case...</option>
          {testCases.map((tc) => (
            <option key={tc.id} value={tc.id}>
              {tc.code} — {tc.title}
            </option>
          ))}
        </select>
        <select name="status" value={form.status} onChange={handleChange}>
          <option value="PASS">PASS</option>
          <option value="FAIL">FAIL</option>
          <option value="BLOCKED">BLOCKED</option>
        </select>
        <input
          name="executedBy"
          placeholder="Executed by"
          value={form.executedBy}
          onChange={handleChange}
          required
        />
        <input
          name="notes"
          placeholder="Notes (optional)"
          value={form.notes}
          onChange={handleChange}
        />
        <button type="submit" className="btn btn-primary" disabled={saving}>
          {saving ? "Saving..." : "Record Execution"}
        </button>
      </form>
      {executions.length === 0 ? (
        <p>No executions recorded yet.</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Test Case</th>
              <th>Status</th>
              <th>Executed By</th>
              <th>Executed At</th>
              <th>Notes</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {executions.map((ex) => (
              <tr key={ex.id}>
                <td>
                  <strong>{ex.testCase?.code}</strong> — {ex.testCase?.title}
                </td>
                <td>
                  <span className={`badge badge-${ex.status.toLowerCase()}`}>
                    {ex.status}
                  </span>
                </td>
                <td>{ex.executedBy}</td>
                <td>{new Date(ex.executedAt).toLocaleString()}</td>
                <td>{ex.notes}</td>
                <td>
                  <button
                    onClick={() => handleDelete(ex.id)}
                    className="btn btn-sm btn-danger"
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default ExecutionsPage;
