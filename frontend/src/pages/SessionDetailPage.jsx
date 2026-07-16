// Session detail page with summary and participants.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import RawImage from "../components/RawImage";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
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
import { useHandleSessionParticipationMutation } from "../hooks/useHandleSessionParticipationMutation";
import { useInviteToSessionMutation } from "../hooks/useInviteToSessionMutation";
import { useJoinSessionMutation } from "../hooks/useJoinSessionMutation";
import { useDeleteSessionMutation } from "../hooks/useDeleteSessionMutation";
import { useRemoveSessionParticipantMutation } from "../hooks/useRemoveSessionParticipantMutation";
import { useAuth } from "../hooks/useAuth";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { useSessionParticipantsQuery } from "../hooks/useSessionParticipantsQuery";
import { useUpdateSessionMutation } from "../hooks/useUpdateSessionMutation";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import { useSessionStatsQuery } from "../hooks/useSessionStatsQuery";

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
  const { logout, currentUserEmail, currentUserId } = useAuth();
  const handleParticipationMutation = useHandleSessionParticipationMutation();
  const inviteToSessionMutation = useInviteToSessionMutation();
  const joinSessionMutation = useJoinSessionMutation();
  const deleteSessionMutation = useDeleteSessionMutation();
  const removeParticipantMutation = useRemoveSessionParticipantMutation();
  const updateSessionMutation = useUpdateSessionMutation();

  const backTo = location.state?.from ?? APP_ROUTES.sessions;
  const currentPath = location.pathname + location.search;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessionDetail(sessionId) } });
  }, [logout, navigate, sessionId]);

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
    enabled: isSessionOwner,
    onUnauthorized: handleUnauthorized,
    requestErrorKey: "errors.sessionRequests.requestFailed",
    networkErrorKey: "errors.sessionRequests.network",
  });
  const joinFeedback = status === "success" && item
    ? resolveJoinState({ sessionId, item, participantsState, currentUserEmail })
    : null;

  const sessionStatsState = useSessionStatsQuery({
    sessionId,
    enabled: status === "success" && Boolean(item),
    onUnauthorized: handleUnauthorized,
  });

  const [accessRequestFeedback, setAccessRequestFeedback] = useState(null);
  const [isCreateEventOpen, setIsCreateEventOpen] = useState(false);
  const [joinSuccessFeedback, setJoinSuccessFeedback] = useState(null);
  const [isDeleteConfirmOpen, setIsDeleteConfirmOpen] = useState(false);
  const [participantToRemove, setParticipantToRemove] = useState(null);
  const [isLeaveConfirmOpen, setIsLeaveConfirmOpen] = useState(false);
  const [isInviteFormOpen, setIsInviteFormOpen] = useState(false);
  const [isPendingRequestsOpen, setIsPendingRequestsOpen] = useState(false);

  function closeAccessRequestModal() {
    setAccessRequestFeedback(null);
    navigate(APP_ROUTES.sessions, { replace: true });
  }

  async function handleRequestAccess() {
    setAccessRequestFeedback(null);

    try {
      const participation = await joinSessionMutation.mutateAsync(sessionId);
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
      const participation = await joinSessionMutation.mutateAsync(sessionId);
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
            <RawImage
              imageId={extractPositiveIntegerFromLink(item.links?.image)}
              alt={item.groupName}
              className="market-card__cover-image"
              fallback={<span className="detail-hero__glyph" aria-hidden="true">{sportTheme.glyph}</span>}
            />
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{item.id}</span>
                <span className="tag tag--accent">{item.sport ? t(`sports.${item.sport}`, { defaultValue: item.sport }) : t("session.card.noSport")}</span>
                <span className="tag">{formatPrivacy(item.private, t)}</span>
              </div>
              <h2 className="detail-title">{item.groupName || t("session.card.unnamed")}</h2>
              <p className="detail-description">{item.description || t("session.card.noDescription")}</p>
            </div>

            <div className="detail-actions">
              <span className="tag">{item.currentPlayers ?? 0} / {item.maxPlayers ?? "-"}</span>
            </div>
          </div>

          <div className="detail-grid detail-grid--feature">
            <section className="panel panel--padded detail-section-card">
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
                <div className="stat session-detail-creator-stat">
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
            </section>

            <section className="panel panel--padded detail-section-card session-create-card">
              <div>
                <h3 className="section-title">{t("eventCreate.title")}</h3>
                <p className="helper-text">{t("eventCreate.sectionDescription")}</p>
              </div>
              <div className="actions session-create-card__actions">
                <Link className="button-secondary button-link session-create-card__events-link" to={`${APP_ROUTES.events}?sessionId=${item.id}`} state={{ from: backTo }}>
                  {t("session.detail.viewEvents")}
                </Link>
                {isSessionOwner ? (
                  <button className="button-primary" type="button" onClick={() => setIsCreateEventOpen(true)}>
                    + {t("eventCreate.open")}
                  </button>
                ) : null}
              </div>
            </section>
          </div>

          <section className="panel panel--padded detail-section-card session-manage-card">
            <div>
              <h3 className="section-title">{isSessionOwner ? t("sessionManage.title") : t("sessionAccess.title")}</h3>
              <p className="helper-text">{isSessionOwner ? t("sessionManage.description") : t("sessionAccess.description")}</p>
            </div>

            <div className="detail-access-panel session-manage-card__actions">
              {!isSessionOwner ? (
                <>
                  <button className="button-primary" type="button" onClick={handleJoinSession} disabled={joinSessionMutation.isPending || joinFeedback === PARTICIPATION_STATUS.accepted || joinFeedback === PARTICIPATION_STATUS.pending}>
                    {joinSessionMutation.isPending
                      ? t("sessionJoin.loading")
                      : joinFeedback === PARTICIPATION_STATUS.accepted
                        ? t("sessionJoin.joined")
                        : joinFeedback === PARTICIPATION_STATUS.pending
                          ? t("sessionJoin.pending")
                          : getJoinButtonLabel(item.private, t)}
                  </button>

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

                  {joinSuccessFeedback === PARTICIPATION_STATUS.accepted ? (
                    <div className="status-panel">{t("sessionJoin.successAccepted")}</div>
                  ) : null}

                  {joinSuccessFeedback === PARTICIPATION_STATUS.pending ? (
                    <div className="status-panel">{t("sessionJoin.successPending")}</div>
                  ) : null}
                </>
              ) : (
                <button className="button-secondary" type="button" onClick={handleOpenDeleteConfirm} disabled={deleteSessionMutation.isPending}>
                  {deleteSessionMutation.isPending ? t("sessionDelete.loading") : t("sessionDelete.action")}
                </button>
              )}
            </div>
          </section>

          {isSessionOwner ? (
            <UpdateSessionPanel key={`${item.id}-${item.description}-${item.groupName}-${item.location}-${item.maxPlayers}`} session={item} onSubmit={handleUpdateSession} />
          ) : null}

          {isSessionOwner ? (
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

          {sessionStatsState.status === "success" && sessionStatsState.item && sessionStatsState.item.stats && sessionStatsState.item.stats.length > 0 ? (
            <section className="panel panel--padded detail-section-card">
              <div className="toolbar toolbar--start">
                <div>
                  <h3 className="section-title">{t("session.detail.stats.title")}</h3>
                  <p className="helper-text">{t("session.detail.stats.description")}</p>
                </div>
              </div>
              <div style={{ overflowX: "auto" }}>
                <table className="stats-table" style={{ width: "100%", borderCollapse: "collapse", marginTop: "1rem" }}>
                  <thead>
                    <tr style={{ borderBottom: "2px solid rgba(87, 108, 168, 0.18)", textAlign: "left" }}>
                      <th style={{ padding: "0.75rem 0.5rem" }}>{t("session.detail.stats.player")}</th>
                      {sessionStatsState.item.sports === "FOOTBALL" ? (
                        <>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.goals")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.assists")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.yellowCards")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.redCards")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.minutesPlayed")}</th>
                        </>
                      ) : (
                        <>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.aces")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.doubleFaults")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.gamesWon")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.gamesLost")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.setsWon")}</th>
                          <th style={{ padding: "0.75rem 0.5rem" }}>{t("users.detail.stats.setsLost")}</th>
                        </>
                      )}
                    </tr>
                  </thead>
                  <tbody>
                    {sessionStatsState.item.stats.map((statEntry, index) => (
                      <tr key={index} style={{ borderBottom: "1px solid rgba(87, 108, 168, 0.08)" }}>
                        <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.userMail}</td>
                        {sessionStatsState.item.sports === "FOOTBALL" ? (
                          <>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.goals ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.assists ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.yellowCards ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.redCards ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.minutesPlayed ?? 0}</td>
                          </>
                        ) : (
                          <>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.aces ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.doubleFaults ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.gamesWon ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.gamesLost ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.setsWon ?? 0}</td>
                            <td style={{ padding: "0.75rem 0.5rem" }}>{statEntry.stats?.setsLost ?? 0}</td>
                          </>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          ) : null}

          <section className="panel panel--padded detail-section-card">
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
              <div className="status-panel status-panel--error">{participantsState.error.message ?? t(participantsState.error.key, participantsState.error.values)}</div>
            ) : null}

            {participantsState.status === "empty" ? (
              <div className="status-panel">{t("session.detail.participants.empty")}</div>
            ) : null}

            {participantsState.status === "success" ? (
              <ParticipantsList
                participants={participantsState.items}
                currentUserId={currentUserId}
                canManageParticipants={isSessionOwner}
                isSubmitting={removeParticipantMutation.isPending}
                onRemove={handleOpenRemoveParticipantConfirm}
              />
            ) : null}
          </section>

          <CreateEventModal
            sessionId={item.id}
            sport={item.sport}
            isOpen={isCreateEventOpen}
            onClose={() => setIsCreateEventOpen(false)}
            onCreated={() => navigate(`${APP_ROUTES.events}?sessionId=${item.id}`)}
          />

          {isDeleteConfirmOpen ? (
            <div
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
