import { useEffect, useReducer } from 'react';
import { apiFetch } from '../api/client';

// Same cancel-on-cleanup pattern as the useMenu ignore flag in lab:
// if the component unmounts or path changes before fetch resolves, the stale update is dropped.

const initState = { status: 'loading', data: null, error: null };

function reducer(state, action) {
  switch (action.type) {
    case 'loading': return { ...state, status: 'loading', error: null };
    case 'ready':   return { status: 'ready', data: action.data, error: null };
    case 'error':   return { status: 'error', data: state.data, error: action.error };
    default:        return state;
  }
}

/** Fetches `path` and returns { status: 'loading'|'error'|'ready', data, error, reload }. */
export function useFetch(path) {
  const [state, dispatch] = useReducer(reducer, initState);
  const [rev, reload] = useReducer(n => n + 1, 0);

  useEffect(() => {
    if (!path) return;
    let ignore = false;
    dispatch({ type: 'loading' });
    apiFetch(path)
      .then(data => { if (!ignore) dispatch({ type: 'ready', data }); })
      .catch(err  => { if (!ignore) dispatch({ type: 'error', error: err }); });
    return () => { ignore = true; };
  }, [path, rev]);

  return { ...state, reload };
}
