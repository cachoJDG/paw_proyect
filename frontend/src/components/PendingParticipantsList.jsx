// Shows pending join requests with moderation actions.
import { useTranslation } from "react-i18next";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { buildInitials } from "../data/helpers/users";

function PendingParticipantsList({ participants, onResolve, isSubmitting }) {
  const { t } = useTranslation();

  return (
    <div className="participants-list">
      {participants.map((participant) => (
        <article key={participant.userId} className="participant-card">
          <div className="participant-card__identity">
            <span className="identity-avatar participant-card__avatar" aria-hidden="true">
              {buildInitials(participant.email)}
            </span>
            <div className="participant-card__main">
              <h4 className="participant-card__title">{participant.email || t("participants.noEmail")}</h4>
              <p className="participant-card__subtitle">{participant.userId}</p>
            </div>
          </div>

          <div className="actions pending-actions">
            <button
              className="button-primary"
              type="button"
              disabled={isSubmitting}
              onClick={() => onResolve(participant.userId, PARTICIPATION_STATUS.accepted)}
            >
              {t("sessionRequests.accept")}
            </button>
            <button
              className="button-secondary"
              type="button"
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
