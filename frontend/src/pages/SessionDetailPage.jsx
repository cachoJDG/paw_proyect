// Session detail page with summary, events, and participants.
import { useCallback, useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";
import EventCard from "../components/EventCard";
import RawImage from "../components/RawImage";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { extractPositiveIntegerFromLink, getPositiveIntegerQueryParamFromUrl } from "../data/helpers/links";
import { extractUserIdFromLink } from "../data/helpers/users";
import { clearJoinState, getStoredJoinState, saveJoinState } from "../data/sessionJoinState";
import PendingParticipantsList from "../components/PendingParticipantsList";
import ParticipantsList from "../components/ParticipantsList";
import InviteParticipantForm from "../components/InviteParticipantForm";
import PrivateSessionAccessModal from "../components/PrivateSessionAccessModal";
import UpdateSessionPanel from "../components/UpdateSessionPanel";
import CreateEventModal from "../components/CreateEventModal";
import { APP_ROUTES } from "../constants/routes";
import { getSportTheme } from "../constants/sportTheme";
import { DEFAULT_EVENT_PAGE_SIZE } from "../data/eventSearch";
import { useHandleSessionParticipationMutation } from "../hooks/useHandleSessionParticipationMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";
import { useInviteToSessionMutation } from "../hooks/useInviteToSessionMutation";
import { useJoinSessionMutation } from "../hooks/useJoinSessionMutation";
import { useDeleteSessionMutation } from "../hooks/useDeleteSessionMutation";
import { useRemoveSessionParticipantMutation } from "../hooks/useRemoveSessionParticipantMutation";
import { useAuth } from "../hooks/useAuth";
import { useEventsQuery } from "../hooks/useEventsQuery";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { useSessionParticipantsQuery } from "../hooks/useSessionParticipantsQuery";
import { useUpdateSessionMutation } from "../hooks/useUpdateSessionMutation";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import { useSessionStatsQuery } from "../hooks/useSessionStatsQuery";

function SessionStatsTable({ sports, statsList, t }) {
  const isFootball = sports?.toUpperCase() === "FOOTBALL";
  const formatWinRate = (value) => {
    const parsed = Number(value);
    return Number.isFinite(parsed) ? `${parsed.toFixed(1)}%` : "-";
  };
  const sortedStatsList = [...statsList].sort((first, second) => {
    const winsDiff = Number(second.stats?.wins ?? 0) - Number(first.stats?.wins ?? 0);
    if (winsDiff !== 0) return winsDiff;
    return Number(second.stats?.winRate ?? 0) - Number(first.stats?.winRate ?? 0);
  });

  return (
    <div style={{ overflowX: "auto", marginTop: "1rem" }}>
      <table className="uk-table uk-table-striped" style={{ width: "100%", borderCollapse: "collapse" }}>
        <thead>
          <tr style={{ borderBottom: "2px solid var(--color-border-strong)", textAlign: "left" }}>
            <th style={{ padding: "12px 8px" }}>{t("stats.participant")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.wins")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.losses")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.winRate")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.totalMatches")}</th>
            {isFootball ? (
              <>
                <th style={{ padding: "12px 8px" }}>{t("stats.goals")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.assists")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.minutesPlayed")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.yellowCards")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.redCards")}</th>
              </>
            ) : (
              <>
                <th style={{ padding: "12px 8px" }}>{t("stats.setsWon")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.setsLost")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.gamesWon")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.gamesLost")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.aces")}</th>
                <th style={{ padding: "12px 8px" }}>{t("stats.doubleFaults")}</th>
              </>
            )}
          </tr>
        </thead>
        <tbody>
          {sortedStatsList.map((row, idx) => (
            <tr key={idx} style={{ borderBottom: "1px solid var(--color-border)" }}>
              <td style={{ padding: "12px 8px", fontWeight: "600", color: "var(--color-text-strong)" }}>
                {row.userMail}
              </td>
              <td style={{ padding: "12px 8px", fontWeight: "700", color: "var(--color-text-strong)" }}>
                {row.stats?.wins ?? 0}
              </td>
              <td style={{ padding: "12px 8px" }}>{row.stats?.losses ?? 0}</td>
              <td style={{ padding: "12px 8px" }}>{formatWinRate(row.stats?.winRate)}</td>
              <td style={{ padding: "12px 8px" }}>{row.stats?.totalMatches ?? 0}</td>
              {isFootball ? (
                <>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.goals ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.assists ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.minutesPlayed ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.yellowCards ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.redCards ?? 0}</td>
                </>
              ) : (
                <>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.setsWon ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.setsLost ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.gamesWon ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.gamesLost ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.aces ?? 0}</td>
                  <td style={{ padding: "12px 8px" }}>{row.stats?.doubleFaults ?? 0}</td>
                </>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function formatPrivacy(isPrivate, t) {
  return isPrivate ? t("session.visibility.private") : t("session.visibility.public");
}

function extractCreatorId(creator) {
  return extractUserIdFromLink(creator);
}

function getJoinButtonLabel(isPrivate, t) {
  return isPrivate ? t("sessionJoin.requestAction") : t("sessionJoin.joinAction");
}

function resolveJoinState({ sessionId, item, participantsState, currentUserEmail }) {
  const storedJoinState = getStoredJoinState(sessionId);

  if (currentUserEmail && ["success", "empty"].includes(participantsState.status)) {
    const isAcceptedParticipant = participantsState.status === "success"
      ? participantsState.items.some((participant) => participant.email === currentUserEmail)
      : false;

    if (isAcceptedParticipant) return PARTICIPATION_STATUS.accepted;
  }

  if (storedJoinState === PARTICIPATION_STATUS.pending) {
    return PARTICIPATION_STATUS.pending;
  }

  if (
    storedJoinState === PARTICIPATION_STATUS.accepted
    && !["success", "empty"].includes(participantsState.status)
  ) {
    return PARTICIPATION_STATUS.accepted;
  }

  if (item.currentPlayers >= item.maxPlayers) {
    return null;
  }

  return null;
}

function SessionDetailPage() {
  const { t } = useTranslation();
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const queryClient = useQueryClient();
  const { logout, currentUserEmail, currentUserId } = useAuth();
  const handleParticipationMutation = useHandleSessionParticipationMutation();
  const inviteToSessionMutation = useInviteToSessionMutation();
  const joinSessionMutation = useJoinSessionMutation();
  const deleteSessionMutation = useDeleteSessionMutation();
  const removeParticipantMutation = useRemoveSessionParticipantMutation();
  const updateSessionMutation = useUpdateSessionMutation();
  const [activeTab, setActiveTab] = useState("events");

  const backTo = location.state?.from ?? APP_ROUTES.sessions;
  const currentPath = location.pathname + location.search;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessionDetail(sessionId) } });
  }, [logout, navigate, sessionId]);

  const sessionStatsState = useSessionStatsQuery({
    sessionId,
    enabled: activeTab === "stats",
    onUnauthorized: handleUnauthorized,
  });

  const { status, item, error } = useSessionDetailQuery({
    sessionId,
    onUnauthorized: handleUnauthorized,
  });
  const creatorId = status === "success" && item ? extractCreatorId(item.creator) : null;
  const creatorState = useUserDetailQuery({
    userId: creatorId,
    enabled: Boolean(creatorId),
    onUnauthorized: handleUnauthorized,
  });
  const creatorMail = creatorState.status === "success" ? creatorState.item?.mail : null;
  const sportTheme = getSportTheme(item?.sport);
  const isSessionOwner = status === "success" && item
    ? creatorId === currentUserId
    : false;
  const participantsState = useSessionParticipantsQuery({
    sessionId,
    onUnauthorized: handleUnauthorized,
  });
  const pendingParticipantsState = useSessionParticipantsQuery({
    sessionId,
    status: PARTICIPATION_STATUS.pending,
    enabled: Boolean(isSessionOwner && item?.private),
    onUnauthorized: handleUnauthorized,
    requestErrorKey: "errors.sessionRequests.requestFailed",
    networkErrorKey: "errors.sessionRequests.network",
  });
  const pendingRequestsCount = isSessionOwner && item?.private && pendingParticipantsState.status === "success"
    ? pendingParticipantsState.items.length
    : 0;
  const joinFeedback = status === "success" && item
    ? resolveJoinState({ sessionId, item, participantsState, currentUserEmail })
    : null;
  const [eventsSubTab, setEventsSubTab] = useState("upcoming");
  const [eventsPage, setEventsPage] = useState(1);
  const lastCreateEventViewRef = useRef({ activeTab: "events", eventsSubTab: "upcoming", eventsPage: 1 });
  const pendingRequestsAutoOpenedSessionRef = useRef(null);

  const getLocalDateString = () => {
    const d = new Date();
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  };

  const todayStr = getLocalDateString();

  const eventsState = useEventsQuery({
    page: eventsPage,
    filters: {
      sessionId: sessionId ?? "",
      joinedBy: "",
      pageSize: DEFAULT_EVENT_PAGE_SIZE,
      startDate: eventsSubTab === "upcoming" ? todayStr : "",
      endDate: "",
      finished: eventsSubTab === "upcoming" ? false : true,
    },
    onUnauthorized: handleUnauthorized,
  });

  const totalEventsState = useEventsQuery({
    page: 1,
    filters: {
      sessionId: sessionId ?? "",
      joinedBy: "",
      pageSize: 1,
      startDate: "",
      endDate: "",
    },
    onUnauthorized: handleUnauthorized,
  });

  const summaryImageId = item ? extractPositiveIntegerFromLink(item.links?.image) : null;
  const totalMatches = totalEventsState.status === "success" ? totalEventsState.totalCount : null;
  const occupationRatio = item?.maxPlayers ? Math.min((item.currentPlayers ?? 0) / item.maxPlayers, 1) : 0;
  const sportLabel = item?.sport
    ? t(`sports.${item.sport}`, { defaultValue: item.sport })
    : t("session.card.noSport");
  const participantCards = participantsState.status === "success" ? participantsState.items : [];

  const [accessRequestFeedback, setAccessRequestFeedback] = useState(null);
  const [isCreateEventOpen, setIsCreateEventOpen] = useState(false);
  const [joinSuccessFeedback, setJoinSuccessFeedback] = useState(null);
  const [isDeleteConfirmOpen, setIsDeleteConfirmOpen] = useState(false);
  const [participantToRemove, setParticipantToRemove] = useState(null);
  const [isLeaveConfirmOpen, setIsLeaveConfirmOpen] = useState(false);
  const [isInviteFormOpen, setIsInviteFormOpen] = useState(false);
  const [isPendingRequestsOpen, setIsPendingRequestsOpen] = useState(false);
  const [isEditingParticipants, setIsEditingParticipants] = useState(false);

  useEffect(() => {
    if (!isSessionOwner || !item?.private || pendingParticipantsState.status !== "success") {
      return;
    }

    if (pendingRequestsCount === 0) {
      if (pendingRequestsAutoOpenedSessionRef.current === sessionId) {
        pendingRequestsAutoOpenedSessionRef.current = null;
      }
      return;
    }

    if (pendingRequestsAutoOpenedSessionRef.current === sessionId) {
      return;
    }

    pendingRequestsAutoOpenedSessionRef.current = sessionId;
    setActiveTab("summary");
    setIsPendingRequestsOpen(true);
  }, [isSessionOwner, item?.private, pendingParticipantsState.status, pendingRequestsCount, sessionId]);

  function closeAccessRequestModal() {
    setAccessRequestFeedback(null);
    navigate(APP_ROUTES.sessions, { replace: true });
  }

  async function handleRequestAccess() {
    setAccessRequestFeedback(null);

    try {
      const participation = await joinSessionMutation.mutateAsync({ sessionId, email: currentUserEmail });
      if (participation?.joinType) {
        saveJoinState(sessionId, participation.joinType);
      }
      setAccessRequestFeedback({ kind: "success" });
    } catch (joinError) {
      if (joinError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      if (joinError?.key === "errors.sessionJoin.conflict") {
        saveJoinState(sessionId, PARTICIPATION_STATUS.pending);
        setAccessRequestFeedback({ kind: "success" });
        return;
      }

      setAccessRequestFeedback({
        kind: "error",
        key: joinError?.key ?? "errors.sessionJoin.network",
        values: joinError?.values,
        message: joinError?.message,
      });
    }
  }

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

  function handleOpenDeleteConfirm() {
    setIsDeleteConfirmOpen(true);
  }

  function handleCancelDelete() {
    setIsDeleteConfirmOpen(false);
  }

  function handleOpenRemoveParticipantConfirm(userId) {
    setParticipantToRemove(userId);
  }

  function handleCancelRemoveParticipant() {
    setParticipantToRemove(null);
  }

  function handleOpenLeaveConfirm() {
    if (!currentUserId) {
      return;
    }

    setIsLeaveConfirmOpen(true);
  }

  function handleCancelLeave() {
    setIsLeaveConfirmOpen(false);
  }

  const deleteModalRef = useModalDismiss(isDeleteConfirmOpen, handleCancelDelete);
  const removeParticipantModalRef = useModalDismiss(Boolean(participantToRemove), handleCancelRemoveParticipant);
  const leaveModalRef = useModalDismiss(isLeaveConfirmOpen, handleCancelLeave);

  function handleOpenCreateEvent() {
    lastCreateEventViewRef.current = { activeTab, eventsSubTab, eventsPage };
    setIsCreateEventOpen(true);
  }

  async function handleEventCreated() {
    const previousView = lastCreateEventViewRef.current;

    setIsCreateEventOpen(false);
    setActiveTab(previousView.activeTab);
    setEventsSubTab(previousView.eventsSubTab);
    setEventsPage(previousView.eventsPage);

    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ["events"] }),
      queryClient.invalidateQueries({ queryKey: ["session-detail", String(sessionId)] }),
    ]);

    navigate(APP_ROUTES.sessionDetail(sessionId), { replace: true, state: { from: backTo } });
  }

  async function handleConfirmDeleteSession() {
    setIsDeleteConfirmOpen(false);

    try {
      await deleteSessionMutation.mutateAsync(sessionId);
      navigate(APP_ROUTES.sessions, { replace: true });
    } catch (deleteError) {
      if (deleteError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      alert(deleteError?.message ?? t(deleteError?.key ?? "errors.sessionDelete.network", deleteError?.values));
    }
  }

  async function handleJoinSession() {
    setJoinSuccessFeedback(null);

    try {
      const participation = await joinSessionMutation.mutateAsync({ sessionId, email: currentUserEmail });
      if (participation?.joinType) {
        saveJoinState(sessionId, participation.joinType);
        setJoinSuccessFeedback(participation.joinType);
      }
    } catch (joinError) {
      if (joinError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      if (joinError?.key === "errors.sessionJoin.conflict") {
        const nextJoinState = item?.private ? PARTICIPATION_STATUS.pending : PARTICIPATION_STATUS.accepted;
        saveJoinState(
          sessionId,
          nextJoinState,
        );
        setJoinSuccessFeedback(nextJoinState);
        return;
      }

      alert(joinError?.message ?? t(joinError?.key ?? "errors.sessionJoin.network", joinError?.values));
    }
  }

  async function handleResolveParticipation(userId, nextStatus) {
    try {
      await handleParticipationMutation.mutateAsync({
        sessionId,
        userId,
        status: nextStatus,
      });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      alert(requestError?.message ?? t(requestError?.key ?? "errors.sessionRequests.network", requestError?.values));
    }
  }

  async function handleInviteParticipant(email) {
    try {
      await inviteToSessionMutation.mutateAsync({ sessionId, email });
    } catch (inviteError) {
      if (inviteError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      throw inviteError;
    }
  }

  async function handleRemoveParticipation(userId) {
    try {
      await removeParticipantMutation.mutateAsync({ sessionId, userId });

      if (userId === currentUserId) {
        clearJoinState(sessionId);
        setJoinSuccessFeedback(null);
      }
    } catch (removeError) {
      if (removeError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      alert(removeError?.message ?? t(removeError?.key ?? "errors.sessionParticipantRemove.network", removeError?.values));
    }
  }

  async function handleConfirmRemoveParticipant() {
    const userId = participantToRemove;
    setParticipantToRemove(null);

    if (!userId) {
      return;
    }

    await handleRemoveParticipation(userId);
  }

  async function handleConfirmLeave() {
    setIsLeaveConfirmOpen(false);
    await handleRemoveParticipation(currentUserId);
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

      {status === "error" ? <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div> : null}

      {status === "not_found" ? <div className="status-panel">{error.message ?? t(error.key, error.values)}</div> : null}

      {status === "forbidden" ? (
        <PrivateSessionAccessModal
          isPending={joinSessionMutation.isPending}
          feedback={accessRequestFeedback}
          onConfirm={handleRequestAccess}
          onCancel={closeAccessRequestModal}
        />
      ) : null}

      {status === "success" && item ? (
        <>
          <div className={`panel panel--padded detail-hero detail-hero--feature detail-hero--sport ${sportTheme.modifier}`}>
            <span className="detail-hero__glyph" aria-hidden="true">{sportTheme.glyph}</span>
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{item.id}</span>
                <span className="tag tag--accent">{item.sport ? t(`sports.${item.sport}`, { defaultValue: item.sport }) : t("session.card.noSport")}</span>
                <span className="tag">{formatPrivacy(item.private, t)}</span>
              </div>
              <h2 className="detail-title">{item.groupName || t("session.card.unnamed")}</h2>
              <p className="detail-description">{item.description || t("session.card.noDescription")}</p>
            </div>

            <div className="detail-actions" style={{ display: "flex", flexDirection: "column", gap: "10px", alignItems: "flex-end" }}>
              <span className="tag">{item.currentPlayers ?? 0} / {item.maxPlayers ?? "-"}</span>
              {!isSessionOwner ? (
                <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
                  {joinFeedback === PARTICIPATION_STATUS.pending ? (
                    <span className="tag">{t("sessionJoin.pending")}</span>
                  ) : (
                    <button className="button-primary" type="button" onClick={handleJoinSession} disabled={joinSessionMutation.isPending || joinFeedback === PARTICIPATION_STATUS.accepted}>
                      {joinSessionMutation.isPending
                        ? t("sessionJoin.loading")
                        : joinFeedback === PARTICIPATION_STATUS.accepted
                          ? t("sessionJoin.joined")
                          : getJoinButtonLabel(item.private, t)}
                    </button>
                  )}
                  {joinFeedback === PARTICIPATION_STATUS.accepted || joinFeedback === PARTICIPATION_STATUS.pending ? (
                    <button
                      className="button-secondary"
                      type="button"
                      onClick={handleOpenLeaveConfirm}
                      disabled={removeParticipantMutation.isPending || !currentUserId}
                    >
                      {removeParticipantMutation.isPending
                        ? t("sessionParticipantRemove.loading")
                        : joinFeedback === PARTICIPATION_STATUS.pending
                          ? t("sessionParticipantRemove.cancel")
                          : t("sessionParticipantRemove.leave")}
                    </button>
                  ) : null}
                </div>
              ) : null}
            </div>
          </div>

          <div className="panel panel--padded detail-section-card">
            <ul className="uk-tab uk-tab--spaced session-detail-tabs" role="tablist" aria-label={t("session.detail.tabs.ariaLabel")}>
              {[
                ["events", t("session.detail.tabs.events")],
                ["summary", t("session.detail.tabs.summary")],
                ["stats", t("legacy.profile.tabs.stats")],
              ].map(([tab, label]) => (
                <li key={tab} className={activeTab === tab ? "uk-active" : ""}>
                  <button
                    type="button"
                    role="tab"
                    aria-selected={activeTab === tab}
                    onClick={() => setActiveTab(tab)}
                  >
                    <span className="session-detail-tab-label">
                      {label}
                      {tab === "summary" && pendingRequestsCount > 0 ? (
                        <span className="session-detail-tab-badge">{pendingRequestsCount}</span>
                      ) : null}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          </div>
          {activeTab === "events" ? (
            <section className="panel panel--padded detail-section-card session-detail-events-tab">
              {isSessionOwner ? (
                <div className="toolbar session-events-create-toolbar">
                  <div>
                    <h3 className="section-title">{t("eventCreate.title")}</h3>
                    <p className="helper-text">{t("eventCreate.sectionDescription")}</p>
                  </div>
                  <button className="button-primary" type="button" onClick={handleOpenCreateEvent}>
                    + {t("eventCreate.open")}
                  </button>
                </div>
              ) : null}

              <div className="toolbar toolbar--start" style={{ marginBottom: "1rem" }}>
                <div>
                  <h3 className="section-title">{t("session.detail.events")}</h3>
                  <p className="helper-text">{t("session.detail.description")}</p>
                </div>
              </div>

              <ul className="uk-tab uk-tab--spaced" role="tablist" style={{ justifyContent: "flex-start", marginBottom: "1.5rem" }}>
                <li className={eventsSubTab === "upcoming" ? "uk-active" : ""}>
                  <button
                    type="button"
                    role="tab"
                    aria-selected={eventsSubTab === "upcoming"}
                    onClick={() => {
                      setEventsSubTab("upcoming");
                      setEventsPage(1);
                    }}
                  >
                    {t("events.subtabs.upcoming", "Upcoming")}
                  </button>
                </li>
                <li className={eventsSubTab === "past" ? "uk-active" : ""}>
                  <button
                    type="button"
                    role="tab"
                    aria-selected={eventsSubTab === "past"}
                    onClick={() => {
                      setEventsSubTab("past");
                      setEventsPage(1);
                    }}
                  >
                    {t("events.subtabs.past", "Past")}
                  </button>
                </li>
              </ul>

              {eventsState.status === "loading" ? (
                <div className="status-panel">{t("events.loading")}</div>
              ) : null}

              {eventsState.status === "error" ? (
                <div className="status-panel status-panel--error">{eventsState.error.message ?? t(eventsState.error.key, eventsState.error.values)}</div>
              ) : null}

              {eventsState.status === "empty" ? (
                <div className="status-panel">
                  {eventsSubTab === "upcoming"
                    ? t("events.empty.upcoming", "No upcoming events are scheduled for this group.")
                    : t("events.empty.past", "No past events found for this group.")}
                </div>
              ) : null}

              {eventsState.status === "success" ? (
                <>
                  <div className="sessions-grid">
                    {eventsState.items.map((event) => (
                      <EventCard key={event.id ?? event.links?.self} event={event} />
                    ))}
                  </div>

                  {eventsState.links && (eventsState.links.prev || eventsState.links.next) ? (
                    <div className="pager pager--spaced">
                      <div className="actions">
                        <button
                          className="button-secondary"
                          type="button"
                          onClick={() => {
                            const prevPage = getPositiveIntegerQueryParamFromUrl(eventsState.links.prev, "page");
                            if (prevPage) setEventsPage(prevPage);
                          }}
                          disabled={!eventsState.links.prev}
                        >
                          {t("events.pagination.prev")}
                        </button>
                        <button
                          className="button-secondary"
                          type="button"
                          onClick={() => {
                            const nextPage = getPositiveIntegerQueryParamFromUrl(eventsState.links.next, "page");
                            if (nextPage) setEventsPage(nextPage);
                          }}
                          disabled={!eventsState.links.next}
                        >
                          {t("events.pagination.next")}
                        </button>
                      </div>
                    </div>
                  ) : null}
                </>
              ) : null}
            </section>
          ) : null}

          {activeTab === "summary" ? (
            <>
              <div className="detail-summary-layout">
                <div className="detail-summary-main">
                  <section className="panel panel--padded detail-section-card">
                    <div className="toolbar">
                      <div>
                        <h3 className="section-title">{t("session.detail.groupDetails")}</h3>
                        <p className="helper-text">{item.description || t("session.card.noDescription")}</p>
                      </div>
                      {isSessionOwner ? (
                        <UpdateSessionPanel
                          key={`${item.id}-${item.description}-${item.groupName}-${item.location}-${item.maxPlayers}`}
                          session={item}
                          onSubmit={handleUpdateSession}
                          variant="button"
                        />
                      ) : null}
                    </div>

                    <div className="detail-stats-grid detail-summary-grid">
                      <div className="stat stat--lead">
                        <span className="stat__icon" aria-hidden="true">📍</span>
                        <div className="stat__body">
                          <span className="stat__label">{t("session.detail.location")}</span>
                          <span className="stat__value">{item.location || t("session.card.noLocation")}</span>
                        </div>
                      </div>
                      <div className="stat stat--lead">
                        <span className="stat__icon" aria-hidden="true">📅</span>
                        <div className="stat__body">
                          <span className="stat__label">{t("session.detail.createdAt")}</span>
                          <span className="stat__value">{item.dateCreated || t("session.detail.notAvailable")}</span>
                        </div>
                      </div>
                      <div className="stat stat--lead">
                        <span className="stat__icon" aria-hidden="true">👥</span>
                        <div className="stat__body">
                          <span className="stat__label">{t("session.detail.players")}</span>
                          <span className="stat__value">{item.currentPlayers ?? 0} / {item.maxPlayers ?? "-"}</span>
                        </div>
                      </div>
                      <div className="stat stat--lead session-detail-creator-stat">
                        <span className="stat__icon" aria-hidden="true">👤</span>
                        <div className="stat__body">
                          <span className="stat__label">{t("session.detail.creator")}</span>
                          <span className="stat__value">
                            {creatorId && creatorMail ? (
                              <Link className="back-link" to={APP_ROUTES.userDetail(creatorId)} state={{ from: currentPath }}>{creatorMail}</Link>
                            ) : (
                              creatorMail || t("session.detail.notAvailable")
                            )}
                          </span>
                        </div>
                      </div>
                    </div>
                  </section>

                  <section className="panel panel--padded detail-section-card">
                    <div className="toolbar" style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                      <div>
                        <h3 className="section-title">{t("session.detail.participants.title")}</h3>
                        <p className="helper-text">{t("session.detail.participants.description")}</p>
                      </div>
                      {isSessionOwner ? (
                        <button
                          className="button-secondary"
                          type="button"
                          style={{
                            padding: "0.5rem",
                            minHeight: "auto",
                            display: "inline-flex",
                            alignItems: "center",
                            justifyContent: "center",
                            width: "36px",
                            height: "36px",
                            borderRadius: "8px",
                            fontSize: "1.1rem",
                            border: isEditingParticipants ? "1px solid var(--color-danger)" : "1px solid var(--color-border-strong)",
                            color: isEditingParticipants ? "var(--color-danger)" : "inherit"
                          }}
                          onClick={() => setIsEditingParticipants(!isEditingParticipants)}
                          aria-label="Toggle edit participants"
                        >
                          ✎
                        </button>
                      ) : null}
                    </div>

                    {participantsState.status === "loading" ? (
                      <div className="status-panel">{t("session.detail.participants.loading")}</div>
                    ) : null}

                    {participantsState.status === "error" ? (
                      <div className="status-panel status-panel--error">{participantsState.error.message ?? t(participantsState.error.key, participantsState.error.values)}</div>
                    ) : null}

                    {participantsState.status === "empty" ? (
                      <div className="status-panel">{t("session.detail.participants.empty")}</div>
                    ) : null}

                    {participantsState.status === "success" ? (
                      <ParticipantsList
                        participants={participantCards}
                        currentUserId={currentUserId}
                        canManageParticipants={isSessionOwner}
                        isSubmitting={removeParticipantMutation.isPending}
                        onRemove={handleOpenRemoveParticipantConfirm}
                        isEditing={isEditingParticipants}
                        creatorId={creatorId}
                      />
                    ) : null}
                  </section>

                  {isSessionOwner ? (
                    <section className="panel panel--padded detail-section-card">
                      <div className="toolbar session-invite-card__header">
                        <div>
                          <h3 className="section-title">{t("sessionInvite.title")}</h3>
                          <p className="helper-text">{t("sessionInvite.description")}</p>
                        </div>
                        <button
                          className="session-invite-toggle"
                          type="button"
                          aria-label={t(isInviteFormOpen ? "sessionInvite.collapse" : "sessionInvite.expand")}
                          aria-expanded={isInviteFormOpen}
                          onClick={() => setIsInviteFormOpen((current) => !current)}
                        >
                          <span aria-hidden="true">{isInviteFormOpen ? "▴" : "▾"}</span>
                        </button>
                      </div>
                      {isInviteFormOpen ? (
                        <InviteParticipantForm
                          onSubmit={handleInviteParticipant}
                          isSubmitting={inviteToSessionMutation.isPending}
                        />
                      ) : null}
                    </section>
                  ) : null}
                </div>

                <aside className="panel panel--padded detail-section-card detail-summary-sidebar">
                  <div className="detail-summary-cover">
                    <RawImage
                      imageId={summaryImageId}
                      alt={item.groupName}
                      className="detail-summary-cover-image"
                      fallback={(
                        <div className="detail-summary-cover-fallback" aria-hidden="true">
                          <span className="detail-summary-cover-glyph">{sportTheme.glyph}</span>
                        </div>
                      )}
                    />
                  </div>

                  <div className="detail-summary-identity">
                    <h3 className="detail-summary-title">{item.groupName || t("session.card.unnamed")}</h3>
                    <p className="detail-summary-creator">{creatorMail || t("session.detail.notAvailable")}</p>
                  </div>

                  <div className="detail-summary-metrics">
                    <div className="detail-summary-metric">
                      <span className="detail-summary-metric-label">{t("session.detail.totalMatches")}</span>
                      <span className="detail-summary-metric-value">{totalMatches ?? "-"}</span>
                    </div>
                    <div className="detail-summary-metric">
                      <span className="detail-summary-metric-label">{t("session.detail.playersInGroup")}</span>
                      <span className="detail-summary-metric-value">{item.currentPlayers ?? 0}</span>
                    </div>
                  </div>

                  <div className="detail-summary-occupation">
                    <div className="detail-summary-occupation-header">
                      <span className="detail-summary-occupation-label">{t("session.detail.occupation")}</span>
                      <span className="detail-summary-occupation-value">
                        {t("session.detail.playersCount", {
                          current: item.currentPlayers ?? 0,
                          max: item.maxPlayers ?? "-",
                        })}
                      </span>
                    </div>
                    <div className="detail-summary-occupation-bar" aria-hidden="true">
                      <span style={{ width: `${occupationRatio * 100}%` }}></span>
                    </div>
                  </div>



                  {isSessionOwner ? (
                    <button className="button-secondary detail-summary-delete" type="button" onClick={handleOpenDeleteConfirm} disabled={deleteSessionMutation.isPending}>
                      {deleteSessionMutation.isPending ? t("sessionDelete.loading") : t("sessionDelete.action")}
                    </button>
                  ) : null}

                  {joinSuccessFeedback === PARTICIPATION_STATUS.accepted ? (
                    <div className="status-panel">{t("sessionJoin.successAccepted")}</div>
                  ) : null}

                  {joinSuccessFeedback === PARTICIPATION_STATUS.pending ? (
                    <div className="status-panel">{t("sessionJoin.successPending")}</div>
                  ) : null}
                </aside>
              </div>


              {isSessionOwner && item.private ? (
                <section className="panel panel--padded detail-section-card">
                  <div className="toolbar session-invite-card__header">
                    <div>
                      <h3 className="section-title">{t("sessionRequests.title")}</h3>
                      <p className="helper-text">{t("sessionRequests.description")}</p>
                    </div>
                    <button
                      className="session-invite-toggle"
                      type="button"
                      aria-label={t(isPendingRequestsOpen ? "sessionRequests.collapse" : "sessionRequests.expand")}
                      aria-expanded={isPendingRequestsOpen}
                      onClick={() => setIsPendingRequestsOpen((current) => !current)}
                    >
                      <span aria-hidden="true">{isPendingRequestsOpen ? "▴" : "▾"}</span>
                    </button>
                  </div>

                  {isPendingRequestsOpen ? (
                    <>
                      {pendingParticipantsState.status === "loading" ? (
                        <div className="status-panel">{t("sessionRequests.loading")}</div>
                      ) : null}

                      {pendingParticipantsState.status === "error" ? (
                        <div className="status-panel status-panel--error">{pendingParticipantsState.error.message ?? t(pendingParticipantsState.error.key, pendingParticipantsState.error.values)}</div>
                      ) : null}

                      {pendingParticipantsState.status === "empty" ? (
                        <div className="status-panel">{t("sessionRequests.empty")}</div>
                      ) : null}

                      {pendingParticipantsState.status === "success" ? (
                        <PendingParticipantsList
                          participants={pendingParticipantsState.items}
                          onResolve={handleResolveParticipation}
                          isSubmitting={handleParticipationMutation.isPending}
                        />
                      ) : null}
                    </>
                  ) : null}
                </section>
              ) : null}

            </>
          ) : null}

          {activeTab === "stats" ? (
            <section className="panel panel--padded detail-section-card">
              <div className="toolbar toolbar--start">
                <div>
                  <h3 className="section-title">{t("legacy.profile.stats.title")}</h3>
                  <p className="helper-text">{t("session.detail.description")}</p>
                </div>
              </div>

              {sessionStatsState.status === "loading" ? (
                <div className="status-panel">{t("session.detail.participants.loading")}</div>
              ) : null}

              {sessionStatsState.status === "error" ? (
                <div className="status-panel status-panel--error">
                  {sessionStatsState.error.message ?? t(sessionStatsState.error.key, sessionStatsState.error.values)}
                </div>
              ) : null}

              {sessionStatsState.status === "empty" || !sessionStatsState.item || !sessionStatsState.item.stats || sessionStatsState.item.stats.length === 0 ? (
                <div className="status-panel">{t("stats.noStats")}</div>
              ) : null}

              {sessionStatsState.status === "success" && sessionStatsState.item && sessionStatsState.item.stats && sessionStatsState.item.stats.length > 0 ? (
                <SessionStatsTable
                  sports={sessionStatsState.item.sports}
                  statsList={sessionStatsState.item.stats}
                  t={t}
                />
              ) : null}
            </section>
          ) : null}

          <CreateEventModal
            sessionId={item.id}
            sport={item.sport}
            isOpen={isCreateEventOpen}
            onClose={() => setIsCreateEventOpen(false)}
            onCreated={handleEventCreated}
          />

          {isDeleteConfirmOpen ? (
            <div
              ref={deleteModalRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("sessionDelete.action")}
            >
              <div className="app-modal__backdrop" onClick={handleCancelDelete} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">{t("sessionDelete.action")}</h2>
                <p className="helper-text">{t("sessionDelete.confirm")}</p>

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button className="button-primary" type="button" onClick={handleConfirmDeleteSession}>
                    {t("sessionDelete.accept")}
                  </button>
                  <button className="button-secondary" type="button" onClick={handleCancelDelete}>
                    {t("sessionDelete.cancel")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}

          {participantToRemove ? (
            <div
              ref={removeParticipantModalRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("sessionParticipantRemove.confirmTitle")}
            >
              <div className="app-modal__backdrop" onClick={handleCancelRemoveParticipant} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">{t("sessionParticipantRemove.confirmTitle")}</h2>
                <p className="helper-text">{t("sessionParticipantRemove.confirm")}</p>

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleConfirmRemoveParticipant}
                    disabled={removeParticipantMutation.isPending}
                  >
                    {removeParticipantMutation.isPending
                      ? t("sessionParticipantRemove.loading")
                      : t("sessionParticipantRemove.accept")}
                  </button>
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={handleCancelRemoveParticipant}
                    disabled={removeParticipantMutation.isPending}
                  >
                    {t("sessionParticipantRemove.cancelConfirm")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}

          {isLeaveConfirmOpen ? (
            <div
              ref={leaveModalRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={joinFeedback === PARTICIPATION_STATUS.pending
                ? t("sessionParticipantRemove.cancelConfirmTitle")
                : t("sessionParticipantRemove.leaveConfirmTitle")}
            >
              <div className="app-modal__backdrop" onClick={handleCancelLeave} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">
                  {joinFeedback === PARTICIPATION_STATUS.pending
                    ? t("sessionParticipantRemove.cancelConfirmTitle")
                    : t("sessionParticipantRemove.leaveConfirmTitle")}
                </h2>
                <p className="helper-text">
                  {joinFeedback === PARTICIPATION_STATUS.pending
                    ? t("sessionParticipantRemove.cancelConfirmDescription")
                    : t("sessionParticipantRemove.leaveConfirmDescription")}
                </p>

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleConfirmLeave}
                    disabled={removeParticipantMutation.isPending}
                  >
                    {removeParticipantMutation.isPending
                      ? t("sessionParticipantRemove.loading")
                      : t("sessionParticipantRemove.accept")}
                  </button>
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={handleCancelLeave}
                    disabled={removeParticipantMutation.isPending}
                  >
                    {t("sessionParticipantRemove.cancelConfirm")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

export default SessionDetailPage;
