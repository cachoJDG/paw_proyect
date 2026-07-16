import { useState } from "react";
import { useTranslation } from "react-i18next";

function EyeIcon({ isClosed }) {
  if (isClosed) {
    return (
      <svg className="password-field__icon" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M3 3L21 21" />
        <path d="M10.6 10.6A2 2 0 0 0 13.4 13.4" />
        <path d="M8.5 5.4A10.7 10.7 0 0 1 12 4.8C16.9 4.8 20.1 8 22 12C21.3 13.5 20.4 14.8 19.3 15.9" />
        <path d="M15.2 18.6A10.5 10.5 0 0 1 12 19.2C7.1 19.2 3.9 16 2 12C2.8 10.3 3.8 8.9 5.1 7.8" />
      </svg>
    );
  }

  return (
    <svg className="password-field__icon" viewBox="0 0 24 24" aria-hidden="true">
      <path d="M2 12C3.9 8 7.1 4.8 12 4.8C16.9 4.8 20.1 8 22 12C20.1 16 16.9 19.2 12 19.2C7.1 19.2 3.9 16 2 12Z" />
      <path d="M12 9.2A2.8 2.8 0 1 1 12 14.8A2.8 2.8 0 0 1 12 9.2Z" />
    </svg>
  );
}

function PasswordInput(props) {
  const { t } = useTranslation();
  const [isVisible, setIsVisible] = useState(false);

  return (
    <span className="password-field">
      <input {...props} type={isVisible ? "text" : "password"} />
      <button
        className="password-field__toggle"
        type="button"
        onClick={() => setIsVisible((current) => !current)}
        aria-label={isVisible ? t("login.password.hide") : t("login.password.show")}
      >
        <EyeIcon isClosed={isVisible} />
      </button>
    </span>
  );
}

export default PasswordInput;
