const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

/**
 * Thin wrapper around fetch that:
 *  - prefixes every path with BASE_URL
 *  - sends/expects JSON
 *  - throws an Error whose message is the backend ApiError.message on non-2xx
 */
export async function apiFetch(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    // TODO: add Authorization header here once Google OIDC is wired up
    //   Authorization: `Bearer ${getToken()}`
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${path}`, { ...options, headers });

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      if (body.message) message = body.message;
    } catch {
      // non-JSON error body – keep default message
    }
    throw new Error(message);
  }

  // 204 No Content has no body
  if (response.status === 204) return null;
  return response.json();
}
