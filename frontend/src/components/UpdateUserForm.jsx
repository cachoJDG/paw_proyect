// Minimal form for editing the current user details.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { SUPPORTED_LANGUAGES } from "../constants/i18n";

function buildPayload(values) {
  return {
    firstName: values.firstName.trim(),
    lastName: values.lastName.trim(),
    language: values.language,
  };
}

function validate(values) {
  const errors = {};

  if (!values.firstName.trim()) errors.firstName = "errors.userUpdate.firstNameRequired";
  if (!values.lastName.trim()) errors.lastName = "errors.userUpdate.lastNameRequired";
  if (!values.language) errors.language = "errors.userUpdate.languageRequired";

  return errors;
}

function UpdateUserForm({ initialValues, onSubmit, onCancel, isSubmitting, submitError, onChangeWhileError }) {
  const { t } = useTranslation();
  const [values, setValues] = useState({
    firstName: initialValues.firstName ?? "",
    lastName: initialValues.lastName ?? "",
    language: initialValues.language ?? "",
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

  return (
    <form className="create-session-form" onSubmit={handleSubmit}>
      <div className="create-session-form__grid">
        <label className="field">
          <span className="field__label">{t("userUpdate.firstName.label")}</span>
          <input
            type="text"
            name="firstName"
            value={values.firstName}
            onChange={handleChange}
            placeholder={t("userUpdate.firstName.placeholder")}
          />
          {fieldErrors.firstName ? <span className="form-error-text">{t(fieldErrors.firstName)}</span> : null}
        </label>

        <label className="field">
          <span className="field__label">{t("userUpdate.lastName.label")}</span>
          <input
            type="text"
            name="lastName"
            value={values.lastName}
            onChange={handleChange}
            placeholder={t("userUpdate.lastName.placeholder")}
          />
          {fieldErrors.lastName ? <span className="form-error-text">{t(fieldErrors.lastName)}</span> : null}
        </label>

        <label className="field create-session-form__field--wide">
          <span className="field__label">{t("userUpdate.language.label")}</span>
          <select className="select-input" name="language" value={values.language} onChange={handleChange}>
            <option value="">{t("userUpdate.language.placeholder")}</option>
            {SUPPORTED_LANGUAGES.map((language) => (
              <option key={language} value={language}>{t(`language.${language}`)}</option>
            ))}
          </select>
          {fieldErrors.language ? <span className="form-error-text">{t(fieldErrors.language)}</span> : null}
        </label>
      </div>

      {submitError ? <div className="status-panel status-panel--error">{t(submitError.key, submitError.values)}</div> : null}

      <div className="actions create-session-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? t("userUpdate.submit.loading") : t("userUpdate.submit.default")}
        </button>
        <button className="button-secondary" type="button" onClick={onCancel} disabled={isSubmitting}>
          {t("userUpdate.cancel")}
        </button>
      </div>
    </form>
  );
}

export default UpdateUserForm;
