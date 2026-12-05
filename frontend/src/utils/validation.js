// Client-side validation rules that mirror the backend Bean Validation constraints.
// Each function returns an object { field: 'message' } — empty object means valid.

const MOBILE_RE = /^[6-9][0-9]{9}$/;
const EMAIL_RE  = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const today     = () => new Date().toISOString().split('T')[0];

/** Validates UpdateContactRequest fields. Pass loginEmail to catch the secondaryEmail clash. */
export function validateContact({ contactNumber, secondaryEmail, secondaryContactNumber }, loginEmail) {
  const errors = {};
  if (!contactNumber?.trim()) {
    errors.contactNumber = 'Contact number is required';
  } else if (!MOBILE_RE.test(contactNumber.trim())) {
    errors.contactNumber = 'Must be a valid 10-digit Indian mobile number starting with 6–9';
  }
  if (secondaryEmail?.trim()) {
    if (!EMAIL_RE.test(secondaryEmail.trim()))
      errors.secondaryEmail = 'Must be a valid email address';
    else if (loginEmail && secondaryEmail.trim().toLowerCase() === loginEmail.toLowerCase())
      errors.secondaryEmail = 'Secondary email cannot match your login email';
  }
  if (secondaryContactNumber?.trim() && !MOBILE_RE.test(secondaryContactNumber.trim()))
    errors.secondaryContactNumber = 'Must be a valid 10-digit Indian mobile number starting with 6–9';
  return errors;
}

/** Validates EducationRequest fields. */
export function validateEducation({ degree, collegeName, joiningYear, passingYear }) {
  const errors = {};
  if (!degree?.trim())      errors.degree      = 'Degree is required';
  if (!collegeName?.trim()) errors.collegeName = 'College / university name is required';

  const jy = Number(joiningYear);
  if (!joiningYear) {
    errors.joiningYear = 'Joining year is required';
  } else if (!Number.isInteger(jy) || jy < 1950 || jy > 2100) {
    errors.joiningYear = 'Year must be between 1950 and 2100';
  }

  const py = Number(passingYear);
  if (!passingYear) {
    errors.passingYear = 'Passing year is required';
  } else if (!Number.isInteger(py) || py < 1950 || py > 2100) {
    errors.passingYear = 'Year must be between 1950 and 2100';
  } else if (joiningYear && py < jy) {
    errors.yearOrderValid = 'Passing year must be ≥ joining year';
  }
  return errors;
}

/** Validates AlumniOrganisationRequest fields. */
export function validateOrganisation({ organisationId, position, joiningDate, leavingDate, currentlyWorking }) {
  const errors = {};
  if (!organisationId)      errors.organisationId = 'Please select an organisation';
  if (!position?.trim())    errors.position       = 'Position / job title is required';

  if (!joiningDate) {
    errors.joiningDate = 'Joining date is required';
  } else if (joiningDate > today()) {
    errors.joiningDate = 'Joining date cannot be in the future';
  }

  if (!currentlyWorking && leavingDate) {
    if (leavingDate > today())
      errors.leavingDate = 'Leaving date cannot be in the future';
    else if (joiningDate && leavingDate < joiningDate)
      errors.dateOrderValid = 'Leaving date must be on or after joining date';
  }
  return errors;
}

/** Validates OrganisationRequest for admin CRUD. */
export function validateOrgAdmin({ name }) {
  const errors = {};
  if (!name?.trim()) errors.name = 'Organisation name is required';
  return errors;
}

/** Returns true when the errors object has no entries. */
export function isEmpty(errors) {
  return Object.keys(errors).length === 0;
}
