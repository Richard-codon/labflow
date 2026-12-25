import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiGet, apiDelete } from '../api/client';

function TestCasesPage() {
  const [testCases, setTestCases] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const data = await apiGet('/testcases');
      setTestCases(data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function handleDelete(id) {
    if (!confirm('Delete this test case?')) return;
    try {
      await apiDelete(`/testcases/${id}`);
      load();
    } catch (e) {
      alert('Delete failed: ' + e.message);
    }
  }

  if (loading) return <p>Loading...</p>;
  if (error) return <p className="error">Error: {error}</p>;

  return (
    <div>
      <div className="header-row">
        <h1>Test Cases</h1>
        <Link to="/testcases/new" className="btn btn-primary">+ New Test Case</Link>
      </div>
      {testCases.length === 0 ? (
        <p>No test cases yet.</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Code</th>
              <th>Title</th>
              <th>Category</th>
              <th>Priority</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {testCases.map(tc => (
              <tr key={tc.id}>
                <td><strong>{tc.code}</strong></td>
                <td>{tc.title}</td>
                <td>{tc.category}</td>
                <td>
                  <span className={`badge badge-${tc.priority.toLowerCase()}`}>
                    {tc.priority}
                  </span>
                </td>
                <td>
                  <Link to={`/testcases/${tc.id}/edit`} className="btn btn-sm">Edit</Link>
                  <button onClick={() => handleDelete(tc.id)} className="btn btn-sm btn-danger">Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default TestCasesPage;
