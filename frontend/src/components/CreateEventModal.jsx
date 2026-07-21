// Modal component for creating an event.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import CreateEventForm from "./CreateEventForm";
import { useCreateEventMutation } from "../hooks/useCreateEventMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";

function CreateEventModal({ sessionId, sport, isOpen, onClose, onCreated }) {
  const { t } = useTranslation();
  const createEventMutation = useCreateEventMutation();
  const [submitError, setSubmitError] = useState(null);
  const modalRef = useModalDismiss(isOpen, onClose);

  if (!isOpen) return null;

  async function handleSubmit(payload) {
    setSubmitError(null);
    try {
      const createdEvent = await createEventMutation.mutateAsync(payload);
      onCreated?.(createdEvent);
      onClose();
    } catch (err) {
      setSubmitError(err?.key ? err : { key: "errors.events.network" });
    }
  }

  return (
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("eventCreate.title")}
    >
      <div className="app-modal__backdrop" onClick={onClose} />
      <div className="app-modal__card panel panel--padded">
        <div className="toolbar toolbar--between" style={{ marginBottom: "1rem" }}>
          <div>
            <h2 className="section-title">{t("eventCreate.title")}</h2>
            <p className="helper-text">{t("eventCreate.description")}</p>
          </div>
          <button className="button-secondary" type="button" onClick={onClose} disabled={createEventMutation.isPending}>
            ✕
          </button>
        </div>

        <CreateEventForm
          sessionId={sessionId}
          sport={sport}
          onSubmit={handleSubmit}
          onCancel={onClose}
          isSubmitting={createEventMutation.isPending}
          submitError={submitError}
          onChangeWhileError={() => setSubmitError(null)}
        />
      </div>
    </div>
  );
}

export default CreateEventModal;
