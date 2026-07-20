// Form to request a password reset email.
import { useState } from "react";
import { useTranslation } from "react-i18next";

function ForgotPasswordForm({ onSubmit, isSubmitting, submitError, successMessage }) {
  const { t } = useTranslation();
  const [email, setEmail] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    await onSubmit(email.trim());
  }

  return (
    <>
      <form className="auth-form" onSubmit={handleSubmit}>
        <label className="field">
          <span className="field__label">{t("passwordForgot.email.label")}</span>
          <input
            type="email"
            autoComplete="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            placeholder={t("passwordForgot.email.placeholder")}
          />
        </label>

        {!successMessage ? (
          <div className="actions auth-form__actions--end">
            <button className="button-primary" type="submit" disabled={isSubmitting}>
              {isSubmitting ? t("passwordForgot.submit.loading") : t("passwordForgot.submit.default")}
            </button>
          </div>
        ) : null}
      </form>

      {successMessage ? <div className="status-panel">{successMessage}</div> : null}
      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}
    </>
  );
}

export default ForgotPasswordForm;
