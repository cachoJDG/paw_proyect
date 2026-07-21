import { Link } from "react-router-dom";
import InviteParticipantForm from "./InviteParticipantForm";
import ParticipantsList from "./ParticipantsList";
import PendingParticipantsList from "./PendingParticipantsList";
import RawImage from "./RawImage";
import UpdateSessionPanel from "./UpdateSessionPanel";
import { APP_ROUTES } from "../constants/routes";
import { PARTICIPATION_STATUS } from "../constants/domain";

function SessionInfo({ session, owner, currentPath, onUpdate, t }) {
  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar">
        <div>
          <h3 className="section-title">{t("session.detail.groupDetails")}</h3>
          <p className="helper-text">{session.description || t("session.card.noDescription")}</p>
        </div>
        {owner.isOwner ? (
          <UpdateSessionPanel
            key={`${session.id}-${session.description}-${session.groupName}-${session.location}-${session.maxPlayers}`}
            session={session}
            onSubmit={onUpdate}
            variant="button"
          />
        ) : null}
      </div>

      <div className="detail-stats-grid detail-summary-grid">
        <div className="stat stat--lead"><span className="stat__icon" aria-hidden="true">📍</span><div className="stat__body"><span className="stat__label">{t("session.detail.location")}</span><span className="stat__value">{session.location || t("session.card.noLocation")}</span></div></div>
        <div className="stat stat--lead"><span className="stat__icon" aria-hidden="true">📅</span><div className="stat__body"><span className="stat__label">{t("session.detail.createdAt")}</span><span className="stat__value">{session.dateCreated || t("session.detail.notAvailable")}</span></div></div>
        <div className="stat stat--lead"><span className="stat__icon" aria-hidden="true">👥</span><div className="stat__body"><span className="stat__label">{t("session.detail.players")}</span><span className="stat__value">{session.currentPlayers ?? 0} / {session.maxPlayers ?? "-"}</span></div></div>
        <div className="stat stat--lead session-detail-creator-stat">
          <span className="stat__icon" aria-hidden="true">👤</span>
          <div className="stat__body">
            <span className="stat__label">{t("session.detail.creator")}</span>
            <span className="stat__value">
              {owner.id && owner.mail ? (
                <Link className="back-link" to={APP_ROUTES.userDetail(owner.id)} state={{ from: currentPath }}>{owner.mail}</Link>
              ) : owner.mail || t("session.detail.notAvailable")}
            </span>
          </div>
        </div>
      </div>
    </section>
  );
}

function ParticipantsSection({ data, owner, onToggleEditing, onRemove, t }) {
  const { state, items, currentUserId, isEditing, isRemoving } = data;
  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar" style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <div><h3 className="section-title">{t("session.detail.participants.title")}</h3><p className="helper-text">{t("session.detail.participants.description")}</p></div>
        {owner.isOwner ? (
          <button
            className="button-secondary"
            type="button"
            style={{ padding: "0.5rem", minHeight: "auto", display: "inline-flex", alignItems: "center", justifyContent: "center", width: "36px", height: "36px", borderRadius: "8px", fontSize: "1.1rem", border: isEditing ? "1px solid var(--color-danger)" : "1px solid var(--color-border-strong)", color: isEditing ? "var(--color-danger)" : "inherit" }}
            onClick={onToggleEditing}
            aria-label="Toggle edit participants"
          >✎</button>
        ) : null}
      </div>
      {state.status === "loading" ? <div className="status-panel">{t("session.detail.participants.loading")}</div> : null}
      {state.status === "error" ? <div className="status-panel status-panel--error">{state.error.message ?? t(state.error.key, state.error.values)}</div> : null}
      {state.status === "empty" ? <div className="status-panel">{t("session.detail.participants.empty")}</div> : null}
      {state.status === "success" ? (
        <ParticipantsList participants={items} currentUserId={currentUserId} canManageParticipants={owner.isOwner} isSubmitting={isRemoving} onRemove={onRemove} isEditing={isEditing} creatorId={owner.id} />
      ) : null}
    </section>
  );
}

function InviteSection({ isOpen, isSubmitting, onToggle, onSubmit, t }) {
  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar session-invite-card__header">
        <div><h3 className="section-title">{t("sessionInvite.title")}</h3><p className="helper-text">{t("sessionInvite.description")}</p></div>
        <button className="session-invite-toggle" type="button" aria-label={t(isOpen ? "sessionInvite.collapse" : "sessionInvite.expand")} aria-expanded={isOpen} onClick={onToggle}>
          <span aria-hidden="true">{isOpen ? "▴" : "▾"}</span>
        </button>
      </div>
      {isOpen ? <InviteParticipantForm onSubmit={onSubmit} isSubmitting={isSubmitting} /> : null}
    </section>
  );
}

function SummarySidebar({ session, imageId, sportTheme, ownerMail, totalMatches, occupationRatio, isOwner, isDeleting, joinFeedback, onDelete, t }) {
  return (
    <aside className="panel panel--padded detail-section-card detail-summary-sidebar">
      <div className="detail-summary-cover">
        <RawImage imageId={imageId} alt={session.groupName} className="detail-summary-cover-image" fallback={<div className="detail-summary-cover-fallback" aria-hidden="true"><span className="detail-summary-cover-glyph">{sportTheme.glyph}</span></div>} />
      </div>
      <div className="detail-summary-identity"><h3 className="detail-summary-title">{session.groupName || t("session.card.unnamed")}</h3><p className="detail-summary-creator">{ownerMail || t("session.detail.notAvailable")}</p></div>
      <div className="detail-summary-metrics">
        <div className="detail-summary-metric"><span className="detail-summary-metric-label">{t("session.detail.totalMatches")}</span><span className="detail-summary-metric-value">{totalMatches ?? "-"}</span></div>
        <div className="detail-summary-metric"><span className="detail-summary-metric-label">{t("session.detail.playersInGroup")}</span><span className="detail-summary-metric-value">{session.currentPlayers ?? 0}</span></div>
      </div>
      <div className="detail-summary-occupation">
        <div className="detail-summary-occupation-header"><span className="detail-summary-occupation-label">{t("session.detail.occupation")}</span><span className="detail-summary-occupation-value">{t("session.detail.playersCount", { current: session.currentPlayers ?? 0, max: session.maxPlayers ?? "-" })}</span></div>
        <div className="detail-summary-occupation-bar" aria-hidden="true"><span style={{ width: `${occupationRatio * 100}%` }} /></div>
      </div>
      {isOwner ? <button className="button-secondary detail-summary-delete" type="button" onClick={onDelete} disabled={isDeleting}>{isDeleting ? t("sessionDelete.loading") : t("sessionDelete.action")}</button> : null}
      {joinFeedback === PARTICIPATION_STATUS.accepted ? <div className="status-panel">{t("sessionJoin.successAccepted")}</div> : null}
      {joinFeedback === PARTICIPATION_STATUS.pending ? <div className="status-panel">{t("sessionJoin.successPending")}</div> : null}
    </aside>
  );
}

function PendingRequestsSection({ state, isOpen, isSubmitting, onToggle, onResolve, t }) {
  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar session-invite-card__header">
        <div><h3 className="section-title">{t("sessionRequests.title")}</h3><p className="helper-text">{t("sessionRequests.description")}</p></div>
        <button className="session-invite-toggle" type="button" aria-label={t(isOpen ? "sessionRequests.collapse" : "sessionRequests.expand")} aria-expanded={isOpen} onClick={onToggle}><span aria-hidden="true">{isOpen ? "▴" : "▾"}</span></button>
      </div>
      {isOpen ? (
        <>
          {state.status === "loading" ? <div className="status-panel">{t("sessionRequests.loading")}</div> : null}
          {state.status === "error" ? <div className="status-panel status-panel--error">{state.error.message ?? t(state.error.key, state.error.values)}</div> : null}
          {state.status === "empty" ? <div className="status-panel">{t("sessionRequests.empty")}</div> : null}
          {state.status === "success" ? <PendingParticipantsList participants={state.items} onResolve={onResolve} isSubmitting={isSubmitting} /> : null}
        </>
      ) : null}
    </section>
  );
}

function SessionSummaryTab({ session, owner, currentPath, participants, invite, sidebar, requests, actions, t }) {
  return (
    <>
      <div className="detail-summary-layout">
        <div className="detail-summary-main">
          <SessionInfo session={session} owner={owner} currentPath={currentPath} onUpdate={actions.update} t={t} />
          <ParticipantsSection data={participants} owner={owner} onToggleEditing={actions.toggleParticipantEditing} onRemove={actions.removeParticipant} t={t} />
          {owner.isOwner ? <InviteSection {...invite} t={t} /> : null}
        </div>
        <SummarySidebar session={session} ownerMail={owner.mail} isOwner={owner.isOwner} onDelete={actions.deleteSession} {...sidebar} t={t} />
      </div>
      {owner.isOwner && session.private ? <PendingRequestsSection {...requests} t={t} /> : null}
    </>
  );
}

export default SessionSummaryTab;
