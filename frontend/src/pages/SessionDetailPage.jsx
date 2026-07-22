// Session detail page with summary, events, and participants.
import { useCallback, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";
import ConfirmDialog from "../components/ConfirmDialog";
import SessionDetailHeader from "../components/SessionDetailHeader";
import SessionEventsTab from "../components/SessionEventsTab";
import SessionStatsPanel from "../components/SessionStatsPanel";
import SessionSummaryTab from "../components/SessionSummaryTab";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { extractUserIdFromLink } from "../data/helpers/users";
import { clearJoinState, getStoredJoinState, saveJoinState } from "../data/sessionJoinState";
import PrivateSessionAccessModal from "../components/PrivateSessionAccessModal";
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

function extractCreatorId(creator) {
  return extractUserIdFromLink(creator);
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
  const { logout, currentUserEmail, currentUserId, isAuthenticated } = useAuth();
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
  const [pendingRequestsAcknowledged, setPendingRequestsAcknowledged] = useState(false);

  const shouldAutoOpenPendingRequests = Boolean(
    isSessionOwner
    && item?.private
    && pendingParticipantsState.status === "success"
    && pendingRequestsCount > 0
    && !pendingRequestsAcknowledged
  );
  const displayedActiveTab = shouldAutoOpenPendingRequests ? "summary" : activeTab;
  const displayedPendingRequestsOpen = shouldAutoOpenPendingRequests || isPendingRequestsOpen;

  function handleTabChange(tab) {
    setPendingRequestsAcknowledged(true);
    setActiveTab(tab);
  }

  function handleTogglePendingRequests() {
    setPendingRequestsAcknowledged(true);
    setIsPendingRequestsOpen((current) => shouldAutoOpenPendingRequests ? false : !current);
  }

  function closeAccessRequestModal() {
    setAccessRequestFeedback(null);
    navigate(APP_ROUTES.sessions, { replace: true });
  }

  async function handleRequestAccess() {
    if (!isAuthenticated) {
      navigate(APP_ROUTES.login, { state: { from: currentPath } });
      return;
    }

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
    if (!isAuthenticated) {
      navigate(APP_ROUTES.login, { state: { from: currentPath } });
      return;
    }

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
          <SessionDetailHeader
            session={item}
            sportTheme={sportTheme}
            isOwner={isSessionOwner}
            joinStatus={joinFeedback}
            isJoining={joinSessionMutation.isPending}
            isLeaving={removeParticipantMutation.isPending}
            canLeave={Boolean(
              currentUserId
              && [PARTICIPATION_STATUS.accepted, PARTICIPATION_STATUS.pending].includes(joinFeedback)
            )}
            activeTab={displayedActiveTab}
            pendingRequestsCount={pendingRequestsCount}
            onJoin={handleJoinSession}
            onLeave={handleOpenLeaveConfirm}
            onTabChange={handleTabChange}
            t={t}
          />

          {displayedActiveTab === "events" ? (
            <SessionEventsTab
              state={eventsState}
              subTab={eventsSubTab}
              setSubTab={setEventsSubTab}
              setPage={setEventsPage}
              isOwner={isSessionOwner}
              onCreate={handleOpenCreateEvent}
              t={t}
            />
          ) : null}

          {displayedActiveTab === "summary" ? (
            <SessionSummaryTab
              session={item}
              owner={{ isOwner: isSessionOwner, id: creatorId, mail: creatorMail }}
              currentPath={currentPath}
              participants={{
                state: participantsState,
                items: participantCards,
                currentUserId,
                isEditing: isEditingParticipants,
                isRemoving: removeParticipantMutation.isPending,
              }}
              invite={{
                isOpen: isInviteFormOpen,
                isSubmitting: inviteToSessionMutation.isPending,
                onToggle: () => setIsInviteFormOpen((current) => !current),
                onSubmit: handleInviteParticipant,
              }}
              sidebar={{
                imageId: summaryImageId,
                sportTheme,
                totalMatches,
                occupationRatio,
                isDeleting: deleteSessionMutation.isPending,
                joinFeedback: joinSuccessFeedback,
              }}
              requests={{
                state: pendingParticipantsState,
                isOpen: displayedPendingRequestsOpen,
                isSubmitting: handleParticipationMutation.isPending,
                onToggle: handleTogglePendingRequests,
                onResolve: handleResolveParticipation,
              }}
              actions={{
                update: handleUpdateSession,
                toggleParticipantEditing: () => setIsEditingParticipants((current) => !current),
                removeParticipant: handleOpenRemoveParticipantConfirm,
                deleteSession: handleOpenDeleteConfirm,
              }}
              t={t}
            />
          ) : null}

          {displayedActiveTab === "stats" ? <SessionStatsPanel state={sessionStatsState} t={t} /> : null}
          <CreateEventModal
            sessionId={item.id}
            sport={item.sport}
            isOpen={isCreateEventOpen}
            onClose={() => setIsCreateEventOpen(false)}
            onCreated={handleEventCreated}
          />

          <ConfirmDialog
            isOpen={isDeleteConfirmOpen}
            modalRef={deleteModalRef}
            title={t("sessionDelete.action")}
            description={t("sessionDelete.confirm")}
            confirmLabel={t("sessionDelete.accept")}
            cancelLabel={t("sessionDelete.cancel")}
            onConfirm={handleConfirmDeleteSession}
            onCancel={handleCancelDelete}
            isPending={deleteSessionMutation.isPending}
          />
          <ConfirmDialog
            isOpen={Boolean(participantToRemove)}
            modalRef={removeParticipantModalRef}
            title={t("sessionParticipantRemove.confirmTitle")}
            description={t("sessionParticipantRemove.confirm")}
            confirmLabel={removeParticipantMutation.isPending
              ? t("sessionParticipantRemove.loading")
              : t("sessionParticipantRemove.accept")}
            cancelLabel={t("sessionParticipantRemove.cancelConfirm")}
            onConfirm={handleConfirmRemoveParticipant}
            onCancel={handleCancelRemoveParticipant}
            isPending={removeParticipantMutation.isPending}
          />
          <ConfirmDialog
            isOpen={isLeaveConfirmOpen}
            modalRef={leaveModalRef}
            title={joinFeedback === PARTICIPATION_STATUS.pending
              ? t("sessionParticipantRemove.cancelConfirmTitle")
              : t("sessionParticipantRemove.leaveConfirmTitle")}
            description={joinFeedback === PARTICIPATION_STATUS.pending
              ? t("sessionParticipantRemove.cancelConfirmDescription")
              : t("sessionParticipantRemove.leaveConfirmDescription")}
            confirmLabel={removeParticipantMutation.isPending
              ? t("sessionParticipantRemove.loading")
              : t("sessionParticipantRemove.accept")}
            cancelLabel={t("sessionParticipantRemove.cancelConfirm")}
            onConfirm={handleConfirmLeave}
            onCancel={handleCancelLeave}
            isPending={removeParticipantMutation.isPending}
          />
        </>
      ) : null}
    </section>
  );
}

export default SessionDetailPage;
