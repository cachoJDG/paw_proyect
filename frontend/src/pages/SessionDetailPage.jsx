// Session detail page with summary and participants.
import { useCallback } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import ParticipantsList from "../components/ParticipantsList";
import UpdateSessionPanel from "../components/UpdateSessionPanel";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { useSessionParticipantsQuery } from "../hooks/useSessionParticipantsQuery";
import { useUpdateSessionMutation } from "../hooks/useUpdateSessionMutation";

function formatPrivacy(isPrivate, t) {
  return isPrivate ? t("session.visibility.private") : t("session.visibility.public");
}

function buildCreatorLabel(creator) {
  if (!creator) return null;

  try {
    const pathname = new URL(creator).pathname;
    const parts = pathname.split("/").filter(Boolean);
    return parts.at(-1) ?? creator;
  } catch {
    return creator;
  }
}

function SessionDetailPage() {
  const { t } = useTranslation();
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const { logout } = useAuth();
  const updateSessionMutation = useUpdateSessionMutation();

  const backTo = location.state?.from ?? APP_ROUTES.sessions;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessionDetail(sessionId) } });
  }, [logout, navigate, sessionId]);

  const { status, item, error } = useSessionDetailQuery({
    sessionId,
    onUnauthorized: handleUnauthorized,
  });
  const participantsState = useSessionParticipantsQuery({ sessionId });

  async function handleUpdateSession(payload) {
    try {
      await updateSessionMutation.mutateAsync({ sessionId, payload });
    } catch (updateError) {
      if (updateError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
      }

      throw updateError;
    }
  }

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <div className="page__eyebrow">
              <Link className="back-link" to={backTo}>
              {t("session.detail.back")}
            </Link>
          </div>
          <h1 className="page__title">{t("session.detail.title")}</h1>
          <p className="page__description">{t("session.detail.description")}</p>
        </div>
      </div>

      {status === "loading" ? <div className="status-panel">{t("session.detail.loading")}</div> : null}

      {status === "error" ? <div className="status-panel status-panel--error">{t(error.key, error.values)}</div> : null}

      {status === "not_found" ? <div className="status-panel">{t(error.key, error.values)}</div> : null}

      {status === "success" && item ? (
        <>
          <div className="panel panel--padded detail-hero">
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{item.id}</span>
                <span className="tag">{item.sport ? t(`sports.${item.sport}`, { defaultValue: item.sport }) : t("session.card.noSport")}</span>
                <span className="tag">{formatPrivacy(item.private, t)}</span>
              </div>
              <h2 className="detail-title">{item.groupName || t("session.card.unnamed")}</h2>
              <p className="detail-description">{item.description || t("session.card.noDescription")}</p>
            </div>

            <div className="detail-actions">
              {item.links?.participants ? (
                <a className="button-secondary button-link" href={item.links.participants} target="_blank" rel="noreferrer">
                  {t("session.detail.apiParticipants")}
                </a>
              ) : null}
              {item.links?.events ? (
                <a className="button-secondary button-link" href={item.links.events} target="_blank" rel="noreferrer">
                  {t("session.detail.apiEvents")}
                </a>
              ) : null}
            </div>
          </div>

          <UpdateSessionPanel key={`${item.id}-${item.description}-${item.groupName}-${item.location}-${item.maxPlayers}`} session={item} onSubmit={handleUpdateSession} />

          <div className="detail-grid">
            <section className="panel panel--padded">
              <h3 className="section-title">{t("session.detail.summary")}</h3>
              <div className="detail-stats-grid">
                <div className="stat">
                  <span className="stat__label">{t("session.detail.location")}</span>
                  <span className="stat__value">{item.location || t("session.card.noLocation")}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("session.detail.players")}</span>
                  <span className="stat__value">
                    {item.currentPlayers ?? 0} / {item.maxPlayers ?? "-"}
                  </span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("session.detail.createdAt")}</span>
                  <span className="stat__value">{item.dateCreated || t("session.detail.notAvailable")}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("session.detail.creator")}</span>
                  <span className="stat__value">{buildCreatorLabel(item.creator) || t("session.detail.notAvailable")}</span>
                </div>
              </div>
            </section>

            <section className="panel panel--padded">
              <h3 className="section-title">{t("session.detail.links")}</h3>
              <div className="api-links-list">
                {Object.entries(item.links ?? {}).map(([rel, href]) => (
                  <a key={rel} className="api-link-row" href={href} target="_blank" rel="noreferrer">
                    <span className="api-link-row__label">{rel}</span>
                    <span className="api-link-row__value">{href}</span>
                  </a>
                ))}
              </div>
            </section>
          </div>

          <section className="panel panel--padded">
            <div className="toolbar toolbar--start">
              <div>
                <h3 className="section-title">{t("session.detail.participants.title")}</h3>
                <p className="helper-text">
                  {t("session.detail.participants.description")}
                </p>
              </div>
            </div>

            {participantsState.status === "loading" ? (
              <div className="status-panel">{t("session.detail.participants.loading")}</div>
            ) : null}

            {participantsState.status === "error" ? (
              <div className="status-panel status-panel--error">{t(participantsState.error.key, participantsState.error.values)}</div>
            ) : null}

            {participantsState.status === "empty" ? (
              <div className="status-panel">{t("session.detail.participants.empty")}</div>
            ) : null}

            {participantsState.status === "success" ? (
              <ParticipantsList participants={participantsState.items} />
            ) : null}
          </section>
        </>
      ) : null}
    </section>
  );
}

export default SessionDetailPage;
