// Form to reset a password using a backend token.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import PasswordInput from "./PasswordInput";

function ResetPasswordForm({ initialUserId = "", initialToken = "", onSubmit, isSubmitting, submitError, successMessage }) {
  const { t } = useTranslation();
  const [userId, setUserId] = useState(initialUserId);
  const [requestToken, setRequestToken] = useState(initialToken);
  const [password, setPassword] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const isUserIdPrepopulated = Boolean(initialUserId);
  const isTokenPrepopulated = Boolean(initialToken);
  const [fieldError, setFieldError] = useState(null);

  async function handleSubmit(event) {
    event.preventDefault();

    if (!userId.trim()) {
      setFieldError("errors.passwordReset.userIdRequired");
      return;
    }

    if (!requestToken.trim()) {
      setFieldError("errors.passwordReset.tokenRequired");
      return;
    }

    if (!password) {
      setFieldError("errors.passwordReset.passwordRequired");
      return;
    }

    if (password !== confirmation) {
      setFieldError("errors.passwordReset.passwordMismatch");
      return;
    }

    setFieldError(null);
    await onSubmit({ userId: userId.trim(), password, requestToken: requestToken.trim() });
  }

  return (
    <>
      <form className="auth-form" onSubmit={handleSubmit}>
        {!isUserIdPrepopulated && (
          <label className="field">
            <span className="field__label">{t("passwordReset.userId.label")}</span>
            <input
              value={userId}
              onChange={(event) => setUserId(event.target.value)}
              placeholder={t("passwordReset.userId.placeholder")}
            />
          </label>
        )}

        {!isTokenPrepopulated && (
          <label className="field">
            <span className="field__label">{t("passwordReset.token.label")}</span>
            <input
              value={requestToken}
              onChange={(event) => setRequestToken(event.target.value)}
              placeholder={t("passwordReset.token.placeholder")}
            />
          </label>
        )}

        <label className="field">
          <span className="field__label">{t("passwordReset.password.label")}</span>
          <PasswordInput
            autoComplete="new-password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder={t("passwordReset.password.placeholder")}
          />
        </label>

        <label className="field">
          <span className="field__label">{t("passwordReset.confirmation.label")}</span>
          <PasswordInput
            autoComplete="new-password"
            value={confirmation}
            onChange={(event) => setConfirmation(event.target.value)}
            placeholder={t("passwordReset.confirmation.placeholder")}
          />
        </label>

        <div className="actions auth-form__actions--end">
          <button className="button-primary" type="submit" disabled={isSubmitting}>
            {isSubmitting ? t("passwordReset.submit.loading") : t("passwordReset.submit.default")}
          </button>
        </div>
      </form>

      {fieldError ? <div className="status-panel status-panel--error">{t(fieldError)}</div> : null}
      {successMessage ? <div className="status-panel">{successMessage}</div> : null}
      {submitError ? <div className="status-panel status-panel--error">{submitError.message ?? t(submitError.key, submitError.values)}</div> : null}
    </>
  );
}

export default ResetPasswordForm;
