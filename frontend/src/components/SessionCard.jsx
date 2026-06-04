// Shows a compact session summary card.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import SessionJoinButton from "./SessionJoinButton";

function formatPrivacy(isPrivate, t) {
  return isPrivate ? t("session.visibility.private") : t("session.visibility.public");
}

function SessionCard({ session }) {
  const { t } = useTranslation();
  const location = useLocation();

  return (
    <article className="session-card">
      <div className="session-card__header">
        <div>
          <h2 className="session-card__title">{session.groupName || t("session.card.unnamed")}</h2>
          <p className="session-card__description">{session.description || t("session.card.noDescription")}</p>
        </div>
        <span className="tag">{session.sport ? t(`sports.${session.sport}`, { defaultValue: session.sport }) : t("session.card.noSport")}</span>
      </div>

      <div className="session-card__meta">
        <div className="stat">
          <span className="stat__label">{t("session.card.location")}</span>
          <span className="stat__value">{session.location || t("session.card.noLocation")}</span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("session.card.players")}</span>
          <span className="stat__value">
            {session.currentPlayers ?? 0} / {session.maxPlayers ?? "-"}
          </span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("session.card.visibility")}</span>
          <span className="stat__value">{formatPrivacy(session.private, t)}</span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("session.card.id")}</span>
          <span className="stat__value">#{session.id}</span>
        </div>
      </div>

      <div className="actions">
        <SessionJoinButton sessionId={session.id} isPrivate={session.private} />
        <Link
          className="button-secondary button-link"
          to={APP_ROUTES.sessionDetail(session.id)}
          state={{ from: `${location.pathname}${location.search}` }}
        >
          {t("session.card.detail")}
        </Link>
      </div>
    </article>
  );
}

export default SessionCard;
