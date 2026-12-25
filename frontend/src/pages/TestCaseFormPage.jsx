import { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { apiGet, apiPost, apiPut } from '../api/client';

const EMPTY = {
  code: '',
  title: '',
  category: 'FUNCTIONAL',
  priority: 'MEDIUM',
  description: '',
  steps: '',
  expectedResult: '',
};

function TestCaseFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(isEdit);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!isEdit) return;
    apiGet(`/testcases/${id}`)
      .then(data => {
        setForm({
          code: data.code,
          title: data.title,
          category: data.category,
          priority: data.priority,
          description: data.description || '',
          steps: data.steps || '',
          expectedResult: data.expectedResult || '',
        });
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
      if (isEdit) {
        await apiPut(`/testcases/${id}`, form);
      } else {
        await apiPost('/testcases', form);
      }
      navigate('/testcases');
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  if (loading) return <p>Loading...</p>;

  return (
    <div>
      <h1>{isEdit ? 'Edit Test Case' : 'New Test Case'}</h1>
      {error && <p className="error">Error: {error}</p>}
      <form onSubmit={handleSubmit} className="form">
        <div className="form-row">
          <label>Code</label>
          <input name="code" value={form.code} onChange={handleChange} required />
        </div>
        <div className="form-row">
          <label>Title</label>
          <input name="title" value={form.title} onChange={handleChange} required />
        </div>
        <div className="form-row">
          <label>Category</label>
          <select name="category" value={form.category} onChange={handleChange}>
            <option value="FUNCTIONAL">Functional</option>
            <option value="REGRESSION">Regression</option>
            <option value="PERFORMANCE">Performance</option>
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
          <label>Description</label>
          <textarea name="description" value={form.description} onChange={handleChange} rows="2" />
        </div>
        <div className="form-row">
          <label>Steps</label>
          <textarea name="steps" value={form.steps} onChange={handleChange} rows="3" />
        </div>
        <div className="form-row">
          <label>Expected Result</label>
          <textarea name="expectedResult" value={form.expectedResult} onChange={handleChange} rows="2" />
        </div>
        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : (isEdit ? 'Save Changes' : 'Create Test Case')}
          </button>
          <Link to="/testcases" className="btn">Cancel</Link>
        </div>
      </form>
    </div>
  );
}

export default TestCaseFormPage;
