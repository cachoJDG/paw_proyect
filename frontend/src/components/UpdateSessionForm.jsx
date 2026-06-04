// Minimal form for editing an existing session.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { LOCATIONS } from "../constants/domain";

function buildPayload(values) {
  return {
    groupName: values.groupName.trim(),
    description: values.description.trim(),
    location: values.location,
    maxPlayers: Number(values.maxPlayers),
  };
}

function validate(values) {
  const errors = {};

  if (!values.groupName.trim()) errors.groupName = "errors.sessionUpdate.groupNameRequired";

  const description = values.description.trim();
  if (description.length > 100) {
    errors.description = "errors.sessionUpdate.descriptionTooLong";
  }

  if (!values.location) errors.location = "errors.sessionUpdate.locationRequired";

  const maxPlayers = Number(values.maxPlayers);
  if (!Number.isInteger(maxPlayers)) {
    errors.maxPlayers = "errors.sessionUpdate.maxPlayersRequired";
  } else if (maxPlayers < 2 || maxPlayers > 50) {
    errors.maxPlayers = "errors.sessionUpdate.maxPlayersRange";
  }

  return errors;
}

function UpdateSessionForm({ initialValues, onSubmit, onCancel, isSubmitting, submitError, onChangeWhileError }) {
  const { t } = useTranslation();
  const [values, setValues] = useState({
    groupName: initialValues.groupName ?? "",
    description: initialValues.description ?? "",
    location: initialValues.location ?? "",
    maxPlayers: String(initialValues.maxPlayers ?? ""),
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
    await onSubmit(buildPayload(values));
  }

  const locationOptions = LOCATIONS.filter((location) => location !== "-");

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <label className="field">
          <span className="field__label">{t("sessionUpdate.groupName.label")}</span>
          <input
            type="text"
            name="groupName"
            value={values.groupName}
            onChange={handleChange}
            placeholder={t("sessionUpdate.groupName.placeholder")}
          />
          {fieldErrors.groupName ? <span className="form-error-text">{t(fieldErrors.groupName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("sessionUpdate.description.label")}</span>
          <textarea
            name="description"
            rows="3"
            value={values.description}
            onChange={handleChange}
            placeholder={t("sessionUpdate.description.placeholder")}
          />
          {fieldErrors.description ? <span className="form-error-text">{t(fieldErrors.description)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionUpdate.location.label")}</span>
          <select className="select-input" name="location" value={values.location} onChange={handleChange}>
            <option value="">{t("sessionUpdate.location.placeholder")}</option>
            {locationOptions.map((location) => (
              <option key={location} value={location}>{location}</option>
            ))}
          </select>
          {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("sessionUpdate.maxPlayers.label")}</span>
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
      </div>

      {submitError ? <div className="status-panel status-panel--error">{t(submitError.key, submitError.values)}</div> : null}

      <div className="actions create-session-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? t("sessionUpdate.submit.loading") : t("sessionUpdate.submit.default")}
        </button>
        <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
          {t("sessionUpdate.cancel")}
        </button>
      </div>
    </form>
  );
}

export default UpdateSessionForm;
