function ConfirmDialog({
  isOpen,
  modalRef,
  title,
  description,
  error = null,
  confirmLabel,
  cancelLabel,
  onConfirm,
  onCancel,
  isPending = false,
}) {
  if (!isOpen) return null;

  return (
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div className="app-modal__backdrop" onClick={onCancel} aria-hidden="true" />

      <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
        <h2 className="section-title">{title}</h2>
        <p className="helper-text">{description}</p>

        {error ? (
          <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
            {error}
          </div>
        ) : null}

        <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
          <button className="button-primary" type="button" onClick={onConfirm} disabled={isPending}>
            {confirmLabel}
          </button>
          {cancelLabel ? (
            <button className="button-secondary" type="button" onClick={onCancel} disabled={isPending}>
              {cancelLabel}
            </button>
          ) : null}
        </div>
      </div>
    </div>
  );
}

export default ConfirmDialog;
