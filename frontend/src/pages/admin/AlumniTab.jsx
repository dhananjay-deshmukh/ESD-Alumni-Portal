import { useState } from 'react';
import { apiFetch } from '../../api/client';
import AlumniDetail from './AlumniDetail';

// Search panel for alumni by name / email / roll no and graduation year; clicking a row opens AlumniDetail.
export default function AlumniTab() {
  const [q, setQ]           = useState('');
  const [year, setYear]     = useState('');
  const [results, setResults] = useState(null);  // null = not yet searched
  const [loading, setLoading] = useState(false);
  const [error, setError]   = useState('');
  const [selectedId, setSelectedId] = useState(null);

  async function search() {
    setLoading(true);
    setError('');
    try {
      const params = new URLSearchParams();
      if (q.trim())    params.set('q',    q.trim());
      if (year.trim()) params.set('year', year.trim());
      setResults(await apiFetch(`/api/admin/alumni?${params}`));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleKey(e) {
    if (e.key === 'Enter') search();
  }

  return (
    <>
      <div className="search-form">
        <div className="form-field">
          <label className="form-label">Name / Email / Roll No</label>
          <input className="input" value={q} onChange={e => setQ(e.target.value)}
            onKeyDown={handleKey} placeholder="Search…" />
        </div>
        <div className="form-field">
          <label className="form-label">Graduation Year</label>
          <input className="input input--narrow" type="number" value={year}
            onChange={e => setYear(e.target.value)} onKeyDown={handleKey}
            placeholder="e.g. 2022" />
        </div>
        <button className="btn" onClick={search} disabled={loading}>
          {loading ? 'Searching…' : 'Search'}
        </button>
      </div>

      {error && <p className="status error">{error}</p>}

      {results === null && (
        <p className="muted">Enter search criteria above and click Search.</p>
      )}
      {results !== null && results.length === 0 && (
        <p className="empty-state">No alumni match your search criteria.</p>
      )}
      {results !== null && results.length > 0 && (
        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Roll No</th><th>Name</th><th>Email</th>
                <th>Grad. Year</th><th>Contact</th>
              </tr>
            </thead>
            <tbody>
              {results.map(a => (
                <tr key={a.id} className="row--clickable" title="Click to view full profile"
                  onClick={() => setSelectedId(a.id)}>
                  <td>{a.rollNumber}</td>
                  <td>{a.fullName}</td>
                  <td>{a.email}</td>
                  <td>{a.graduationYear}</td>
                  <td>{a.contactNumber || <span className="muted">—</span>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedId && (
        <AlumniDetail alumniId={selectedId} onClose={() => setSelectedId(null)} />
      )}
    </>
  );
}
