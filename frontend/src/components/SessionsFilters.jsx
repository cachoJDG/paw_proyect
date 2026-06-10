// Controlled filters form for the sessions list.
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { SPORTS } from "../constants/domain";
import { SESSION_PAGE_SIZE_OPTIONS } from "../data/sessionSearch";

function SessionsFilters({ initialValues, onApply, onReset, isLoading }) {
  const { t } = useTranslation();
  const [formValues, setFormValues] = useState(initialValues);

  const sportOptions = [
    { value: "", label: t("sessions.filters.sport.all") },
    { value: SPORTS.football, label: t(`sports.${SPORTS.football}`) },
    { value: SPORTS.tennis, label: t(`sports.${SPORTS.tennis}`) },
  ];

  useEffect(() => {
    setFormValues(initialValues);
  }, [initialValues]);

  function handleChange(event) {
    const { name, value, type, checked } = event.target;
    setFormValues((current) => ({
      ...current,
      [name]: type === "checkbox" ? checked : name === "pageSize" ? Number(value) : value,
    }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onApply(formValues);
  }

  return (
    <form className="filters-form" onSubmit={handleSubmit}>
      <label className="field">
        <span className="field__label">{t("sessions.filters.groupName.label")}</span>
        <input
          type="text"
          name="groupName"
          value={formValues.groupName}
          onChange={handleChange}
          placeholder={t("sessions.filters.groupName.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.location.label")}</span>
        <input
          type="text"
          name="location"
          value={formValues.location}
          onChange={handleChange}
          placeholder={t("sessions.filters.location.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.startDate.label")}</span>
        <input
          type="date"
          name="startDate"
          value={formValues.startDate}
          onChange={handleChange}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.endDate.label")}</span>
        <input
          type="date"
          name="endDate"
          value={formValues.endDate}
          onChange={handleChange}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.sport.label")}</span>
        <select name="sport" value={formValues.sport} onChange={handleChange} className="select-input">
          {sportOptions.map((option) => (
            <option key={option.value || "all"} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </label>

      <label className="checkbox-field">
        <input
          type="checkbox"
          name="isPrivate"
          checked={formValues.isPrivate}
          onChange={handleChange}
        />
        <span>{t("sessions.filters.privateOnly")}</span>
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.ownedBy.label")}</span>
        <input
          type="text"
          name="ownedBy"
          value={formValues.ownedBy}
          onChange={handleChange}
          placeholder={t("sessions.filters.userId.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.joinedBy.label")}</span>
        <input
          type="text"
          name="joinedBy"
          value={formValues.joinedBy}
          onChange={handleChange}
          placeholder={t("sessions.filters.userId.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.friendsOf.label")}</span>
        <input
          type="text"
          name="friendsOf"
          value={formValues.friendsOf}
          onChange={handleChange}
          placeholder={t("sessions.filters.userId.placeholder")}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("sessions.filters.pageSize.label")}</span>
        <select name="pageSize" value={String(formValues.pageSize)} onChange={handleChange} className="select-input">
          {SESSION_PAGE_SIZE_OPTIONS.map((pageSizeOption) => (
            <option key={pageSizeOption} value={pageSizeOption}>
              {t("sessions.filters.pageSize.option", { count: pageSizeOption })}
            </option>
          ))}
        </select>
      </label>

      <div className="actions filters-form__actions">
        <button className="button-primary" type="submit" disabled={isLoading}>
          {isLoading ? t("sessions.filters.applying") : t("sessions.filters.apply")}
        </button>
        <button className="button-secondary" type="button" onClick={onReset} disabled={isLoading}>
          {t("sessions.filters.reset")}
        </button>
      </div>
    </form>
  );
}

export default SessionsFilters;
