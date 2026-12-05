import { useState } from 'react';
import { useFetch } from '../../hooks/useFetch';
import { apiFetch } from '../../api/client';
import { validateOrganisation, isEmpty } from '../../utils/validation';
import FormField from '../../components/FormField';

// Add/edit form for a work stint. Fetches the org list for the select dropdown.
export default function OrganisationForm({ initial, onSave, onCancel }) {
  const { data: orgs } = useFetch('/api/organisations');
  const today = new Date().toISOString().split('T')[0];

  const [form, setForm] = useState({
    organisationId:  initial?.organisationId?.toString() ?? '',
    position:        initial?.position    ?? '',
    joiningDate:     initial?.joiningDate ?? '',
    leavingDate:     initial?.leavingDate ?? '',
    currentlyWorking: initial?.current   ?? false,
  });
  const [errors, setErrors]           = useState({});
  const [saving, setSaving]           = useState(false);
  const [serverError, setServerError] = useState('');

  function handleChange(e) {
    const { name, value, type, checked } = e.target;
    if (type === 'checkbox') {
      setForm(f => ({ ...f, [name]: checked, ...(checked ? { leavingDate: '' } : {}) }));
    } else {
      setForm(f => ({ ...f, [name]: value }));
    }
    setErrors(errs => ({ ...errs, [name]: undefined, dateOrderValid: undefined }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const clientErrors = validateOrganisation(form);
    if (!isEmpty(clientErrors)) { setErrors(clientErrors); return; }

    setSaving(true);
    setServerError('');
    try {
      const payload = {
        organisationId: Number(form.organisationId),
        position:       form.position.trim(),
        joiningDate:    form.joiningDate,
        leavingDate:    form.currentlyWorking ? null : (form.leavingDate || null),
      };
      if (initial) {
        await apiFetch(`/api/alumni/me/organisations/${initial.id}`, {
          method: 'PUT', body: JSON.stringify(payload),
        });
        onSave('Work stint updated.');
      } else {
        await apiFetch('/api/alumni/me/organisations', {
          method: 'POST', body: JSON.stringify(payload),
        });
        onSave('Work stint added.');
      }
    } catch (err) {
      if (err.fieldErrors) setErrors(err.fieldErrors);
      else setServerError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="inline-form" onSubmit={handleSubmit}>
      <div className="form-row">
        <FormField label="Organisation *" error={errors.organisationId}>
          <select className="input" name="organisationId"
            value={form.organisationId} onChange={handleChange}>
            <option value="">Select an organisation</option>
            {orgs?.map(o => (
              <option key={o.id} value={o.id}>{o.name}</option>
            ))}
          </select>
        </FormField>
        <FormField label="Position / Title *" error={errors.position}>
          <input className="input" name="position"
            value={form.position} onChange={handleChange}
            placeholder="e.g. Software Engineer" />
        </FormField>
      </div>
      <div className="form-row">
        <FormField label="Joining Date *" error={errors.joiningDate}>
          <input className="input" type="date" name="joiningDate"
            value={form.joiningDate} max={today} onChange={handleChange} />
        </FormField>
        <FormField label="Leaving Date" error={errors.leavingDate || errors.dateOrderValid}>
          <input className="input" type="date" name="leavingDate"
            value={form.leavingDate} max={today}
            disabled={form.currentlyWorking} onChange={handleChange} />
        </FormField>
      </div>
      <label className="checkbox-label">
        <input type="checkbox" name="currentlyWorking"
          checked={form.currentlyWorking} onChange={handleChange} />
        I currently work here
      </label>
      {serverError && <p className="form-error form-error--standalone">{serverError}</p>}
      <div className="form-actions">
        <button type="submit" className="btn" disabled={saving}>
          {saving ? 'Saving…' : (initial ? 'Update' : 'Add')}
        </button>
        <button type="button" className="btn btn--secondary" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
