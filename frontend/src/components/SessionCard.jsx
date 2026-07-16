import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import RawImage from "./RawImage";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { getStoredJoinState } from "../data/sessionJoinState";
import logoUrl from "../assets/branding/logo.png";

function SessionCard({ session, isJoinedInScope }) {
  const { t } = useTranslation();
  const location = useLocation();

  const joinState = getStoredJoinState(session.id);
  const isJoined = isJoinedInScope || joinState === "ACCEPTED";
  const isPending = !isJoined && joinState === "PENDING";

  const sportLabel = session.sport
    ? t(`legacy.session.create.form.sport.${session.sport.toLowerCase()}`, { defaultValue: session.sport })
    : "";

  return (
    <Link
      className="session-card-legacy"
      to={APP_ROUTES.sessionDetail(session.id)}
      state={{ from: `${location.pathname}${location.search}` }}
      id={`session-card-${session.id}`}
    >
      <div className="uk-card-media-top">
        <RawImage
          imageId={extractPositiveIntegerFromLink(session.links?.image)}
          alt={session.groupName}
          fallback={<img src={logoUrl} alt={session.groupName} />}
        />
      </div>

      <div className="uk-card-header">
        <h3 className="uk-card-title">
          {session.groupName || t("session.card.unnamed")}
          {sportLabel && <span>{sportLabel}</span>}
          {session.private && (
            <span style={{ marginLeft: "6px" }} title={t("session.card.private")}>🔒</span>
          )}
        </h3>
        <span className="uk-badge">
          {session.currentPlayers ?? 0}/{session.maxPlayers ?? "-"} <span style={{ marginLeft: "4px" }}>👥</span>
        </span>
      </div>

      <div className="uk-card-body uk-padding-small">
        <div className="session-info">
          <p className="description-text">
            {session.description 
              ? (session.description.length > 60 
                 ? session.description.substring(0, 60) + "..." 
                 : session.description)
              : t("session.card.noDescription")}
          </p>

          <p className="location-text">
            <span className="location-icon">📍</span>
            {session.location 
              ? (session.location.length > 30 
                 ? session.location.substring(0, 30) + "..." 
                 : session.location)
              : t("session.card.noLocation")}
          </p>
        </div>
      </div>

      <div className="session-card-footer">
        {isJoined ? (
          <div className="joined-indicator">
            <span>✓</span>
            <strong>{t("legacy.session.all.alreadyjoined")}</strong>
          </div>
        ) : isPending ? (
          <div className="joined-indicator" style={{ color: "#576ca8" }}>
            <span style={{ backgroundColor: "#e7edfb", color: "#576ca8" }}>✓</span>
            <strong>{t("legacy.session.all.requestpending")}</strong>
          </div>
        ) : (
          <div className="details-indicator">
            <strong>
              {t("legacy.session.all.details")} →
            </strong>
          </div>
        )}
      </div>
    </Link>
  );
}

export default SessionCard;
