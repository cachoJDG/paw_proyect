import { useEffect, useState } from "react";

const SPORT_OPTIONS = [
  { value: "", label: "Todos los deportes" },
  { value: "FOOTBALL", label: "Football" },
  { value: "TENNIS", label: "Tennis" },
];

function SessionsFilters({ initialValues, onApply, onReset, isLoading }) {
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
    <form className="filters-form" onSubmit={handleSubmit}>
      <label className="field">
        <span className="field__label">Nombre del grupo</span>
        <input
          type="text"
          name="groupName"
          value={formValues.groupName}
          onChange={handleChange}
          placeholder="Ej. Los pibes del martes"
        />
      </label>

      <label className="field">
        <span className="field__label">Ubicacion</span>
        <input
          type="text"
          name="location"
          value={formValues.location}
          onChange={handleChange}
          placeholder="Ej. Palermo"
        />
      </label>

      <label className="field">
        <span className="field__label">Deporte</span>
        <select name="sport" value={formValues.sport} onChange={handleChange} className="select-input">
          {SPORT_OPTIONS.map((option) => (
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
        <span>Solo sesiones privadas</span>
      </label>

      <div className="actions filters-form__actions">
        <button className="button-primary" type="submit" disabled={isLoading}>
          {isLoading ? "Aplicando..." : "Aplicar filtros"}
        </button>
        <button className="button-secondary" type="button" onClick={onReset} disabled={isLoading}>
          Limpiar
        </button>
      </div>
    </form>
  );
}

export default SessionsFilters;
