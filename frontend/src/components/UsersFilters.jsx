// Filters for the users directory page.
import { useState } from "react";
import { useTranslation } from "react-i18next";

function UsersFilters({ initialValues, onApply, onReset, isLoading }) {
  const { t } = useTranslation();
  const [values, setValues] = useState(initialValues);

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onApply(values);
  }

  function handleReset() {
    const emptyValues = { firstName: "", lastName: "", mail: "" };
    setValues(emptyValues);
    onReset();
  }

  return (
    <form className="filters-form" onSubmit={handleSubmit}>
      <label className="field">
        <span className="field__label">{t("users.filters.firstName.label")}</span>
        <input
          name="firstName"
          value={values.firstName}
          onChange={handleChange}
          placeholder={t("users.filters.firstName.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("users.filters.lastName.label")}</span>
        <input
          name="lastName"
          value={values.lastName}
          onChange={handleChange}
          placeholder={t("users.filters.lastName.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("users.filters.mail.label")}</span>
        <input
          name="mail"
          type="email"
          value={values.mail}
          onChange={handleChange}
          placeholder={t("users.filters.mail.placeholder")}
        />
      </label>

      <div className="actions filters-form__actions">
        <button className="button-primary" type="submit" disabled={isLoading}>
          {isLoading ? t("users.filters.loading") : t("users.filters.apply")}
        </button>
        <button className="button-secondary" type="button" onClick={handleReset} disabled={isLoading}>
          {t("users.filters.reset")}
        </button>
      </div>
    </form>
  );
}

export default UsersFilters;
