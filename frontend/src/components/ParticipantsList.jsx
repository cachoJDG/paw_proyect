// Renders accepted participants for a session detail view.
import { useTranslation } from "react-i18next";
import { buildInitials, extractUserIdFromLink } from "../data/helpers/users";

function ParticipantsList({
  participants,
  currentUserId = null,
  canManageParticipants = false,
  isSubmitting = false,
  onRemove = null,
  isEditing = false,
  creatorId = null,
}) {
  const { t } = useTranslation();

  return (
    <div className="participants-list">
      {participants.map((participant) => {
        const detailUserId = participant.userId ?? extractUserIdFromLink(participant.links?.user);
        const isCreator = detailUserId && creatorId && detailUserId === creatorId;

        return (
          <article key={participant.userId} className="participant-card">
            <div className="participant-card__identity">
              <span className="identity-avatar participant-card__avatar" aria-hidden="true">
                {buildInitials(participant.email)}
              </span>
              <div className="participant-card__main">
                <h4 className="participant-card__title" style={{ display: "flex", alignItems: "center", gap: "0.5rem", flexWrap: "wrap" }}>
                  {participant.email || t("participants.noEmail")}
                  {isCreator ? (
                    <span
                      style={{
                        backgroundColor: "var(--color-success)",
                        color: "#ffffff",
                        fontSize: "0.72rem",
                        fontWeight: "700",
                        padding: "0.2rem 0.45rem",
                        borderRadius: "4px",
                        textTransform: "uppercase",
                        letterSpacing: "0.02em"
                      }}
                    >
                      {t("session.detail.creator", "Creator").toUpperCase()}:
                    </span>
                  ) : null}
                </h4>
              </div>
            </div>

            {isEditing && canManageParticipants && detailUserId !== currentUserId && !isCreator && onRemove ? (
              <div className="inline-meta">
                <button
                  className="button-secondary"
                  type="button"
                  style={{ borderColor: "var(--color-danger)", color: "var(--color-danger)", padding: "0.4rem 0.8rem", minHeight: "auto" }}
                  disabled={isSubmitting}
                  onClick={() => onRemove(participant.userId)}
                >
                  {t("participants.remove")}
                </button>
              </div>
            ) : null}
          </article>
        );
      })}
    </div>
  );
}

export default ParticipantsList;
