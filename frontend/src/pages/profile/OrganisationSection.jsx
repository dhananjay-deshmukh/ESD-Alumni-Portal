import { useState } from 'react';
import { useFetch } from '../../hooks/useFetch';
import { apiFetch } from '../../api/client';
import OrganisationForm from './OrganisationForm';
import ConfirmButton from '../../components/ConfirmButton';
import StatusMessage from '../../components/StatusMessage';

// Formats "YYYY-MM-DD" → "Mon YYYY", or returns "Present" for null.
function fmtDate(d) {
  if (!d) return 'Present';
  const [y, m] = d.split('-');
  return `${'Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec'.split(' ')[+m - 1]} ${y}`;
}

// Displays work history as cards with Add / Edit / Delete controls.
export default function OrganisationSection() {
  const { status, data: stints, error, reload } = useFetch('/api/alumni/me/organisations');
  const [formState, setFormState] = useState(null); // null | { mode:'add' } | { mode:'edit', item }
  const [banner, setBanner]       = useState(null);
  const [deleting, setDeleting]   = useState(null);

  async function handleDelete(id) {
    setDeleting(id);
    try {
      await apiFetch(`/api/alumni/me/organisations/${id}`, { method: 'DELETE' });
      setBanner({ type: 'success', message: 'Work stint removed.' });
      reload();
    } catch (err) {
      setBanner({ type: 'error', message: err.message });
    } finally {
      setDeleting(null);
    }
  }

  function afterSave(msg) {
    setFormState(null);
    setBanner({ type: 'success', message: msg });
    reload();
  }

  if (status === 'loading') return (
    <section className="card"><p className="loading">Loading work history…</p></section>
  );
  if (status === 'error') return (
    <section className="card"><p className="status error">{error.message}</p></section>
  );

  return (
    <section className="card">
      <div className="section-header">
        <h3>Work History</h3>
        {!formState && (
          <button className="btn btn--sm" onClick={() => setFormState({ mode: 'add' })}>
            + Add
          </button>
        )}
      </div>
      <StatusMessage {...banner} onDismiss={() => setBanner(null)} />

      {formState && (
        <OrganisationForm
          initial={formState.mode === 'edit' ? formState.item : undefined}
          onSave={afterSave}
          onCancel={() => setFormState(null)}
        />
      )}

      {stints.length === 0 ? (
        <p className="empty-state">No work history records yet.</p>
      ) : (
        <div className="stint-list">
          {stints.map(s => (
            <div key={s.id}
              className={`stint-card${formState?.item?.id === s.id ? ' stint-card--editing' : ''}`}>
              <div className="stint-info">
                <h4>{s.organisationName}</h4>
                <p>{s.position}</p>
                <p className="stint-dates">{fmtDate(s.joiningDate)} – {fmtDate(s.leavingDate)}</p>
              </div>
              <div className="stint-actions">
                {s.current && <span className="badge badge--success">Current</span>}
                <button className="btn btn--sm"
                  disabled={!!formState}
                  onClick={() => setFormState({ mode: 'edit', item: s })}>
                  Edit
                </button>
                <ConfirmButton
                  onConfirm={() => handleDelete(s.id)}
                  disabled={!!formState || deleting === s.id} />
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}
