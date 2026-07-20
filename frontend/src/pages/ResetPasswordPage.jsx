// Public page to complete a password reset with a token.
import { useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import ResetPasswordForm from "../components/ResetPasswordForm";
import SportsBackground from "../components/SportsBackground";
import { APP_ROUTES } from "../constants/routes";
import { useResetPasswordMutation } from "../hooks/useResetPasswordMutation";

function ResetPasswordPage() {
  const { t } = useTranslation();
  const { userId, requestId } = useParams();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const resetPasswordMutation = useResetPasswordMutation();
  const [submitError, setSubmitError] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");
  const initialToken = useMemo(() => requestId ?? searchParams.get("token") ?? "", [requestId, searchParams]);

  async function handleSubmit({ userId: submittedUserId, password, requestToken }) {
    setSubmitError(null);
    setSuccessMessage("");

    try {
      await resetPasswordMutation.mutateAsync({ userId: submittedUserId, password, requestToken });
      setSuccessMessage(t("passwordReset.success"));
      setTimeout(() => {
        navigate(APP_ROUTES.login, { replace: true });
      }, 1500);
    } catch (requestError) {
      setSubmitError(requestError?.key ? requestError : { key: "errors.passwordReset.network" });
    }
  }

  return (
    <section className="auth-page auth-page--sport">
      <SportsBackground />
      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("passwordReset.eyebrow")}</p>
          <h1 className="auth-card__title">{t("passwordReset.title")}</h1>
          <p className="muted">{t("passwordReset.description")}</p>
        </div>

        <ResetPasswordForm
          initialUserId={userId ?? ""}
          initialToken={initialToken}
          onSubmit={handleSubmit}
          isSubmitting={resetPasswordMutation.isPending}
          submitError={submitError}
          successMessage={successMessage}
        />

        <div className="auth-card__footer-links">
          <Link className="back-link" to={APP_ROUTES.login}>{t("passwordReset.back")}</Link>
        </div>
      </div>
    </section>
  );
}

export default ResetPasswordPage;
