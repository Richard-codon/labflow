import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiGet, apiDelete } from '../api/client';

function DefectsPage() {
  const [defects, setDefects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      setDefects(await apiGet('/defects'));
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function handleDelete(id) {
    if (!confirm('Delete this defect?')) return;
    try {
      await apiDelete(`/defects/${id}`);
      load();
    } catch (e) {
      alert(e.message);
    }
  }

  if (loading) return <p>Loading...</p>;
  if (error) return <p className="error">Error: {error}</p>;

  return (
    <div>
      <div className="header-row">
        <h1>Defects</h1>
        <Link to="/defects/new" className="btn btn-primary">+ New Defect</Link>
      </div>
      {defects.length === 0 ? (
        <p>No defects logged yet.</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Title</th>
              <th>Severity</th>
              <th>Priority</th>
              <th>Status</th>
              <th>Test Case</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {defects.map(d => (
              <tr key={d.id}>
                <td><strong>{d.title}</strong></td>
                <td><span className={`badge badge-${d.severity.toLowerCase()}`}>{d.severity}</span></td>
                <td><span className={`badge badge-${d.priority.toLowerCase()}`}>{d.priority}</span></td>
                <td>{d.status}</td>
                <td>{d.testCase ? d.testCase.code : '—'}</td>
                <td>
                  <Link to={`/defects/${d.id}/edit`} className="btn btn-sm">Edit</Link>
                  <button onClick={() => handleDelete(d.id)} className="btn btn-sm btn-danger">Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default DefectsPage;
