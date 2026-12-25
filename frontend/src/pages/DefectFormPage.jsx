import { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { apiGet, apiPost, apiPut } from '../api/client';

const EMPTY = {
  title: '',
  description: '',
  severity: 'MEDIUM',
  priority: 'MEDIUM',
  status: 'OPEN',
  testCaseId: '',
};

function DefectFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(EMPTY);
  const [testCases, setTestCases] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    Promise.all([
      apiGet('/testcases'),
      isEdit ? apiGet(`/defects/${id}`) : Promise.resolve(null),
    ])
      .then(([tcs, defect]) => {
        setTestCases(tcs);
        if (defect) {
          setForm({
            title: defect.title,
            description: defect.description || '',
            severity: defect.severity,
            priority: defect.priority,
            status: defect.status,
            testCaseId: defect.testCase ? String(defect.testCase.id) : '',
          });
        }
      })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const payload = {
        title: form.title,
        description: form.description,
        severity: form.severity,
        priority: form.priority,
        status: form.status,
        testCaseId: form.testCaseId ? Number(form.testCaseId) : null,
      };
      if (isEdit) {
        await apiPut(`/defects/${id}`, payload);
      } else {
        await apiPost('/defects', payload);
      }
      navigate('/defects');
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  if (loading) return <p>Loading...</p>;

  return (
    <div>
      <h1>{isEdit ? 'Edit Defect' : 'New Defect'}</h1>
      {error && <p className="error">Error: {error}</p>}
      <form onSubmit={handleSubmit} className="form">
        <div className="form-row">
          <label>Title</label>
          <input name="title" value={form.title} onChange={handleChange} required />
        </div>
        <div className="form-row">
          <label>Description</label>
          <textarea name="description" value={form.description} onChange={handleChange} rows="3" />
        </div>
        <div className="form-row">
          <label>Severity</label>
          <select name="severity" value={form.severity} onChange={handleChange}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
            <option value="CRITICAL">Critical</option>
          </select>
        </div>
        <div className="form-row">
          <label>Priority</label>
          <select name="priority" value={form.priority} onChange={handleChange}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </div>
        <div className="form-row">
          <label>Status</label>
          <select name="status" value={form.status} onChange={handleChange}>
            <option value="OPEN">Open</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="RESOLVED">Resolved</option>
            <option value="CLOSED">Closed</option>
          </select>
        </div>
        <div className="form-row">
          <label>Linked Test Case (optional)</label>
          <select name="testCaseId" value={form.testCaseId} onChange={handleChange}>
            <option value="">None</option>
            {testCases.map(tc => (
              <option key={tc.id} value={tc.id}>{tc.code} — {tc.title}</option>
            ))}
          </select>
        </div>
        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : (isEdit ? 'Save Changes' : 'Create Defect')}
          </button>
          <Link to="/defects" className="btn">Cancel</Link>
        </div>
      </form>
    </div>
  );
}

export default DefectFormPage;
