const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

/**
 * Thin fetch wrapper: injects Bearer token, redirects on 401, and throws errors that
 * carry `error.status` and `error.fieldErrors` for per-field form handling.
 */
export async function apiFetch(path, options = {}) {
  const token = sessionStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, { ...options, headers });
  } catch {
    throw new Error('Cannot reach the server. Please try again.');
  }

  if (response.status === 401) {
    sessionStorage.removeItem('token');
    window.location.replace('/?expired=1');
    return;
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    let fieldErrors;
    try {
      const body = await response.json();
      if (body.message) message = body.message;
      if (body.fieldErrors) fieldErrors = body.fieldErrors;
    } catch { /* non-JSON body */ }
    const err = new Error(message);
    err.status = response.status;
    err.fieldErrors = fieldErrors;
    throw err;
  }

  if (response.status === 204) return null;
  return response.json();
}
