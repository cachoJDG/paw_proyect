// Public page to request a password reset.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import ForgotPasswordForm from "../components/ForgotPasswordForm";
import { APP_ROUTES } from "../constants/routes";
import { useForgotPasswordMutation } from "../hooks/useForgotPasswordMutation";

function ForgotPasswordPage() {
  const { t } = useTranslation();
  const forgotPasswordMutation = useForgotPasswordMutation();
  const [submitError, setSubmitError] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");

  async function handleSubmit(email) {
    setSubmitError(null);
    setSuccessMessage("");

    try {
      await forgotPasswordMutation.mutateAsync({ email });
      setSuccessMessage(t("passwordForgot.success"));
    } catch (requestError) {
      setSubmitError(requestError?.key ? requestError : { key: "errors.passwordForgot.network" });
    }
  }

  return (
    <section className="auth-page auth-page--sport">
      <div className="auth-orb auth-orb--a" aria-hidden="true">T</div>
      <div className="auth-orb auth-orb--d" aria-hidden="true">S</div>

      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("passwordForgot.eyebrow")}</p>
          <h1 className="auth-card__title">{t("passwordForgot.title")}</h1>
          <p className="muted">{t("passwordForgot.description")}</p>
        </div>

        <ForgotPasswordForm
          onSubmit={handleSubmit}
          isSubmitting={forgotPasswordMutation.isPending}
          submitError={submitError}
          successMessage={successMessage}
        />

        <div className="auth-card__footer-links">
          <Link className="back-link" to={APP_ROUTES.login}>{t("passwordForgot.back")}</Link>
        </div>
      </div>
    </section>
  );
}

export default ForgotPasswordPage;
