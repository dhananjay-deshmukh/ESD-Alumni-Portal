import { useState } from 'react';
import { useFetch } from '../../hooks/useFetch';
import { apiFetch } from '../../api/client';
import { validateOrgAdmin, isEmpty } from '../../utils/validation';
import FormField from '../../components/FormField';
import ConfirmButton from '../../components/ConfirmButton';
import StatusMessage from '../../components/StatusMessage';

// CRUD table for organisations: add at top, inline edit per row, delete via ConfirmButton.
export default function OrganisationsTab() {
  const { status, data: orgs, error, reload } = useFetch('/api/organisations');

  // Add form state
  const [addForm, setAddForm]     = useState({ name: '', address: '' });
  const [addErrors, setAddErrors] = useState({});
  const [adding, setAdding]       = useState(false);

  // Inline edit state
  const [editId, setEditId]       = useState(null);
  const [editForm, setEditForm]   = useState({});
  const [editErrors, setEditErrors] = useState({});
  const [saving, setSaving]       = useState(false);

  const [banner, setBanner]   = useState(null);
  const [deleting, setDeleting] = useState(null);

  async function handleAdd(e) {
    e.preventDefault();
    const clientErrors = validateOrgAdmin(addForm);
    if (!isEmpty(clientErrors)) { setAddErrors(clientErrors); return; }
    setAdding(true);
    try {
      await apiFetch('/api/admin/organisations', {
        method: 'POST',
        body: JSON.stringify({ name: addForm.name.trim(), address: addForm.address.trim() || null }),
      });
      setAddForm({ name: '', address: '' });
      setAddErrors({});
      setBanner({ type: 'success', message: 'Organisation added.' });
      reload();
    } catch (err) {
      if (err.fieldErrors) setAddErrors(err.fieldErrors);
      else setBanner({ type: 'error', message: err.message });
    } finally {
      setAdding(false);
    }
  }

  function startEdit(org) {
    setEditId(org.id);
    setEditForm({ name: org.name, address: org.address ?? '' });
    setEditErrors({});
  }

  async function handleUpdate(e, id) {
    e.preventDefault();
    const clientErrors = validateOrgAdmin(editForm);
    if (!isEmpty(clientErrors)) { setEditErrors(clientErrors); return; }
    setSaving(true);
    try {
      await apiFetch(`/api/admin/organisations/${id}`, {
        method: 'PUT',
        body: JSON.stringify({ name: editForm.name.trim(), address: editForm.address.trim() || null }),
      });
      setEditId(null);
      setBanner({ type: 'success', message: 'Organisation updated.' });
      reload();
    } catch (err) {
      if (err.fieldErrors) setEditErrors(err.fieldErrors);
      else setBanner({ type: 'error', message: err.message });
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id) {
    setDeleting(id);
    try {
      await apiFetch(`/api/admin/organisations/${id}`, { method: 'DELETE' });
      setBanner({ type: 'success', message: 'Organisation deleted.' });
      reload();
    } catch (err) {
      setBanner({ type: 'error', message: err.message });
    } finally {
      setDeleting(null);
    }
  }

  if (status === 'loading') return <p className="loading">Loading organisations…</p>;
  if (status === 'error')   return <p className="status error">{error.message}</p>;

  return (
    <>
      <StatusMessage {...banner} onDismiss={() => setBanner(null)} />

      {/* ── Add form ─────────────────────────────── */}
      <div className="card">
        <h4 className="detail-section-title">Add Organisation</h4>
        <form onSubmit={handleAdd}>
          <div className="form-row">
            <FormField label="Name *" error={addErrors.name}>
              <input className="input" value={addForm.name}
                onChange={e => { setAddForm(f => ({ ...f, name: e.target.value })); setAddErrors(errs => ({ ...errs, name: undefined })); }}
                placeholder="Organisation name" />
            </FormField>
            <FormField label="Address" error={addErrors.address}>
              <input className="input" value={addForm.address}
                onChange={e => setAddForm(f => ({ ...f, address: e.target.value }))}
                placeholder="City (optional)" />
            </FormField>
          </div>
          <button type="submit" className="btn btn--sm" disabled={adding}>
            {adding ? 'Adding…' : 'Add Organisation'}
          </button>
        </form>
      </div>

      {/* ── Table ────────────────────────────────── */}
      {orgs.length === 0 ? (
        <p className="empty-state">No organisations yet.</p>
      ) : (
        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr><th>Name</th><th>Address</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {orgs.map(org => (
                <tr key={org.id}>
                  {editId === org.id ? (
                    <td colSpan="3">
                      <form className="inline-form" style={{ marginBottom: 0 }}
                        onSubmit={e => handleUpdate(e, org.id)}>
                        <div className="form-row">
                          <FormField label="Name *" error={editErrors.name}>
                            <input className="input" value={editForm.name}
                              onChange={e => { setEditForm(f => ({ ...f, name: e.target.value })); setEditErrors(errs => ({ ...errs, name: undefined })); }} />
                          </FormField>
                          <FormField label="Address" error={editErrors.address}>
                            <input className="input" value={editForm.address}
                              onChange={e => setEditForm(f => ({ ...f, address: e.target.value }))} />
                          </FormField>
                        </div>
                        <div className="form-actions">
                          <button type="submit" className="btn btn--sm" disabled={saving}>
                            {saving ? 'Saving…' : 'Update'}
                          </button>
                          <button type="button" className="btn btn--sm btn--secondary"
                            onClick={() => setEditId(null)}>Cancel</button>
                        </div>
                      </form>
                    </td>
                  ) : (
                    <>
                      <td>{org.name}</td>
                      <td>{org.address || <span className="muted">—</span>}</td>
                      <td>
                        <div className="actions">
                          <button className="btn btn--sm" disabled={!!editId}
                            onClick={() => startEdit(org)}>Edit</button>
                          <ConfirmButton
                            onConfirm={() => handleDelete(org.id)}
                            disabled={!!editId || deleting === org.id} />
                        </div>
                      </td>
                    </>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
