// Global header action to create a session without leaving the current screen.
import { useState, useEffect } from "react";
import { createPortal } from "react-dom";
import { useTranslation } from "react-i18next";
import { useNavigate, useLocation } from "react-router-dom";
import CreateSessionForm from "./CreateSessionForm";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useCreateSessionMutation } from "../hooks/useCreateSessionMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";

function CreateSessionQuickAction() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const { isAuthenticated, logout } = useAuth();
  const createSessionMutation = useCreateSessionMutation();
  const [isOpen, setIsOpen] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [showFloating, setShowFloating] = useState(false);

  useEffect(() => {
    const handleScroll = () => {
      if (window.scrollY > 80) {
        setShowFloating(true);
      } else {
        setShowFloating(false);
      }
    };
    handleScroll();
    window.addEventListener("scroll", handleScroll);
    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  // `handleClose` is hoisted; the hook must run before the early returns below.
  const modalRef = useModalDismiss(isOpen, handleClose);

  const isSessionsPage = location.pathname === APP_ROUTES.sessions || location.pathname === "/";

  if (!isAuthenticated || !isSessionsPage) {
    return null;
  }

  async function handleSubmit(payload) {
    setSubmitError(null);

    try {
      const createdSession = await createSessionMutation.mutateAsync(payload);
      setIsOpen(false);
      navigate(APP_ROUTES.sessionDetail(createdSession.id), {
        replace: true,
        state: { from: APP_ROUTES.sessions },
      });
    } catch (error) {
      if (error?.key === "errors.auth.sessionExpired") {
        logout();
        navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessions } });
        return;
      }

      setSubmitError(error?.key ? error : { key: "errors.sessionCreate.network" });
    }
  }

  function handleClose() {
    setSubmitError(null);
    setIsOpen(false);
  }

  const modal = isOpen ? createPortal(
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("sessionCreate.title")}
    >
      <div className="app-modal__backdrop" onClick={handleClose} aria-hidden="true"></div>

      <div className="app-modal__card panel panel--padded create-session-panel">
        <div className="toolbar">
          <div>
            <h2 className="section-title">{t("sessionCreate.title")}</h2>
            <p className="helper-text">{t("sessionCreate.description")}</p>
          </div>
        </div>

        <CreateSessionForm
          onSubmit={handleSubmit}
          onCancel={handleClose}
          isSubmitting={createSessionMutation.isPending}
          submitError={submitError}
          onChangeWhileError={() => setSubmitError(null)}
        />
      </div>
    </div>,
    document.body,
  ) : null;

  const floatingButton = createPortal(
    <button
      className={`floating-create-action${showFloating ? " floating-create-action--visible" : ""}`}
      type="button"
      onClick={() => setIsOpen(true)}
      aria-label={t("sessionCreate.title")}
    >
      <span className="floating-create-action__icon" aria-hidden="true">＋</span>
      <span className="floating-create-action__tooltip">{t("sessionCreate.title")}</span>
    </button>,
    document.body,
  );

  return (
    <>
      {floatingButton}

      {modal}
    </>
  );
}

export default CreateSessionQuickAction;
