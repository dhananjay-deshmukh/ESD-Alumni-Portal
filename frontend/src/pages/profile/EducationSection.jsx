import { useState } from 'react';
import { useFetch } from '../../hooks/useFetch';
import { apiFetch } from '../../api/client';
import EducationForm from './EducationForm';
import ConfirmButton from '../../components/ConfirmButton';
import StatusMessage from '../../components/StatusMessage';

// Displays education records in a table with Add / Edit / Delete controls.
export default function EducationSection() {
  const { status, data: educations, error, reload } = useFetch('/api/alumni/me/educations');
  const [formState, setFormState] = useState(null); // null | { mode:'add' } | { mode:'edit', item }
  const [banner, setBanner]       = useState(null);
  const [deleting, setDeleting]   = useState(null);

  async function handleDelete(id) {
    setDeleting(id);
    try {
      await apiFetch(`/api/alumni/me/educations/${id}`, { method: 'DELETE' });
      setBanner({ type: 'success', message: 'Education record deleted.' });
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
    <section className="card"><p className="loading">Loading education records…</p></section>
  );
  if (status === 'error') return (
    <section className="card"><p className="status error">{error.message}</p></section>
  );

  return (
    <section className="card">
      <div className="section-header">
        <h3>Education</h3>
        {!formState && (
          <button className="btn btn--sm" onClick={() => setFormState({ mode: 'add' })}>
            + Add education
          </button>
        )}
      </div>
      <StatusMessage {...banner} onDismiss={() => setBanner(null)} />

      {formState && (
        <EducationForm
          initial={formState.mode === 'edit' ? formState.item : undefined}
          onSave={afterSave}
          onCancel={() => setFormState(null)}
        />
      )}

      {educations.length === 0 ? (
        <p className="empty-state">No education records yet.</p>
      ) : (
        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Degree</th>
                <th>College / University</th>
                <th>Years</th>
                <th>Address</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {educations.map(edu => (
                <tr key={edu.id}
                  className={formState?.item?.id === edu.id ? 'row--editing' : ''}>
                  <td>{edu.degree}</td>
                  <td>{edu.collegeName}</td>
                  <td className="nowrap">{edu.joiningYear} – {edu.passingYear}</td>
                  <td>{edu.address || <span className="muted">—</span>}</td>
                  <td>
                    <div className="actions">
                      <button className="btn btn--sm"
                        disabled={!!formState}
                        onClick={() => { setFormState({ mode: 'edit', item: edu }); }}>
                        Edit
                      </button>
                      <ConfirmButton
                        onConfirm={() => handleDelete(edu.id)}
                        disabled={!!formState || deleting === edu.id} />
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
