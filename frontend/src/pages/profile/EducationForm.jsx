import { useState } from 'react';
import { apiFetch } from '../../api/client';
import { validateEducation, isEmpty } from '../../utils/validation';
import FormField from '../../components/FormField';

// Shared add/edit form for an education record. Pass `initial` when editing.
export default function EducationForm({ initial, onSave, onCancel }) {
  const [form, setForm] = useState({
    degree:      initial?.degree       ?? '',
    collegeName: initial?.collegeName  ?? '',
    address:     initial?.address      ?? '',
    joiningYear: initial?.joiningYear?.toString() ?? '',
    passingYear: initial?.passingYear?.toString() ?? '',
  });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [serverError, setServerError] = useState('');

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(f => ({ ...f, [name]: value }));
    setErrors(errs => ({ ...errs, [name]: undefined, yearOrderValid: undefined }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const clientErrors = validateEducation(form);
    if (!isEmpty(clientErrors)) { setErrors(clientErrors); return; }

    setSaving(true);
    setServerError('');
    try {
      const payload = {
        degree:      form.degree.trim(),
        collegeName: form.collegeName.trim(),
        address:     form.address.trim() || null,
        joiningYear: Number(form.joiningYear),
        passingYear: Number(form.passingYear),
      };
      if (initial) {
        await apiFetch(`/api/alumni/me/educations/${initial.id}`, {
          method: 'PUT', body: JSON.stringify(payload),
        });
        onSave('Education record updated.');
      } else {
        await apiFetch('/api/alumni/me/educations', {
          method: 'POST', body: JSON.stringify(payload),
        });
        onSave('Education record added.');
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
        <FormField label="Degree *" error={errors.degree}>
          <input className="input" name="degree" value={form.degree} onChange={handleChange}
            placeholder="e.g. B.Tech. Computer Science" />
        </FormField>
        <FormField label="College / University *" error={errors.collegeName}>
          <input className="input" name="collegeName" value={form.collegeName} onChange={handleChange} />
        </FormField>
      </div>
      <div className="form-row">
        <FormField label="Joining Year *" error={errors.joiningYear}>
          <input className="input" type="number" name="joiningYear"
            value={form.joiningYear} onChange={handleChange} min="1950" max="2100" />
        </FormField>
        <FormField label="Passing Year *" error={errors.passingYear || errors.yearOrderValid}>
          <input className="input" type="number" name="passingYear"
            value={form.passingYear} onChange={handleChange} min="1950" max="2100" />
        </FormField>
      </div>
      <FormField label="Address" error={errors.address}>
        <input className="input" name="address" value={form.address} onChange={handleChange}
          placeholder="City, country (optional)" />
      </FormField>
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
