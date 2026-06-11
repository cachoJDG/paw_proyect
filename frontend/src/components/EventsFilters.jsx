// URL-backed filters for the events list.
import { useState } from "react";
import { useTranslation } from "react-i18next";

function EventsFilters({ initialValues, onApply, onReset, isLoading }) {
  const { t } = useTranslation();
  const [values, setValues] = useState(initialValues);

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((currentValues) => ({
      ...currentValues,
      [name]: value,
    }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onApply(values);
  }

  return (
    <form className="filters-form" onSubmit={handleSubmit}>
      <label className="field">
        <span className="field__label">{t("events.filters.sessionId.label")}</span>
        <input
          name="sessionId"
          type="number"
          min="1"
          placeholder={t("events.filters.sessionId.placeholder")}
          value={values.sessionId}
          onChange={handleChange}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("events.filters.joinedBy.label")}</span>
        <input
          name="joinedBy"
          placeholder={t("sessions.filters.userId.placeholder")}
          value={values.joinedBy}
          onChange={handleChange}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("events.filters.startDate.label")}</span>
        <input
          name="startDate"
          type="date"
          value={values.startDate}
          onChange={handleChange}
        />
      </label>

      <label className="field">
        <span className="field__label">{t("events.filters.endDate.label")}</span>
        <input
          name="endDate"
          type="date"
          value={values.endDate}
          onChange={handleChange}
        />
      </label>

      <div className="actions filters-form__actions">
        <button className="button-primary" type="submit" disabled={isLoading}>
          {isLoading ? t("events.filters.applying") : t("events.filters.apply")}
        </button>
        <button
          className="button-secondary"
          type="button"
          onClick={() => {
            const resetValues = {
              sessionId: "",
              joinedBy: "",
              startDate: "",
              endDate: "",
            };
            setValues(resetValues);
            onReset(resetValues);
          }}
        >
          {t("events.filters.reset")}
        </button>
      </div>
    </form>
  );
}

export default EventsFilters;
