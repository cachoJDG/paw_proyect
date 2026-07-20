// Public page to register a new user.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, Navigate, useNavigate } from "react-router-dom";
import PasswordInput from "../components/PasswordInput";
import SportsBackground from "../components/SportsBackground";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useRegisterUserMutation } from "../hooks/useRegisterUserMutation";

function RegisterPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const registerMutation = useRegisterUserMutation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [error, setError] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");

  if (isAuthenticated) {
    return <Navigate to={APP_ROUTES.sessions} replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setSuccessMessage("");

    try {
      await registerMutation.mutateAsync({
        email: email.trim(),
        password,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
      });
      setSuccessMessage(t("register.success"));
      setTimeout(() => navigate(APP_ROUTES.login, { replace: true }), 1200);
    } catch (requestError) {
      setError(requestError?.key ? requestError : { key: "errors.register.network" });
    }
  }

  return (
    <section className="auth-page auth-page--sport">
      <SportsBackground />
      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("register.eyebrow")}</p>
          <h1 className="auth-card__title">{t("register.title")}</h1>
          <p className="muted">{t("register.description")}</p>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="field__label">{t("register.firstName.label")}</span>
            <input
              type="text"
              autoComplete="given-name"
              value={firstName}
              onChange={(event) => setFirstName(event.target.value)}
              placeholder={t("register.firstName.placeholder")}
              required
            />
          </label>

          <label className="field">
            <span className="field__label">{t("register.lastName.label")}</span>
            <input
              type="text"
              autoComplete="family-name"
              value={lastName}
              onChange={(event) => setLastName(event.target.value)}
              placeholder={t("register.lastName.placeholder")}
              required
            />
          </label>

          <label className="field">
            <span className="field__label">{t("register.email.label")}</span>
            <input
              type="email"
              autoComplete="username"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder={t("register.email.placeholder")}
              required
            />
          </label>

          <label className="field">
            <span className="field__label">{t("register.password.label")}</span>
            <PasswordInput
              autoComplete="new-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder={t("register.password.placeholder")}
              required
              minLength={6}
            />
          </label>

          <div className="actions auth-form__actions">
            <button className="button-primary" type="submit" disabled={registerMutation.isPending}>
              {registerMutation.isPending ? t("register.submitting") : t("register.submit")}
            </button>
          </div>
        </form>

        {error ? (
          <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
        ) : null}
        {successMessage ? (
          <div className="status-panel status-panel--success">{successMessage}</div>
        ) : null}

        <div className="auth-card__footer-links">
          <Link className="back-link" to={APP_ROUTES.login}>{t("register.back")}</Link>
        </div>
      </div>
    </section>
  );
}

export default RegisterPage;
