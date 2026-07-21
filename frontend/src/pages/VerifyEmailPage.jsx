import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import SportsBackground from "../components/SportsBackground";
import VerifyEmailForm from "../components/VerifyEmailForm";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { fetchUserByVerificationId, resendVerificationRequest } from "../data/usersApi";

function VerifyEmailPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { requestId } = useParams();
  const [searchParams] = useSearchParams();
  const { login, isAuthenticated } = useAuth();

  const [initialEmail, setInitialEmail] = useState(searchParams.get("email") ?? "");
  const [initialCode, setInitialCode] = useState(requestId ?? "");

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");

  const [isResending, setIsResending] = useState(false);
  const [resendError, setResendError] = useState(null);
  const [resendSuccess, setResendSuccess] = useState(false);

  // If already authenticated, redirect to home
  useEffect(() => {
    if (isAuthenticated && !isSubmitting) {
      navigate(APP_ROUTES.sessions, { replace: true });
    }
  }, [isAuthenticated, navigate, isSubmitting]);

  // Load user email if requestId is present in URL
  useEffect(() => {
    if (!requestId) return;
    setInitialCode(requestId);

    async function loadUserEmail() {
      try {
        const userResponse = await fetchUserByVerificationId({ requestId });
        if (userResponse.status === 200 && userResponse.item?.mail) {
          setInitialEmail(userResponse.item.mail);
        }
      } catch {
        // Handled upon manual submission
      }
    }

    loadUserEmail();
  }, [requestId]);

  // Manual form submission handler
  async function handleSubmit({ email, code }) {
    setIsSubmitting(true);
    setSubmitError(null);
    setSuccessMessage("");
    setResendSuccess(false);
    setResendError(null);

    try {
      const loginResult = await login(email, code);
      if (!loginResult.ok) {
        throw loginResult.error;
      }
      setSuccessMessage(t("verification.success"));
      setTimeout(() => {
        navigate(APP_ROUTES.sessions, { replace: true });
      }, 1500);
    } catch (errorVal) {
      setSubmitError(errorVal?.key ? errorVal : { key: "errors.auth.invalidCredentials" });
    } finally {
      setIsSubmitting(false);
    }
  }

  // Manual resend verification email handler
  async function handleResend(email) {
    setIsResending(true);
    setResendError(null);
    setResendSuccess(false);
    setSubmitError(null);
    setSuccessMessage("");

    try {
      const res = await resendVerificationRequest({ email });
      if (res.status !== 200 && res.status !== 204) {
        throw new Error(res.message);
      }
      setResendSuccess(true);
    } catch {
      setResendError({ key: "verification.resend.network" });
    } finally {
      setIsResending(false);
    }
  }

  return (
    <section className="auth-page auth-page--sport">
      <SportsBackground />
      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("verification.eyebrow")}</p>
          <h1 className="auth-card__title">{t("verification.title")}</h1>
          <p className="muted">{t("verification.description")}</p>
        </div>

        <VerifyEmailForm
          initialEmail={initialEmail}
          initialCode={initialCode}
          hasToken={Boolean(requestId)}
          onSubmit={handleSubmit}
          isSubmitting={isSubmitting}
          submitError={submitError}
          successMessage={successMessage}
          onResend={handleResend}
          isResending={isResending}
          resendError={resendError}
          resendSuccess={resendSuccess}
        />

        <div className="auth-card__footer-links">
          <Link className="back-link" to={APP_ROUTES.login}>
            {t("verification.back")}
          </Link>
        </div>
      </div>
    </section>
  );
}

export default VerifyEmailPage;
