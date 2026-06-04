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
    <section className="panel panel--padded create-session-panel">
      <div className="toolbar">
        <div>
          <h3 className="section-title">{t("sessionUpdate.title")}</h3>
          <p className="helper-text">{t("sessionUpdate.description")}</p>
        </div>

        {!isOpen ? (
          <button className="button-secondary" type="button" onClick={() => setIsOpen(true)}>
            {t("sessionUpdate.open")}
          </button>
        ) : null}
      </div>

      {isOpen ? (
        <UpdateSessionForm
          initialValues={session}
          onSubmit={handleSubmit}
          onCancel={handleCancel}
          isSubmitting={isSubmitting}
          submitError={submitError}
          onChangeWhileError={() => setSubmitError(null)}
        />
      ) : null}
    </section>
  );
}

export default UpdateSessionPanel;
