// Event stats page with team detail.
import { useCallback, useEffect, useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { useQueryClient } from "@tanstack/react-query";
import EventStatsTeamList from "../components/EventStatsTeamList";
import TeamAssignmentPanel from "../components/TeamAssignmentPanel";
import { APP_ROUTES } from "../constants/routes";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { getSportTheme } from "../constants/sportTheme";
import { useAuth } from "../hooks/useAuth";
import { useEventDetailQuery } from "../hooks/useEventDetailQuery";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { useJoinEventMutation } from "../hooks/useJoinEventMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";
import { useJoinSessionMutation } from "../hooks/useJoinSessionMutation";
import { useEventSummaryQuery } from "../hooks/useEventSummaryQuery";
import { useSessionParticipantsQuery } from "../hooks/useSessionParticipantsQuery";
import { useSessionStatsQuery } from "../hooks/useSessionStatsQuery";
import EventStatsUploadForm from "../components/EventStatsUploadForm";
import { extractUserIdFromLink } from "../data/helpers/users";
import { saveJoinState } from "../data/sessionJoinState";
import { useUpdateEventMutation } from "../hooks/useUpdateEventMutation";
import { useCancelEventMutation } from "../hooks/useCancelEventMutation";
import { useFinishEventMutation } from "../hooks/useFinishEventMutation";

function EventActionsMenu({ onEdit, onFinish, onCancel, canFinish }) {
  const [isOpen, setIsOpen] = useState(false);
  const { t } = useTranslation();

  return (
    <div style={{ position: "relative" }}>
      <button
        className="button-secondary"
        style={{
          width: "40px",
          height: "40px",
          borderRadius: "50%",
          padding: 0,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          fontSize: "1.5rem",
          lineHeight: 1,
        }}
        type="button"
        onClick={() => setIsOpen((prev) => !prev)}
        aria-label="Actions"
      >
        ⋮
      </button>

      {isOpen ? (
        <>
          <div
            style={{
              position: "fixed",
              inset: 0,
              zIndex: 99,
            }}
            onClick={() => setIsOpen(false)}
          />
          <ul
            className="panel"
            style={{
              position: "absolute",
              top: "45px",
              right: 0,
              width: "160px",
              margin: 0,
              padding: "8px 0",
              listStyle: "none",
              background: "#ffffff",
              border: "1px solid var(--color-border)",
              borderRadius: "10px",
              boxShadow: "0 6px 20px rgba(0,0,0,0.1)",
              zIndex: 100,
              textAlign: "left",
            }}
          >
            <li>
              <button
                type="button"
                onClick={() => {
                  setIsOpen(false);
                  onEdit();
                }}
                style={{
                  width: "100%",
                  border: "none",
                  background: "none",
                  padding: "10px 16px",
                  borderRadius: 0,
                  textAlign: "left",
                  color: "var(--color-text-strong)",
                  fontSize: "0.95rem",
                }}
                className="dropdown-item"
              >
                ✏️ {t("eventUpdate.action")}
              </button>
            </li>
            {canFinish ? (
              <li>
                <button
                  type="button"
                  onClick={() => {
                    setIsOpen(false);
                    onFinish();
                  }}
                  style={{
                    width: "100%",
                    border: "none",
                    background: "none",
                    padding: "10px 16px",
                    borderRadius: 0,
                    textAlign: "left",
                    color: "var(--color-text-strong)",
                    fontSize: "0.95rem",
                  }}
                  className="dropdown-item"
                >
                  ✅ {t("eventFinish.action")}
                </button>
              </li>
            ) : null}
            <li>
              <button
                type="button"
                onClick={() => {
                  setIsOpen(false);
                  onCancel();
                }}
                style={{
                  width: "100%",
                  border: "none",
                  background: "none",
                  padding: "10px 16px",
                  borderRadius: 0,
                  textAlign: "left",
                  color: "var(--color-danger, #e15252)",
                  fontSize: "0.95rem",
                }}
                className="dropdown-item"
              >
                🗑️ {t("eventCancel.action")}
              </button>
            </li>
          </ul>
        </>
      ) : null}
    </div>
  );
}

function EditEventModal({ eventSummary, isOpen, onClose, onSubmit, isSubmitting, submitError }) {
  const { t } = useTranslation();
  const modalRef = useModalDismiss(isOpen, onClose);

  const [values, setValues] = useState({
    scheduledAt: eventSummary?.scheduledAt ? eventSummary.scheduledAt.substring(0, 16) : "",
    location: eventSummary?.location ?? "",
    maxParticipants: String(eventSummary?.participantsLimit ?? 10),
  });
  const [fieldErrors, setFieldErrors] = useState({});

  function handleChange(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));

    if (fieldErrors[name]) {
      setFieldErrors((current) => {
        const next = { ...current };
        delete next[name];
        return next;
      });
    }
  }

  function handleSubmit(event) {
    event.preventDefault();
    const errors = {};
    if (!values.scheduledAt) {
      errors.scheduledAt = "errors.eventCreate.scheduledAtRequired";
    }
    if (!values.location.trim()) {
      errors.location = "errors.eventCreate.locationRequired";
    }
    if (!values.maxParticipants) {
      errors.maxParticipants = "errors.eventCreate.maxParticipantsRequired";
    } else if (Number(values.maxParticipants) < 2) {
      errors.maxParticipants = "errors.eventCreate.maxParticipantsMin";
    }

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    onSubmit({
      location: values.location.trim(),
      scheduledAt: values.scheduledAt,
      maxParticipants: Number(values.maxParticipants),
    });
  }

  if (!isOpen) return null;

  return (
    <div
      ref={modalRef}
      tabIndex={-1}
      className="app-modal"
      role="dialog"
      aria-modal="true"
      aria-label={t("eventUpdate.title")}
    >
      <div className="app-modal__backdrop" onClick={onClose} aria-hidden="true" />
      <div className="app-modal__card panel panel--padded" style={{ maxWidth: "500px", width: "90%", zIndex: 1000 }}>
        <h2 className="section-title">{t("eventUpdate.title")}</h2>
        <p className="helper-text">{t("eventUpdate.description")}</p>

        <form onSubmit={handleSubmit} style={{ marginTop: "1.5rem" }}>
          <div className="create-session-form__grid" style={{ display: "grid", gap: "1rem", marginBottom: "1.5rem" }}>
            <label className="field">
              <span className="field__label">{t("eventCreate.scheduledAt.label")}</span>
              <input
                type="datetime-local"
                name="scheduledAt"
                value={values.scheduledAt}
                onChange={handleChange}
              />
              {fieldErrors.scheduledAt ? <span className="form-error-text">{t(fieldErrors.scheduledAt)}</span> : null}
            </label>

            <label className="field">
              <span className="field__label">{t("eventCreate.maxParticipants.label")}</span>
              <input
                type="number"
                name="maxParticipants"
                min="2"
                max="100"
                value={values.maxParticipants}
                onChange={handleChange}
              />
              {fieldErrors.maxParticipants ? <span className="form-error-text">{t(fieldErrors.maxParticipants)}</span> : null}
            </label>

            <label className="field">
              <span className="field__label">{t("eventCreate.location.label")}</span>
              <input
                type="text"
                name="location"
                value={values.location}
                onChange={handleChange}
              />
              {fieldErrors.location ? <span className="form-error-text">{t(fieldErrors.location)}</span> : null}
            </label>
          </div>

          {submitError ? (
            <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
              {t(submitError.key, submitError.values)}
            </div>
          ) : null}

          <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
            <button className="button-primary" type="submit" disabled={isSubmitting}>
              {isSubmitting ? t("eventUpdate.submit.loading") : t("eventUpdate.submit.default")}
            </button>
            <button className="button-secondary" type="button" onClick={onClose} disabled={isSubmitting}>
              {t("eventCreate.cancel")}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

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
  const joinSessionMutation = useJoinSessionMutation();
  const updateMutation = useUpdateEventMutation();
  const cancelMutation = useCancelEventMutation();
  const finishMutation = useFinishEventMutation();

  const [isEditOpen, setIsEditOpen] = useState(false);
  const [isCancelConfirmOpen, setIsCancelConfirmOpen] = useState(false);
  const [isFinishConfirmOpen, setIsFinishConfirmOpen] = useState(false);
  const [editError, setEditError] = useState(null);
  const [finishError, setFinishError] = useState(null);
  const [finishConfirmed, setFinishConfirmed] = useState(false);
  const [joinAccessError, setJoinAccessError] = useState(null);
  const [isStatsEditorOpen, setIsStatsEditorOpen] = useState(false);
  const [isAddParticipantsOpen, setIsAddParticipantsOpen] = useState(false);

  const closeCancelConfirm = useCallback(() => setIsCancelConfirmOpen(false), []);
  const closeFinishConfirm = useCallback(() => setIsFinishConfirmOpen(false), []);
  const closeJoinAccessError = useCallback(() => setJoinAccessError(null), []);
  const cancelConfirmRef = useModalDismiss(isCancelConfirmOpen, closeCancelConfirm);
  const finishConfirmRef = useModalDismiss(isFinishConfirmOpen, closeFinishConfirm);
  const joinAccessErrorRef = useModalDismiss(Boolean(joinAccessError), closeJoinAccessError);

  useEffect(() => {
    setFinishConfirmed(false);
    setIsStatsEditorOpen(false);
    setIsAddParticipantsOpen(false);
  }, [eventId]);

  const effectiveEventSummary = eventSummary
    ? { ...eventSummary, hasFinished: Boolean(eventSummary.hasFinished || finishConfirmed) }
    : eventSummary;

  const isBeforeMatch = useMemo(() => {
    if (!effectiveEventSummary?.scheduledAt) return true;
    return new Date() < new Date(effectiveEventSummary.scheduledAt);
  }, [effectiveEventSummary]);
  const isOpenForPreMatchActions = isBeforeMatch && !effectiveEventSummary?.hasFinished;

  async function handleUpdateEvent(payload) {
    setEditError(null);
    try {
      await updateMutation.mutateAsync({ eventId: Number(eventId), payload });
      setIsEditOpen(false);
    } catch (err) {
      if (err?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setEditError(err);
    }
  }

  async function handleConfirmCancelEvent() {
    try {
      await cancelMutation.mutateAsync(Number(eventId));
      setIsCancelConfirmOpen(false);
      navigate(backTo, { replace: true });
    } catch (err) {
      if (err?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      alert(err?.message ?? t(err?.key ?? "errors.eventCancel.network", err?.values));
    }
  }

  async function handleConfirmFinishEvent() {
    setFinishError(null);
    try {
      await finishMutation.mutateAsync(Number(eventId));
      setFinishConfirmed(true);
      setIsFinishConfirmOpen(false);
    } catch (err) {
      if (err?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setFinishError(err?.key ? err : { key: "errors.eventFinish.network" });
    }
  }

  const sessionQuery = useSessionDetailQuery({
    sessionId: effectiveEventSummary?.sessionId,
    enabled: Boolean(effectiveEventSummary?.sessionId),
  });

  const canManageTeams = sessionQuery?.item && currentUserId
    ? extractUserIdFromLink(sessionQuery.item.creator) === currentUserId
    : false;
  const shouldShowStatsForm = Boolean(
    canManageTeams
      && effectiveEventSummary?.hasFinished
      && (!effectiveEventSummary?.hasStatistics || isStatsEditorOpen),
  );
  const canModifyStats = Boolean(
    canManageTeams
      && effectiveEventSummary?.hasFinished
      && effectiveEventSummary?.hasStatistics
      && !isStatsEditorOpen,
  );
  const sessionParticipantsState = useSessionParticipantsQuery({
    sessionId: effectiveEventSummary?.sessionId,
    enabled: Boolean(
      canManageTeams
      && isOpenForPreMatchActions
      && isAddParticipantsOpen
      && effectiveEventSummary?.sessionId,
    ),
    onUnauthorized: handleUnauthorized,
  });
  const sessionStatsState = useSessionStatsQuery({
    sessionId: effectiveEventSummary?.sessionId,
    enabled: Boolean(canManageTeams && isOpenForPreMatchActions && effectiveEventSummary?.sessionId),
    onUnauthorized: handleUnauthorized,
  });

  const { status, item, error } = useEventDetailQuery({
    eventId,
    onUnauthorized: handleUnauthorized,
  });
  const sportTheme = getSportTheme(item?.sport ?? effectiveEventSummary?.sport);

  const isAlreadyJoined = useMemo(() => {
    if (!item) return false;
    const allPlayers = [...(item.team1 || []), ...(item.team2 || []), ...(item.unassigned || [])];
    return allPlayers.some((p) => {
      const pUid = extractUserIdFromLink(p.user);
      return (pUid && pUid === currentUserId) || (p.email && currentUserEmail && p.email === currentUserEmail);
    });
  }, [item, currentUserId, currentUserEmail]);

  const isFull = useMemo(() => {
    if (!effectiveEventSummary) return false;
    const joined = effectiveEventSummary.participantsJoined ?? 0;
    const limit = effectiveEventSummary.participantsLimit;
    return Boolean(limit && joined >= limit);
  }, [effectiveEventSummary]);

  async function handleJoinEvent() {
    if (!currentUserId) return;
    setJoinAccessError(null);
    try {
      await joinEventMutation.mutateAsync({ eventId: Number(eventId), userId: currentUserId });
    } catch (err) {
      setJoinAccessError(err?.key === "errors.eventJoin.forbidden"
        ? { key: "eventJoin.mustJoinGroup" }
        : (err?.key ? err : { key: "errors.eventJoin.network" }));
    }
  }

  async function handleAddEventParticipants(userIds) {
    try {
      await joinEventMutation.mutateAsync({ eventId: Number(eventId), userId: userIds });
    } catch (err) {
      if (err?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      throw err;
    }
  }

  async function handleJoinGroupFromModal() {
    const targetSessionId = effectiveEventSummary?.sessionId;
    if (!targetSessionId) return;

    try {
      const participation = await joinSessionMutation.mutateAsync({
        sessionId: targetSessionId,
        email: currentUserEmail,
      });
      if (participation?.joinType) {
        saveJoinState(targetSessionId, participation.joinType);
      }
      setJoinAccessError(null);
    } catch (joinError) {
      if (joinError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      if (joinError?.key === "errors.sessionJoin.conflict") {
        const nextJoinState = sessionQuery.item?.private
          ? PARTICIPATION_STATUS.pending
          : PARTICIPATION_STATUS.accepted;
        saveJoinState(targetSessionId, nextJoinState);
        setJoinAccessError(null);
        return;
      }

      setJoinAccessError(joinError?.key ? joinError : { key: "errors.sessionJoin.network" });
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
      <div className="page__hero" style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <div>
          <div className="page__eyebrow">
            <Link className="back-link" to={backTo}>
              {t("event.detail.back")}
            </Link>
          </div>
          <h1 className="page__title">{t("event.detail.title")}</h1>
          <p className="page__description">{t("event.detail.description")}</p>
        </div>
        {canManageTeams ? (
          <EventActionsMenu
            onEdit={() => {
              setEditError(null);
              setIsEditOpen(true);
            }}
            onFinish={() => {
              setFinishError(null);
              setIsFinishConfirmOpen(true);
            }}
            onCancel={() => setIsCancelConfirmOpen(true)}
            canFinish={!effectiveEventSummary?.hasFinished}
          />
        ) : null}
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
                <span className="tag tag--accent">
                  {(item?.sport || effectiveEventSummary?.sport)
                    ? t(`sports.${item?.sport || effectiveEventSummary?.sport}`, {
                      defaultValue: item?.sport || effectiveEventSummary?.sport,
                    })
                    : t("sports.unknown")}
                </span>
              </div>
              <h2 className="detail-title">
                {effectiveEventSummary?.time && effectiveEventSummary?.date
                  ? `${effectiveEventSummary.time} - ${effectiveEventSummary.date}`
                  : effectiveEventSummary?.date || t("event.card.notAvailable")}
              </h2>
              <p className="detail-description">
                {effectiveEventSummary?.location || t("event.card.notAvailable")}
              </p>
            </div>

            <div className="detail-actions event-detail-hero-actions">
              <div className="inline-meta event-detail-hero-meta">
                <span className="tag">
                  {effectiveEventSummary?.participantsJoined ?? 0} / {effectiveEventSummary?.participantsLimit ?? "-"}
                </span>
                <span className="tag">{effectiveEventSummary?.score?.summary || t("event.card.noScore")}</span>
              </div>

              {isOpenForPreMatchActions && !isAlreadyJoined ? (
                isFull ? (
                  <span className="tag">{t("eventJoin.full")}</span>
                ) : (
                  <button
                    className="button-primary event-detail-join-button"
                    type="button"
                    onClick={handleJoinEvent}
                    disabled={joinEventMutation.isPending || !currentUserId}
                  >
                    {joinEventMutation.isPending ? t("eventJoin.loading") : t("eventJoin.action")}
                  </button>
                )
              ) : null}

              {canModifyStats ? (
                <button
                  className="button-primary event-detail-stats-edit-button"
                  type="button"
                  onClick={() => setIsStatsEditorOpen(true)}
                >
                  {t("event.statsUpload.modifyAction")}
                </button>
              ) : null}
            </div>
          </div>

          {isOpenForPreMatchActions ? (
            <TeamAssignmentPanel
              eventId={eventId}
              eventDetailItem={item}
              canManageTeams={canManageTeams}
              sessionParticipants={sessionParticipantsState.items}
              sessionParticipantsStatus={sessionParticipantsState.status}
              eventParticipantsLimit={effectiveEventSummary?.participantsLimit}
              sessionStats={sessionStatsState.item}
              sessionStatsStatus={sessionStatsState.status}
              isAddParticipantsOpen={isAddParticipantsOpen}
              onToggleAddParticipants={() => setIsAddParticipantsOpen((current) => !current)}
              isAddingParticipants={joinEventMutation.isPending}
              onAddParticipants={handleAddEventParticipants}
              onUnauthorized={handleUnauthorized}
            />
          ) : (
            <>
              {shouldShowStatsForm ? (
                <EventStatsUploadForm
                  eventId={eventId}
                  eventDetailItem={item}
                  sport={item?.sport ?? effectiveEventSummary?.sport}
                  hasFinished={effectiveEventSummary?.hasFinished}
                  onSuccess={() => {
                    setFinishConfirmed(true);
                    setIsStatsEditorOpen(false);
                  }}
                  onCancel={isStatsEditorOpen ? () => setIsStatsEditorOpen(false) : undefined}
                />
              ) : null}

              {status === "success" && item && !shouldShowStatsForm && effectiveEventSummary?.hasStatistics ? (
                <div className="event-teams-grid detail-grid--teams">
                  <EventStatsTeamList title={t("event.detail.team1")} items={item.team1} />
                  <EventStatsTeamList title={t("event.detail.team2")} items={item.team2} />
                  {item.unassigned.length > 0 ? (
                    <EventStatsTeamList title={t("event.detail.unassigned")} items={item.unassigned} className="event-teams-grid__full-width" />
                  ) : null}
                </div>
              ) : null}
              {status === "success" && item && !shouldShowStatsForm && !effectiveEventSummary?.hasStatistics ? (
                <div className="status-panel">{t("event.detail.empty")}</div>
              ) : null}
            </>
          )}

          <EditEventModal
            eventSummary={eventSummary}
            isOpen={isEditOpen}
            onClose={() => setIsEditOpen(false)}
            onSubmit={handleUpdateEvent}
            isSubmitting={updateMutation.isPending}
            submitError={editError}
          />

          {isCancelConfirmOpen ? (
            <div
              ref={cancelConfirmRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("eventCancel.confirmTitle")}
            >
              <div className="app-modal__backdrop" onClick={() => setIsCancelConfirmOpen(false)} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">{t("eventCancel.confirmTitle")}</h2>
                <p className="helper-text">{t("eventCancel.confirmDescription")}</p>

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleConfirmCancelEvent}
                    disabled={cancelMutation.isPending}
                  >
                    {cancelMutation.isPending
                      ? t("eventCancel.loading")
                      : t("sessionDelete.accept")}
                  </button>
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={() => setIsCancelConfirmOpen(false)}
                    disabled={cancelMutation.isPending}
                  >
                    {t("sessionDelete.cancel")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}

          {isFinishConfirmOpen ? (
            <div
              ref={finishConfirmRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("eventFinish.confirmTitle")}
            >
              <div className="app-modal__backdrop" onClick={() => setIsFinishConfirmOpen(false)} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">{t("eventFinish.confirmTitle")}</h2>
                <p className="helper-text">{t("eventFinish.confirmDescription")}</p>

                {finishError ? (
                  <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
                    {finishError.message ?? t(finishError.key, finishError.values)}
                  </div>
                ) : null}

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleConfirmFinishEvent}
                    disabled={finishMutation.isPending}
                  >
                    {finishMutation.isPending
                      ? t("eventFinish.loading")
                      : t("sessionDelete.accept")}
                  </button>
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={() => setIsFinishConfirmOpen(false)}
                    disabled={finishMutation.isPending}
                  >
                    {t("sessionDelete.cancel")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}

          {joinAccessError ? (
            <div
              ref={joinAccessErrorRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("eventJoin.errorTitle")}
            >
              <div className="app-modal__backdrop" onClick={() => setJoinAccessError(null)} aria-hidden="true"></div>

              <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
                <h2 className="section-title">{t("eventJoin.errorTitle")}</h2>
                <p className="helper-text">{joinAccessError.message ?? t(joinAccessError.key, joinAccessError.values)}</p>

                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleJoinGroupFromModal}
                    disabled={joinSessionMutation.isPending}
                  >
                    {joinSessionMutation.isPending ? t("sessionJoin.loading") : t("sessionJoin.joinAction")}
                  </button>
                  <button
                    className="button-secondary"
                    type="button"
                    onClick={() => setJoinAccessError(null)}
                    disabled={joinSessionMutation.isPending}
                  >
                    {t("sessionDelete.cancel")}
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

export default EventDetailPage;
