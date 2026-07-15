// Renders accepted participants for a session detail view.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { buildInitials, extractUserIdFromLink } from "../data/helpers/users";

function ParticipantsList({
  participants,
  currentUserId = null,
  canManageParticipants = false,
  isSubmitting = false,
  onRemove = null,
}) {
  const { t } = useTranslation();
  const location = useLocation();
  const from = `${location.pathname}${location.search}`;

  return (
    <div className="participants-list">
      {participants.map((participant) => {
        const detailUserId = participant.userId ?? extractUserIdFromLink(participant.links?.user);

        return (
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
            <div className="inline-meta">
              <span className="tag">{participant.joinType ? t(`status.${participant.joinType}`, { defaultValue: participant.joinType }) : t("participants.noStatus")}</span>
              {detailUserId ? (
                <Link className="button-secondary button-link participant-card__detail-link" to={APP_ROUTES.userDetail(detailUserId)} state={{ from }}>
                  {t("users.card.viewDetail")}
                </Link>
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
        );
      })}
    </div>
  );
}

export default ParticipantsList;
