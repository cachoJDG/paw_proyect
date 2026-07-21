// Modal shown when a user opens a private session they have no access to yet.
import { createPortal } from "react-dom";
import { useTranslation } from "react-i18next";
import { useModalDismiss } from "../hooks/useModalDismiss";

function PrivateSessionAccessModal({ isPending, feedback, onConfirm, onCancel }) {
  const { t } = useTranslation();
  const modalRef = useModalDismiss(true, onCancel);

  const isSuccess = feedback?.kind === "success";
  const isError = feedback?.kind === "error";

  return createPortal(
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("sessionAccessRequest.title")}
    >
      <div className="app-modal__backdrop" onClick={onCancel} aria-hidden="true"></div>

      <div className="app-modal__card panel panel--padded">
        <h2 className="section-title">{t("sessionAccessRequest.title")}</h2>
        <p className="helper-text">
          {isSuccess
            ? t("sessionAccessRequest.success")
            : t("sessionAccessRequest.description")}
        </p>

        {isError ? (
          <div className="status-panel status-panel--error">
            {feedback.message ?? t(feedback.key, feedback.values)}
          </div>
        ) : null}

        <div className="actions filters-form__actions">
          {isSuccess ? (
            <button className="button-primary" type="button" onClick={onCancel}>
              {t("sessionAccessRequest.close")}
            </button>
          ) : (
            <>
              <button
                className="button-primary"
                type="button"
                onClick={onConfirm}
                disabled={isPending}
              >
                {isPending
                  ? t("sessionAccessRequest.sending")
                  : t("sessionAccessRequest.send")}
              </button>
              <button
                className="button-secondary"
                type="button"
                onClick={onCancel}
                disabled={isPending}
              >
                {t("sessionAccessRequest.cancel")}
              </button>
            </>
          )}
        </div>
      </div>
    </div>,
    document.body,
  );
}

export default PrivateSessionAccessModal;
