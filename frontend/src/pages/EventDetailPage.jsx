// Event stats page with team detail.
import { useCallback, useEffect, useMemo } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";
import EventStatsTeamList from "../components/EventStatsTeamList";
import TeamAssignmentPanel from "../components/TeamAssignmentPanel";
import { APP_ROUTES } from "../constants/routes";
import { getSportTheme } from "../constants/sportTheme";
import { useAuth } from "../hooks/useAuth";
import { useEventDetailQuery } from "../hooks/useEventDetailQuery";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { useJoinEventMutation } from "../hooks/useJoinEventMutation";
import { useEventSummaryQuery } from "../hooks/useEventSummaryQuery";
import EventStatsUploadForm from "../components/EventStatsUploadForm";
import { extractUserIdFromLink } from "../data/helpers/users";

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
  const { currentUserId, currentUserEmail, logout } = useAuth();

  const backTo = location.state?.from ?? APP_ROUTES.events;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.eventDetail(eventId) } });
  }, [eventId, logout, navigate]);

  const summaryQuery = useEventSummaryQuery({
    eventId,
    onUnauthorized: handleUnauthorized,
  });

  const eventSummary = summaryQuery.item ?? location.state?.eventSummary ?? findCachedEventSummary(queryClient, eventId);

  const joinEventMutation = useJoinEventMutation();

  const sessionQuery = useSessionDetailQuery({
    sessionId: eventSummary?.sessionId,
    enabled: Boolean(eventSummary?.sessionId),
  });

  const canManageTeams = sessionQuery?.item && currentUserId
    ? extractUserIdFromLink(sessionQuery.item.creator) === currentUserId
    : true;

  const { status, item, error } = useEventDetailQuery({
    eventId,
    onUnauthorized: handleUnauthorized,
  });
  const sportTheme = getSportTheme(item?.sport ?? eventSummary?.sport);

  const isAlreadyJoined = useMemo(() => {
    if (!item) return false;
    const allPlayers = [...(item.team1 || []), ...(item.team2 || []), ...(item.unassigned || [])];
    return allPlayers.some((p) => {
      const pUid = extractUserIdFromLink(p.user);
      return (pUid && pUid === currentUserId) || (p.email && currentUserEmail && p.email === currentUserEmail);
    });
  }, [item, currentUserId, currentUserEmail]);

  const isFull = useMemo(() => {
    if (!eventSummary) return false;
    const joined = eventSummary.participantsJoined ?? 0;
    const limit = eventSummary.participantsLimit;
    return Boolean(limit && joined >= limit);
  }, [eventSummary]);

  async function handleJoinEvent() {
    if (!currentUserId) return;
    try {
      await joinEventMutation.mutateAsync({ eventId: Number(eventId), userId: currentUserId });
    } catch (err) {
      alert(err?.message ?? t(err?.key ?? "errors.eventJoin.network", err?.values));
    }
  }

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
      {status === "error" ? <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div> : null}
      {status === "not_found" ? <div className="status-panel">{error.message ?? t(error.key, error.values)}</div> : null}

      {(status === "success" || status === "empty") ? (
        <>
          <div className={`panel panel--padded detail-hero detail-hero--feature detail-hero--sport ${sportTheme.modifier}`}>
            <span className="detail-hero__glyph" aria-hidden="true">{sportTheme.glyph}</span>
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{eventId}</span>
                <span className="tag tag--accent">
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

              {status === "empty" ? (
                <div className="status-panel">{t("event.detail.empty")}</div>
              ) : null}
            </section>

            <section className="panel panel--padded detail-section-card">
              <h3 className="section-title">{t("event.detail.accessTitle")}</h3>
              <p className="helper-text">{t("event.detail.accessDescription")}</p>

              <div className="detail-access-panel" style={{ marginTop: "1rem" }}>
                {isAlreadyJoined ? (
                  <div className="status-panel">{t("eventJoin.joined")}</div>
                ) : isFull ? (
                  <div className="status-panel">{t("eventJoin.full")}</div>
                ) : (
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleJoinEvent}
                    disabled={joinEventMutation.isPending || !currentUserId}
                  >
                    {joinEventMutation.isPending ? t("eventJoin.loading") : t("eventJoin.action")}
                  </button>
                )}
              </div>
            </section>
          </div>

          <TeamAssignmentPanel
            eventId={eventId}
            eventDetailItem={item}
            canManageTeams={canManageTeams}
            onUnauthorized={handleUnauthorized}
          />

          {canManageTeams && !eventSummary?.hasStatistics ? (
            <EventStatsUploadForm
              eventId={eventId}
              eventDetailItem={item}
              sport={item?.sport ?? eventSummary?.sport}
              hasFinished={eventSummary?.hasFinished}
            />
          ) : null}

          {status === "success" && item ? (
            <div className="event-teams-grid detail-grid--teams">
              <EventStatsTeamList title={t("event.detail.team1")} items={item.team1} />
              <EventStatsTeamList title={t("event.detail.team2")} items={item.team2} />
              {item.unassigned.length > 0 ? (
                <EventStatsTeamList title={t("event.detail.unassigned")} items={item.unassigned} className="event-teams-grid__full-width" />
              ) : null}
            </div>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

export default EventDetailPage;
