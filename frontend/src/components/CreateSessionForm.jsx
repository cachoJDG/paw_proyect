// Minimal form for creating a new session.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { LOCATIONS, SPORTS } from "../constants/domain";

const INITIAL_FORM = {
  sport: "",
  groupName: "",
  description: "",
  location: "",
  maxPlayers: "5",
  isPrivate: false,
};

function buildPayload(values) {
  return {
    sport: values.sport,
    groupName: values.groupName.trim(),
    description: values.description.trim(),
    location: values.location,
    maxPlayers: Number(values.maxPlayers),
    isPrivate: values.isPrivate,
  };
}

function validate(values) {
  const errors = {};

  if (!values.sport) errors.sport = "errors.sessionCreate.sportRequired";
  if (!values.groupName.trim()) errors.groupName = "errors.sessionCreate.groupNameRequired";

  const description = values.description.trim();
  if (!description) {
    errors.description = "errors.sessionCreate.descriptionRequired";
  } else if (description.length < 4) {
    errors.description = "errors.sessionCreate.descriptionTooShort";
  }

  if (!values.location) errors.location = "errors.sessionCreate.locationRequired";

  const maxPlayers = Number(values.maxPlayers);
  if (!Number.isInteger(maxPlayers)) {
    errors.maxPlayers = "errors.sessionCreate.maxPlayersRequired";
  } else if (maxPlayers < 2 || maxPlayers > 50) {
    errors.maxPlayers = "errors.sessionCreate.maxPlayersRange";
  }

  return errors;
}

function CreateSessionForm({ onSubmit, onCancel, isSubmitting, submitError, onChangeWhileError }) {
  const { t } = useTranslation();
  const [values, setValues] = useState(INITIAL_FORM);
  const [fieldErrors, setFieldErrors] = useState({});

  function handleChange(event) {
    const { name, value, type, checked } = event.target;
    setValues((current) => ({
      ...current,
      [name]: type === "checkbox" ? checked : value,
    }));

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
    await onSubmit(buildPayload(values));
  }

  const locationOptions = LOCATIONS.filter((location) => location !== "-");

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <label className="field">
          <span className="field__label">{t("sessionCreate.sport.label")}</span>
          <select className="select-input" name="sport" value={values.sport} onChange={handleChange}>
            <option value="">{t("sessionCreate.sport.placeholder")}</option>
            <option value={SPORTS.football}>{t(`sports.${SPORTS.football}`)}</option>
            <option value={SPORTS.tennis}>{t(`sports.${SPORTS.tennis}`)}</option>
          </select>
          {fieldErrors.sport ? <span className="form-error-text">{t(fieldErrors.sport)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionCreate.groupName.label")}</span>
          <input
            type="text"
            name="groupName"
            value={values.groupName}
            onChange={handleChange}
            placeholder={t("sessionCreate.groupName.placeholder")}
          />
          {fieldErrors.groupName ? <span className="form-error-text">{t(fieldErrors.groupName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("sessionCreate.description.label")}</span>
          <textarea
            name="description"
            rows="3"
            value={values.description}
            onChange={handleChange}
            placeholder={t("sessionCreate.description.placeholder")}
          />
          {fieldErrors.description ? <span className="form-error-text">{t(fieldErrors.description)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionCreate.location.label")}</span>
          <select className="select-input" name="location" value={values.location} onChange={handleChange}>
            <option value="">{t("sessionCreate.location.placeholder")}</option>
            {locationOptions.map((location) => (
              <option key={location} value={location}>{location}</option>
            ))}
          </select>
          {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionCreate.maxPlayers.label")}</span>
          <input
            type="number"
            name="maxPlayers"
            min="2"
            max="50"
            value={values.maxPlayers}
            onChange={handleChange}
          />
          {fieldErrors.maxPlayers ? <span className="form-error-text">{t(fieldErrors.maxPlayers)}</span> : null}
        </label>

        <label className="checkbox-field create-session-form__privacy">
          <input type="checkbox" name="isPrivate" checked={values.isPrivate} onChange={handleChange} />
          <span>{t("sessionCreate.isPrivate.label")}</span>
        </label>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}

      <div className="actions create-session-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? t("sessionCreate.submit.loading") : t("sessionCreate.submit.default")}
        </button>
        <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
          {t("sessionCreate.cancel")}
        </button>
      </div>
    </form>
  );
}

export default CreateSessionForm;
