// Inline panel for creating a new session.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import CreateSessionForm from "./CreateSessionForm";

function CreateSessionPanel({ onSubmit }) {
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
        setSubmitError(error?.key ? error : { key: "errors.sessionCreate.network" });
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
    <div className="panel panel--padded create-session-panel">
      <div className="toolbar">
        <div>
          <h2 className="section-title">{t("sessionCreate.title")}</h2>
          <p className="helper-text">{t("sessionCreate.description")}</p>
        </div>

        {!isOpen ? (
          <button className="button-primary" type="button" onClick={() => setIsOpen(true)}>
            {t("sessionCreate.open")}
          </button>
        ) : null}
      </div>

      {isOpen ? (
        <CreateSessionForm
          onSubmit={handleSubmit}
          onCancel={handleCancel}
          isSubmitting={isSubmitting}
          submitError={submitError}
          onChangeWhileError={() => setSubmitError(null)}
        />
      ) : null}
    </div>
  );
}

export default CreateSessionPanel;
