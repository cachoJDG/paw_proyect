import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useModalDismiss } from "../hooks/useModalDismiss";

function EventEditModal({ eventSummary, isOpen, onClose, onSubmit, isSubmitting, submitError }) {
  const { t } = useTranslation();
  const modalRef = useModalDismiss(isOpen, onClose);

  const [values, setValues] = useState({
    scheduledAt: eventSummary?.scheduledAt ? eventSummary.scheduledAt.substring(0, 16) : "",
    location: eventSummary?.location ?? "",
    maxParticipants: String(eventSummary?.participantsLimit ?? 10),
  });
  const [fieldErrors, setFieldErrors] = useState({});

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));

    if (fieldErrors[name]) {
      setFieldErrors((current) => {
        const next = { ...current };
        delete next[name];
        return next;
      });
    }
  }

  function handleSubmit(event) {
    event.preventDefault();
    const errors = {};
    if (!values.scheduledAt) {
      errors.scheduledAt = "errors.eventCreate.scheduledAtRequired";
    }
    if (!values.location.trim()) {
      errors.location = "errors.eventCreate.locationRequired";
    }
    if (!values.maxParticipants) {
      errors.maxParticipants = "errors.eventCreate.maxParticipantsRequired";
    } else if (Number(values.maxParticipants) < 2) {
      errors.maxParticipants = "errors.eventCreate.maxParticipantsMin";
    }

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    onSubmit({
      location: values.location.trim(),
      scheduledAt: values.scheduledAt,
      maxParticipants: Number(values.maxParticipants),
    });
  }

  if (!isOpen) return null;

  return (
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("eventUpdate.title")}
    >
      <div className="app-modal__backdrop" onClick={onClose} aria-hidden="true" />
      <div className="app-modal__card panel panel--padded" style={{ maxWidth: "500px", width: "90%", zIndex: 1000 }}>
        <h2 className="section-title">{t("eventUpdate.title")}</h2>
        <p className="helper-text">{t("eventUpdate.description")}</p>

        <form onSubmit={handleSubmit} style={{ marginTop: "1.5rem" }}>
          <div className="create-session-form__grid" style={{ display: "grid", gap: "1rem", marginBottom: "1.5rem" }}>
            <label className="field">
              <span className="field__label">{t("eventCreate.scheduledAt.label")}</span>
              <input
                type="datetime-local"
                name="scheduledAt"
                value={values.scheduledAt}
                onChange={handleChange}
              />
              {fieldErrors.scheduledAt ? <span className="form-error-text">{t(fieldErrors.scheduledAt)}</span> : null}
            </label>

            <label className="field">
              <span className="field__label">{t("eventCreate.maxParticipants.label")}</span>
              <input
                type="number"
                name="maxParticipants"
                min="2"
                max="100"
                value={values.maxParticipants}
                onChange={handleChange}
              />
              {fieldErrors.maxParticipants ? <span className="form-error-text">{t(fieldErrors.maxParticipants)}</span> : null}
            </label>

            <label className="field">
              <span className="field__label">{t("eventCreate.location.label")}</span>
              <input
                type="text"
                name="location"
                value={values.location}
                onChange={handleChange}
              />
              {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
            </label>
          </div>

          {submitError ? (
            <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
              {t(submitError.key, submitError.values)}
            </div>
          ) : null}

          <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
            <button className="button-primary" type="submit" disabled={isSubmitting}>
              {isSubmitting ? t("eventUpdate.submit.loading") : t("eventUpdate.submit.default")}
            </button>
            <button className="button-secondary" type="button" onClick={onClose} disabled={isSubmitting}>
              {t("eventCreate.cancel")}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}


export default EventEditModal;
