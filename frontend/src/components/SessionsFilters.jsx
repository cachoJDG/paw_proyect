// Controlled filters form for the sessions list, mimicking the legacy JSP layout.
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { SPORTS, LOCATIONS } from "../constants/domain";

function SessionsFilters({ initialValues, onApply, onReset, isLoading, currentUserId }) {
  const { t } = useTranslation();
  const [formValues, setFormValues] = useState(initialValues);

  useEffect(() => {
    setFormValues(initialValues);
  }, [initialValues]);

  function handleChange(event) {
    const { name, value, type, checked } = event.target;

    setFormValues((current) => ({
      ...current,
      [name]: type === "checkbox" ? checked : value,
    }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onApply(formValues);
  }

  return (
    <form className="filter-form-legacy" onSubmit={handleSubmit}>
      <div>
        <label htmlFor="location" className="uk-form-label">
          {t("legacy.session.filters.location")}
        </label>
        <select
          id="location"
          name="location"
          value={formValues.location}
          onChange={handleChange}
        >
          <option value="">{t("legacy.session.filters.locationSelect")}</option>
          {LOCATIONS.filter((loc) => loc !== "-").map((loc) => (
            <option key={loc} value={loc}>
              {loc}
            </option>
          ))}
          <option value="-">{t("legacy.session.filters.unassigned")}</option>
        </select>
      </div>

      <div>
        <label htmlFor="groupName" className="uk-form-label">
          {t("legacy.session.filters.groupName")}
        </label>
        <input
          id="groupName"
          type="text"
          name="groupName"
          value={formValues.groupName}
          onChange={handleChange}
          placeholder={t("legacy.session.filters.groupNamePlaceholder")}
        />
      </div>

      <div>
        <label htmlFor="startDate" className="uk-form-label">
          {t("legacy.session.filters.startdate")}
        </label>
        <input
          id="startDate"
          type="date"
          name="startDate"
          value={formValues.startDate}
          onChange={handleChange}
        />
      </div>

      <div>
        <label htmlFor="endDate" className="uk-form-label">
          {t("legacy.session.filters.enddate")}
        </label>
        <input
          id="endDate"
          type="date"
          name="endDate"
          value={formValues.endDate}
          onChange={handleChange}
          onKeyDown={(e) => e.preventDefault()}
        />
      </div>

      <div>
        <label htmlFor="sport" className="uk-form-label">
          {t("legacy.session.filters.sport")}
        </label>
        <select
          id="sport"
          name="sport"
          value={formValues.sport}
          onChange={handleChange}
        >
          <option value="">{t("legacy.session.filters.sportSelect")}</option>
          <option value={SPORTS.football}>{t(`sports.${SPORTS.football}`)}</option>
          <option value={SPORTS.tennis}>{t(`sports.${SPORTS.tennis}`)}</option>
        </select>
      </div>

      <div className="filter-checkbox-container">
        <label className="filter-checkbox-label">
          <input
            type="checkbox"
            name="isPrivate"
            className="uk-checkbox"
            checked={formValues.isPrivate}
            onChange={handleChange}
          />
          <span className="filter-checkbox-text">
            {t("legacy.session.filters.private")}
          </span>
        </label>
      </div>

      {currentUserId ? (
        <div className="filter-checkbox-container">
          <label className="filter-checkbox-label">
            <input
              type="checkbox"
              name="withFriends"
              className="uk-checkbox"
              checked={Boolean(formValues.friendsOf)}
              onChange={(e) => {
                setFormValues((current) => ({
                  ...current,
                  friendsOf: e.target.checked ? currentUserId : "",
                }));
              }}
            />
            <span className="filter-checkbox-text">
              {t("legacy.session.filters.withFriends")}
            </span>
          </label>
        </div>
      ) : null}

      <div className="filter-button-group">
        <button
          className="filter-button filter-button-secondary"
          type="button"
          onClick={onReset}
          disabled={isLoading}
        >
          {t("legacy.session.filters.clear")}
        </button>
        <button
          className="filter-button filter-button-primary"
          type="submit"
          disabled={isLoading}
        >
          {t("legacy.session.filters.apply")}
        </button>
      </div>
    </form>
  );
}

export default SessionsFilters;
