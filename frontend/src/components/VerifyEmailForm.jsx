import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";

function VerifyEmailForm({
  initialEmail = "",
  initialCode = "",
  hasToken = false,
  onSubmit,
  isSubmitting,
  submitError,
  successMessage,
  onResend,
  isResending,
  resendError,
  resendSuccess,
}) {
  const { t } = useTranslation();
  const [email, setEmail] = useState(initialEmail);
  const [code, setCode] = useState(initialCode);
  const isEmailPrepopulated = Boolean(initialEmail);

  useEffect(() => {
    if (initialEmail) {
      setEmail(initialEmail);
    }
  }, [initialEmail]);

  useEffect(() => {
    if (initialCode) {
      setCode(initialCode);
    }
  }, [initialCode]);

  async function handleSubmit(event) {
    event.preventDefault();
    if (!email.trim() || (!hasToken && !code.trim())) return;
    await onSubmit({ email: email.trim(), code: code.trim() });
  }

  async function handleResendClick(event) {
    event.preventDefault();
    if (!email.trim()) return;
    await onResend(email.trim());
  }

  return (
    <>
      <form className="auth-form" onSubmit={handleSubmit}>
        {isEmailPrepopulated ? (
          <div className="profile-readonly-item">
            <span className="field__label">{t("verification.email.label")}</span>
            <p>{email}</p>
          </div>
        ) : (
          <label className="field">
            <span className="field__label">{t("verification.email.label")}</span>
            <input
              type="email"
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder={t("verification.email.placeholder")}
              required
              disabled={isSubmitting}
            />
          </label>
        )}

        {!hasToken && (
          <label className="field">
            <span className="field__label">{t("verification.code.label")}</span>
            <input
              type="text"
              value={code}
              onChange={(event) => setCode(event.target.value)}
              placeholder={t("verification.code.placeholder")}
              required
              disabled={isSubmitting}
            />
          </label>
        )}

        <div className="actions auth-form__actions" style={{ display: "flex", flexDirection: "column", gap: "1rem" }}>
          <button
            className="button-primary"
            type="submit"
            disabled={isSubmitting || !email.trim() || (!hasToken && !code.trim())}
            style={{ width: "100%" }}
          >
            {isSubmitting
              ? t("verification.submit.loading")
              : hasToken
              ? t("verification.submit.confirm")
              : t("verification.submit.default")}
          </button>
          
          <button
            className="button-link"
            type="button"
            onClick={handleResendClick}
            disabled={isResending || !email.trim() || isSubmitting}
            style={{ 
              background: "none", 
              border: "none", 
              color: "var(--color-primary-light, #a5b4fc)", 
              textDecoration: "underline", 
              cursor: "pointer",
              fontSize: "0.875rem",
              padding: "0.5rem 0"
            }}
          >
            {isResending ? t("verification.resend.loading") : t("verification.resend.label")}
          </button>
        </div>
      </form>

      {successMessage && <div className="status-panel status-panel--success">{successMessage}</div>}
      {submitError && (
        <div className="status-panel status-panel--error">
          {submitError.message ?? t(submitError.key, submitError.values)}
        </div>
      )}
      
      {resendSuccess && <div className="status-panel status-panel--success">{t("verification.resend.success")}</div>}
      {resendError && (
        <div className="status-panel status-panel--error">
          {resendError.message ?? t(resendError.key, resendError.values)}
        </div>
      )}
    </>
  );
}

export default VerifyEmailForm;
