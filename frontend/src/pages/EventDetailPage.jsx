// Event stats page with join action and team detail.
import { useCallback, useEffect, useMemo } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";
import EventJoinButton from "../components/EventJoinButton";
import EventStatsTeamList from "../components/EventStatsTeamList";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useEventDetailQuery } from "../hooks/useEventDetailQuery";

function findCachedEventSummary(queryClient, eventId) {
  const normalizedEventId = Number(eventId);
  if (!Number.isInteger(normalizedEventId)) {
    return null;
  }

  const matches = queryClient.getQueriesData({ queryKey: ["events"] });
  for (const [, data] of matches) {
    const match = data?.items?.find((item) => item.id === normalizedEventId);
    if (match) {
      return match;
    }
  }

  return null;
}

function EventDetailPage() {
  const { t } = useTranslation();
  const { eventId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const queryClient = useQueryClient();
  const { logout } = useAuth();

  const backTo = location.state?.from ?? APP_ROUTES.events;
  const eventSummary = useMemo(
    () => location.state?.eventSummary ?? findCachedEventSummary(queryClient, eventId),
    [eventId, location.state, queryClient],
  );
  const isFull = eventSummary?.participantsJoined !== null
    && eventSummary?.participantsLimit !== null
    && eventSummary.participantsJoined >= eventSummary.participantsLimit;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.eventDetail(eventId) } });
  }, [eventId, logout, navigate]);

  const { status, item, error } = useEventDetailQuery({
    eventId,
    onUnauthorized: handleUnauthorized,
  });

  useEffect(() => {
    if (status === "forbidden") {
      navigate(APP_ROUTES.events, {
        replace: true,
        state: { accessDenied: true },
      });
    }
  }, [navigate, status]);

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <div className="page__eyebrow">
            <Link className="back-link" to={backTo}>
              {t("event.detail.back")}
            </Link>
          </div>
          <h1 className="page__title">{t("event.detail.title")}</h1>
          <p className="page__description">{t("event.detail.description")}</p>
        </div>
      </div>

      {status === "loading" ? <div className="status-panel">{t("event.detail.loading")}</div> : null}
      {status === "error" ? <div className="status-panel status-panel--error">{t(error.key, error.values)}</div> : null}
      {status === "not_found" ? <div className="status-panel">{t(error.key, error.values)}</div> : null}

      {(status === "success" || status === "empty") ? (
        <>
          <div className="panel panel--padded detail-hero detail-hero--feature">
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{eventId}</span>
                <span className="tag">
                  {(item?.sport || eventSummary?.sport)
                    ? t(`sports.${item?.sport || eventSummary?.sport}`, {
                      defaultValue: item?.sport || eventSummary?.sport,
                    })
                    : t("sports.unknown")}
                </span>
              </div>
              <h2 className="detail-title">{t("event.detail.heroTitle", { id: eventId })}</h2>
              <p className="detail-description">
                {eventSummary?.date || t("event.card.notAvailable")}
                {eventSummary?.time ? `, ${eventSummary.time}` : ""}
                {eventSummary?.location ? ` · ${eventSummary.location}` : ""}
              </p>
            </div>

            <div className="detail-actions">
              <span className="tag">
                {eventSummary?.participantsJoined ?? 0} / {eventSummary?.participantsLimit ?? "-"}
              </span>
              <span className="tag">{eventSummary?.score?.summary || t("event.card.noScore")}</span>
            </div>
          </div>

          <div className="detail-grid detail-grid--feature">
            <section className="panel panel--padded detail-section-card">
              <h3 className="section-title">{t("event.detail.summary")}</h3>
              <div className="detail-stats-grid">
                <div className="stat">
                  <span className="stat__label">{t("event.detail.date")}</span>
                  <span className="stat__value">{eventSummary?.date || t("event.card.notAvailable")}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("event.detail.time")}</span>
                  <span className="stat__value">{eventSummary?.time || t("event.card.notAvailable")}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("event.detail.location")}</span>
                  <span className="stat__value">{eventSummary?.location || t("event.card.notAvailable")}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">{t("event.detail.participants")}</span>
                  <span className="stat__value">
                    {eventSummary?.participantsJoined ?? 0} / {eventSummary?.participantsLimit ?? "-"}
                  </span>
                </div>
              </div>
            </section>

            <section className="panel panel--padded detail-section-card">
              <h3 className="section-title">{t("event.detail.accessTitle")}</h3>
              <p className="helper-text">{t("event.detail.accessDescription")}</p>

              <div className="detail-access-panel">
                <EventJoinButton
                  eventId={eventId}
                  fallbackRoute={APP_ROUTES.eventDetail(eventId)}
                  isFull={isFull}
                />

                {status === "empty" ? (
                  <div className="status-panel">{t("event.detail.empty")}</div>
                ) : null}
              </div>
            </section>
          </div>

          {status === "success" && item ? (
            <div className="event-teams-grid detail-grid--teams">
              <EventStatsTeamList title={t("event.detail.team1")} items={item.team1} />
              <EventStatsTeamList title={t("event.detail.team2")} items={item.team2} />
            </div>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

export default EventDetailPage;
