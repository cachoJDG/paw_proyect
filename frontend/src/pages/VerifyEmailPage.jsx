import { useEffect, useState, useRef } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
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

  const [isAutoVerifying, setIsAutoVerifying] = useState(false);
  const [autoVerifySuccess, setAutoVerifySuccess] = useState(false);
  const [autoVerifyError, setAutoVerifyError] = useState(null);

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");

  const [isResending, setIsResending] = useState(false);
  const [resendError, setResendError] = useState(null);
  const [resendSuccess, setResendSuccess] = useState(false);

  const initialEmail = searchParams.get("email") ?? "";
  
  // Guard to prevent double execution in React StrictMode
  const hasTriggeredRef = useRef(false);

  // If already authenticated, redirect to home
  useEffect(() => {
    if (isAuthenticated && !isAutoVerifying && !isSubmitting) {
      navigate(APP_ROUTES.sessions, { replace: true });
    }
  }, [isAuthenticated, navigate, isAutoVerifying, isSubmitting]);

  // Automatic verification when requestId is present in the URL
  useEffect(() => {
    if (!requestId || hasTriggeredRef.current) return;
    hasTriggeredRef.current = true;

    async function triggerAutoVerification() {
      setIsAutoVerifying(true);
      setAutoVerifyError(null);
      setAutoVerifySuccess(false);

      try {
        // Step 1: Fetch user details/email associated with the verification ID
        const userResponse = await fetchUserByVerificationId({ requestId });
        
        if (userResponse.status !== 200 || !userResponse.item?.mail) {
          throw new Error(userResponse.message || "Invalid request ID");
        }

        const email = userResponse.item.mail;

        // Step 2: Authenticate using basic auth (email + UUID)
        const loginResult = await login(email, requestId);
        
        if (!loginResult.ok) {
          throw loginResult.error;
        }

        setAutoVerifySuccess(true);
        setTimeout(() => {
          navigate(APP_ROUTES.sessions, { replace: true });
        }, 2000);
      } catch (errorVal) {
        setAutoVerifyError(
          errorVal?.key ? errorVal : { key: "verification.auto.error" }
        );
      } finally {
        setIsAutoVerifying(false);
      }
    }

    triggerAutoVerification();
  }, [requestId, login, navigate]);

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
      <div className="panel panel--padded auth-card auth-card--featured">
        <div className="auth-card__header">
          <p className="auth-card__eyebrow">{t("verification.eyebrow")}</p>
          <h1 className="auth-card__title">{t("verification.title")}</h1>
          <p className="muted">{t("verification.description")}</p>
        </div>

        {isAutoVerifying ? (
          <div style={{ textAlign: "center", padding: "2rem 0" }}>
            <div className="spinner" style={{ margin: "0 auto 1rem auto" }}></div>
            <p>{t("verification.auto.verifying")}</p>
          </div>
        ) : autoVerifySuccess ? (
          <div className="status-panel status-panel--success" style={{ margin: "1.5rem 0" }}>
            {t("verification.auto.success")}
          </div>
        ) : (
          <>
            {autoVerifyError && (
              <div className="status-panel status-panel--error" style={{ marginBottom: "1.5rem" }}>
                {t(autoVerifyError.key, autoVerifyError.values)}
              </div>
            )}

            <VerifyEmailForm
              initialEmail={initialEmail}
              onSubmit={handleSubmit}
              isSubmitting={isSubmitting}
              submitError={submitError}
              successMessage={successMessage}
              onResend={handleResend}
              isResending={isResending}
              resendError={resendError}
              resendSuccess={resendSuccess}
            />
          </>
        )}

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
