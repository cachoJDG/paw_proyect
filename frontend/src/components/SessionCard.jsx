import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import RawImage from "./RawImage";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import logoUrl from "../assets/branding/logo.png";

function SessionCard({ session, isJoinedInScope, isPendingInScope, invitationActions }) {
  const { t } = useTranslation();
  const location = useLocation();

  const isJoined = Boolean(isJoinedInScope);
  const isPending = !isJoined && Boolean(isPendingInScope);

  // Invitation actions live inside the card <Link>, so clicks must not navigate.
  function runInvitationAction(event, action) {
    event.preventDefault();
    event.stopPropagation();
    action();
  }

  const sportLabel = session.sport
    ? t(`legacy.session.create.form.sport.${session.sport.toLowerCase()}`, { defaultValue: session.sport })
    : "";

  // A pending request is not actionable from the card: rendering it as a plain
  // container (instead of a link) avoids offering a path back to the join flow.
  const CardTag = isPending ? "div" : Link;
  const cardProps = isPending
    ? { className: "session-card-legacy session-card-legacy--static" }
    : {
      className: "session-card-legacy",
      to: APP_ROUTES.sessionDetail(session.id),
      state: { from: `${location.pathname}${location.search}` },
    };

  return (
    <CardTag {...cardProps} id={`session-card-${session.id}`}>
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
        ) : invitationActions ? (
          <div
            className="actions session-card-invitation-actions"
            style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "0.5rem", width: "100%" }}
          >
            <button
              className="button-primary"
              type="button"
              style={{ minHeight: "36px", padding: "0.35rem 0.5rem", display: "flex", justifyContent: "center", alignItems: "center", gap: "0.35rem" }}
              disabled={invitationActions.isProcessing}
              aria-label={t("sessionRequests.accept")}
              onClick={(event) => runInvitationAction(event, invitationActions.onAccept)}
            >
              <span aria-hidden="true">✓</span> {t("sessionRequests.accept")}
            </button>
            <button
              className="button-secondary"
              type="button"
              style={{ minHeight: "36px", padding: "0.35rem 0.5rem", display: "flex", justifyContent: "center", alignItems: "center", gap: "0.35rem" }}
              disabled={invitationActions.isProcessing}
              aria-label={t("sessionRequests.reject")}
              onClick={(event) => runInvitationAction(event, invitationActions.onReject)}
            >
              <span aria-hidden="true">✕</span> {t("sessionRequests.reject")}
            </button>
          </div>
        ) : (
          <div className="details-indicator">
            <strong>
              {t("legacy.session.all.details")} →
            </strong>
          </div>
        )}
      </div>
    </CardTag>
  );
}

export default SessionCard;
