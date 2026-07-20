// Login screen for the initial Basic Auth handshake.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import PasswordInput from "../components/PasswordInput";
import SportsBackground from "../components/SportsBackground";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";

function LoginPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const { isAuthenticated, login } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const redirectTo = location.state?.from ?? APP_ROUTES.sessions;

  if (isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!email.trim()) {
      setError({ key: "errors.auth.emailRequired" });
      return;
    }

    setIsSubmitting(true);
    setError("");

    try {
      const result = await login(email.trim(), password);
      if (!result.ok) {
        setError(result.error);
        return;
      }

      navigate(redirectTo, { replace: true });
    } catch {
      setError({ key: "errors.auth.network" });
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="auth-page auth-page--sport">
      <SportsBackground />
      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("login.eyebrow")}</p>
          <h1 className="auth-card__title">{t("login.title")}</h1>
          <p className="muted">
            {t("login.description")}
          </p>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="field__label">{t("login.email.label")}</span>
            <input
              type="email"
              autoComplete="username"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder={t("login.email.placeholder")}
            />
          </label>

          <label className="field">
            <span className="field__label">{t("login.password.label")}</span>
            <PasswordInput
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder={t("login.password.placeholder")}
            />
          </label>

          <div className="actions auth-form__actions">
            <button className="button-primary" type="submit" disabled={isSubmitting}>
              {isSubmitting ? t("login.submitting") : t("login.submit")}
            </button>
          </div>
        </form>

        {error ? (
          <div className="status-panel status-panel--error">
            <p>{error.message ?? t(error.key, error.values)}</p>
            {error.key === "errors.auth.unverifiedEmail" && (
              <div style={{ marginTop: "0.5rem" }}>
                <Link
                  className="auth-inline-link"
                  to={`${APP_ROUTES.verifyEmail}?email=${encodeURIComponent(email)}`}
                  style={{ textDecoration: "underline", fontWeight: "bold" }}
                >
                  {t("verification.title")}
                </Link>
              </div>
            )}
          </div>
        ) : null}

        <div className="auth-card__footer-links">
          <Link className="auth-inline-link" to={APP_ROUTES.forgotPassword}>
            {t("login.forgotPassword")}
          </Link>
          <span className="auth-footer-separator" aria-hidden="true"></span>
          <Link className="auth-inline-link" to={APP_ROUTES.register}>
            {t("login.register")}
          </Link>
        </div>
      </div>
    </section>
  );
}

export default LoginPage;
