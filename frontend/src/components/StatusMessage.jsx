// Dismissible success (green) or error (red) banner; renders nothing when message is falsy.
export default function StatusMessage({ type, message, onDismiss }) {
  if (!message) return null;
  return (
    <div className={`status-message status-message--${type}`} role="alert">
      <span>{message}</span>
      <button className="status-message__close" onClick={onDismiss} aria-label="Dismiss">×</button>
    </div>
  );
}
