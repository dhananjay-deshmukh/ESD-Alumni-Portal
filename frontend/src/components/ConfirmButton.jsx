import { useState } from 'react';

// Delete button that expands inline to "Confirm? Yes / No" — avoids window.confirm.
export default function ConfirmButton({ onConfirm, disabled, label = 'Delete' }) {
  const [confirming, setConfirming] = useState(false);

  if (confirming) {
    return (
      <span className="confirm-inline">
        <span className="confirm-prompt">Confirm?</span>
        <button
          className="btn btn--danger btn--sm"
          onClick={() => { setConfirming(false); onConfirm(); }}>
          Yes
        </button>
        <button className="btn btn--sm btn--secondary" onClick={() => setConfirming(false)}>
          No
        </button>
      </span>
    );
  }
  return (
    <button
      className="btn btn--danger btn--sm"
      disabled={disabled}
      onClick={() => setConfirming(true)}>
      {label}
    </button>
  );
}
