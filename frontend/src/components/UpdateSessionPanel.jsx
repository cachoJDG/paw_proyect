// Inline panel for editing an existing session.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import UpdateSessionForm from "./UpdateSessionForm";

function UpdateSessionPanel({ session, onSubmit }) {
  const { t } = useTranslation();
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

  return (
    <section className="panel panel--padded detail-update-panel">
      <div className="toolbar">
        <div>
          <h3 className="section-title">{t("sessionUpdate.title")}</h3>
          <p className="helper-text">{t("sessionUpdate.description")}</p>
        </div>

        <button className="button-secondary" type="button" onClick={() => setIsOpen(true)}>
          {t("sessionUpdate.open")}
        </button>
      </div>

      {isOpen ? (
        <div className="app-modal" role="dialog" aria-modal="true">
          <div className="app-modal__backdrop" onClick={handleCancel} />
          <div className="app-modal__card panel panel--padded" style={{ width: "min(760px, 100%)" }}>
            <div className="toolbar" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "1.5rem" }}>
              <div>
                <h3 className="section-title">{t("sessionUpdate.title")}</h3>
                <p className="helper-text">{t("sessionUpdate.description")}</p>
              </div>
              <button className="button-secondary" type="button" onClick={handleCancel} style={{ minHeight: "36px", padding: "0.5rem" }} disabled={isSubmitting}>
                ✕
              </button>
            </div>

            <UpdateSessionForm
              initialValues={session}
              onSubmit={handleSubmit}
              onCancel={handleCancel}
              isSubmitting={isSubmitting}
              submitError={submitError}
              onChangeWhileError={() => setSubmitError(null)}
            />
          </div>
        </div>
      ) : null}
    </section>
  );
}

export default UpdateSessionPanel;
