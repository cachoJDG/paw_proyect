// Form for creating a new event under a session.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { getSportTheme } from "../constants/sportTheme";

function buildPayload(sessionId, values) {
  return {
    sessionId: Number(sessionId),
    location: values.location.trim(),
    scheduledAt: values.scheduledAt,
    maxParticipants: Number(values.maxParticipants),
  };
}

function validate(values) {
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

  return errors;
}

function getDefaultScheduledAt() {
  const now = new Date();
  now.setDate(now.getDate() + 1);
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  const hours = String(now.getHours()).padStart(2, "0");
  const minutes = String(now.getMinutes()).padStart(2, "0");
  return `${year}-${month}-${day}T${hours}:${minutes}`;
}

function CreateEventForm({ sessionId, sport, onSubmit, onCancel, isSubmitting, submitError, onChangeWhileError }) {
  const { t } = useTranslation();
  const sportTheme = getSportTheme(sport);

  const [values, setValues] = useState({
    scheduledAt: getDefaultScheduledAt(),
    location: "",
    maxParticipants: "10",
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

    onChangeWhileError?.();
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const errors = validate(values);

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    setFieldErrors({});
    await onSubmit(buildPayload(sessionId, values));
  }

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="inline-meta" style={{ marginBottom: "1rem" }}>
        <span className="tag tag--accent" style={{ display: "inline-flex", alignItems: "center", gap: "0.4rem" }}>
          <span>{sportTheme.glyph}</span>
          <span>{sport ? t(`sports.${sport}`, { defaultValue: sport }) : t("session.card.noSport")}</span>
        </span>
        <span className="tag">#{sessionId}</span>
      </div>

      <div className="create-session-form__grid">
        <label className="field create-session-form__field--wide">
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
            placeholder={t("eventCreate.maxParticipants.placeholder")}
          />
          {fieldErrors.maxParticipants ? <span className="form-error-text">{t(fieldErrors.maxParticipants)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("eventCreate.location.label")}</span>
          <input
            type="text"
            name="location"
            value={values.location}
            onChange={handleChange}
            placeholder={t("eventCreate.location.placeholder")}
          />
          {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
        </label>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{t(submitError.key, submitError.values)}</div> : null}

      <div className="actions create-session-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? t("eventCreate.submit.loading") : t("eventCreate.submit.default")}
        </button>
        <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
          {t("eventCreate.cancel")}
        </button>
      </div>
    </form>
  );
}

export default CreateEventForm;
