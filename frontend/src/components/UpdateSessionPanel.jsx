// Inline panel for editing an existing session.
import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import UpdateSessionForm from "./UpdateSessionForm";
import { useModalDismiss } from "../hooks/useModalDismiss";

function UpdateSessionPanel({ session, onSubmit, variant = "panel" }) {
  const { t } = useTranslation();
  const formId = useId();
  const [isOpen, setIsOpen] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(payload) {
    setIsSubmitting(true);
    setSubmitError(null);

    try {
      await onSubmit(payload);
      setIsOpen(false);
    } catch (error) {
      if (error?.key !== "errors.auth.sessionExpired") {
        setSubmitError(error?.key ? error : { key: "errors.sessionUpdate.network" });
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  function handleCancel() {
    setSubmitError(null);
    setIsOpen(false);
  }

  const modalRef = useModalDismiss(isOpen, handleCancel);

  const trigger = (
    <button className="button-secondary" type="button" onClick={() => setIsOpen(true)}>
      {t("sessionUpdate.open")}
    </button>
  );

  const modal = isOpen ? (
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("sessionUpdate.title")}
    >
      <div className="app-modal__backdrop" onClick={handleCancel} />
      <div className="app-modal__card panel panel--padded session-update-modal-card" style={{ width: "min(760px, 100%)" }}>
        <div className="toolbar" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "1.5rem" }}>
          <div>
            <h3 className="section-title">{t("sessionUpdate.title")}</h3>
            <p className="helper-text">{t("sessionUpdate.description")}</p>
          </div>
          <button className="button-secondary" type="button" onClick={handleCancel} style={{ minHeight: "36px", padding: "0.5rem" }} disabled={isSubmitting}>
            ✕
          </button>
        </div>

        <div className="session-update-modal-body">
          <UpdateSessionForm
            formId={formId}
            initialValues={session}
            onSubmit={handleSubmit}
            onCancel={handleCancel}
            isSubmitting={isSubmitting}
            submitError={submitError}
            onChangeWhileError={() => setSubmitError(null)}
            showActions={false}
          />
        </div>

        <div className="actions create-session-form__actions session-update-modal-actions">
          <button className="button-primary" type="submit" form={formId} disabled={isSubmitting}>
            {isSubmitting ? t("sessionUpdate.submit.loading") : t("sessionUpdate.submit.default")}
          </button>
          <button className="button-secondary" type="button" onClick={handleCancel} disabled={isSubmitting}>
            {t("sessionUpdate.cancel")}
          </button>
        </div>
      </div>
    </div>
  ) : null;

  if (variant === "button") {
    return (
      <>
        {trigger}
        {modal}
      </>
    );
  }

  return (
    <section className="panel panel--padded detail-update-panel">
      <div className="toolbar">
        <div>
          <h3 className="section-title">{t("sessionUpdate.title")}</h3>
          <p className="helper-text">{t("sessionUpdate.description")}</p>
        </div>

        {trigger}
      </div>

      {modal}
    </section>
  );
}

export default UpdateSessionPanel;
