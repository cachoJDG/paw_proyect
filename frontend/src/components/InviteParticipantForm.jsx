// Form for the session owner to invite a user by email.
import { useState } from "react";
import { useTranslation } from "react-i18next";

function InviteParticipantForm({ onSubmit, isSubmitting }) {
  const { t } = useTranslation();
  const [email, setEmail] = useState("");
  const [feedback, setFeedback] = useState(null);

  async function handleSubmit(event) {
    event.preventDefault();
    setFeedback(null);

    const trimmed = email.trim();
    if (!trimmed) return;

    try {
      await onSubmit(trimmed);
      setEmail("");
      setFeedback({ kind: "success", key: "sessionInvite.success" });
    } catch (submitError) {
      setFeedback({
        kind: "error",
        key: submitError?.key ?? "errors.sessionInvite.network",
        values: submitError?.values,
        message: submitError?.message,
      });
    }
  }

  return (
    <form className="filters-form" onSubmit={handleSubmit}>
      <label className="field">
        <span className="field__label">{t("sessionInvite.emailLabel")}</span>
        <input
          type="email"
          name="email"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          placeholder={t("sessionInvite.emailPlaceholder")}
          required
        />
      </label>

      <div className="actions filters-form__actions">
        <button className="button-primary" type="submit" disabled={isSubmitting || !email.trim()}>
          {isSubmitting ? t("sessionInvite.loading") : t("sessionInvite.action")}
        </button>
      </div>

      {feedback ? (
        <div className={`status-panel ${feedback.kind === "error" ? "status-panel--error" : ""}`.trim()}>
          {feedback.message ?? t(feedback.key, feedback.values)}
        </div>
      ) : null}
    </form>
  );
}

export default InviteParticipantForm;
