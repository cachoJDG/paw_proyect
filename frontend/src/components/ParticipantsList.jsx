// Renders accepted participants for a session detail view.
import { useTranslation } from "react-i18next";

function ParticipantsList({
  participants,
  currentUserId = null,
  canManageParticipants = false,
  isSubmitting = false,
  onRemove = null,
}) {
  const { t } = useTranslation();

  return (
    <div className="participants-list">
      {participants.map((participant) => (
        <article key={participant.userId} className="participant-card">
          <div className="participant-card__main">
            <h4 className="participant-card__title">{participant.email || t("participants.noEmail")}</h4>
            <p className="participant-card__subtitle">{participant.userId}</p>
          </div>
          <div className="inline-meta">
            <span className="tag">{participant.joinType ? t(`status.${participant.joinType}`, { defaultValue: participant.joinType }) : t("participants.noStatus")}</span>
            {participant.links?.user ? (
              <a className="button-secondary button-link" href={participant.links.user} target="_blank" rel="noreferrer">
                {t("participants.viewUserApi")}
              </a>
            ) : null}
            {canManageParticipants && participant.userId !== currentUserId && onRemove ? (
              <button
                className="button-secondary"
                type="button"
                disabled={isSubmitting}
                onClick={() => onRemove(participant.userId)}
              >
                {t("participants.remove")}
              </button>
            ) : null}
          </div>
        </article>
      ))}
    </div>
  );
}

export default ParticipantsList;
