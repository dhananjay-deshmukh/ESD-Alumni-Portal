import { useState } from 'react';
import { apiFetch } from '../../api/client';
import { validateContact, isEmpty } from '../../utils/validation';
import FormField from '../../components/FormField';
import StatusMessage from '../../components/StatusMessage';

// Read/edit panel for contact number, secondary email, and secondary contact.
export default function ContactSection({ contact, onUpdate }) {
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({});
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [banner, setBanner] = useState(null);

  function startEdit() {
    setForm({
      contactNumber:          contact.contactNumber          ?? '',
      secondaryEmail:         contact.secondaryEmail         ?? '',
      secondaryContactNumber: contact.secondaryContactNumber ?? '',
    });
    setErrors({});
    setEditing(true);
  }

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(f => ({ ...f, [name]: value }));
    setErrors(errs => ({ ...errs, [name]: undefined }));
  }

  async function handleSave(e) {
    e.preventDefault();
    const clientErrors = validateContact(form, contact.email);
    if (!isEmpty(clientErrors)) { setErrors(clientErrors); return; }

    setSaving(true);
    try {
      await apiFetch('/api/alumni/me/contact', {
        method: 'PUT',
        body: JSON.stringify({
          contactNumber:          form.contactNumber.trim(),
          secondaryEmail:         form.secondaryEmail.trim()         || null,
          secondaryContactNumber: form.secondaryContactNumber.trim() || null,
        }),
      });
      setEditing(false);
      setBanner({ type: 'success', message: 'Contact information updated.' });
      onUpdate();
    } catch (err) {
      if (err.fieldErrors) setErrors(err.fieldErrors);
      else setBanner({ type: 'error', message: err.message });
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card">
      <div className="section-header">
        <h3>Contact Information</h3>
        {!editing && (
          <button className="btn btn--sm" onClick={startEdit}>Edit</button>
        )}
      </div>
      <StatusMessage {...banner} onDismiss={() => setBanner(null)} />

      {editing ? (
        <form onSubmit={handleSave}>
          <div className="form-row">
            <FormField label="Contact Number *" error={errors.contactNumber}>
              <input className="input" name="contactNumber"
                value={form.contactNumber} onChange={handleChange}
                placeholder="10-digit mobile number" />
            </FormField>
            <FormField label="Secondary Contact" error={errors.secondaryContactNumber}>
              <input className="input" name="secondaryContactNumber"
                value={form.secondaryContactNumber} onChange={handleChange}
                placeholder="Optional" />
            </FormField>
          </div>
          <FormField label="Secondary Email" error={errors.secondaryEmail}>
            <input className="input" type="email" name="secondaryEmail"
              value={form.secondaryEmail} onChange={handleChange}
              placeholder="Optional" />
          </FormField>
          <div className="form-actions">
            <button type="submit" className="btn" disabled={saving}>
              {saving ? 'Saving…' : 'Save'}
            </button>
            <button type="button" className="btn btn--secondary" onClick={() => setEditing(false)}>
              Cancel
            </button>
          </div>
        </form>
      ) : (
        <dl className="info-grid">
          <dt>Contact Number</dt>
          <dd>{contact.contactNumber || <span className="muted">—</span>}</dd>
          <dt>Secondary Email</dt>
          <dd>{contact.secondaryEmail || <span className="muted">—</span>}</dd>
          <dt>Secondary Contact</dt>
          <dd>{contact.secondaryContactNumber || <span className="muted">—</span>}</dd>
        </dl>
      )}
    </section>
  );
}
