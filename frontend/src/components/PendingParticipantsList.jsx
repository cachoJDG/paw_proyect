// Shows pending join requests with moderation actions.
import { useTranslation } from "react-i18next";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { buildInitials } from "../data/helpers/users";

function PendingParticipantsList({ participants, onResolve, isSubmitting }) {
  const { t } = useTranslation();

  return (
    <div className="participants-list">
      {participants.map((participant) => (
        <article
          key={participant.userId}
          className="participant-card"
          style={{ flexDirection: "column", alignItems: "stretch", gap: "0.75rem" }}
        >
          <div className="participant-card__identity">
            <span className="identity-avatar participant-card__avatar" aria-hidden="true">
              {buildInitials(participant.email)}
            </span>
            <div className="participant-card__main">
              <h4 className="participant-card__title" style={{ wordBreak: "break-all" }}>
                {participant.email || t("participants.noEmail")}
              </h4>
            </div>
          </div>

          <div
            className="actions pending-actions"
            style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "0.5rem", width: "100%" }}
          >
            <button
              className="button-primary"
              type="button"
              style={{ minHeight: "36px", padding: "0.35rem 0.5rem", fontSize: "0.9rem", display: "flex", justifyContent: "center", alignItems: "center" }}
              disabled={isSubmitting}
              onClick={() => onResolve(participant.userId, PARTICIPATION_STATUS.accepted)}
            >
              {t("sessionRequests.accept")}
            </button>
            <button
              className="button-secondary"
              type="button"
              style={{ minHeight: "36px", padding: "0.35rem 0.5rem", fontSize: "0.9rem", display: "flex", justifyContent: "center", alignItems: "center" }}
              disabled={isSubmitting}
              onClick={() => onResolve(participant.userId, PARTICIPATION_STATUS.rejected)}
            >
              {t("sessionRequests.reject")}
            </button>
          </div>
        </article>
      ))}
    </div>
  );
}

export default PendingParticipantsList;
