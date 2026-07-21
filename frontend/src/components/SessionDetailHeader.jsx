import { PARTICIPATION_STATUS } from "../constants/domain";

function SessionDetailHeader({
  session,
  sportTheme,
  isOwner,
  joinStatus,
  isJoining,
  isLeaving,
  canLeave,
  activeTab,
  pendingRequestsCount,
  onJoin,
  onLeave,
  onTabChange,
  t,
}) {
  const privacyLabel = session.private
    ? t("session.visibility.private")
    : t("session.visibility.public");
  const joinLabel = session.private ? t("sessionJoin.requestAction") : t("sessionJoin.joinAction");

  return (
    <>
      <div className={`panel panel--padded detail-hero detail-hero--feature detail-hero--sport ${sportTheme.modifier}`}>
        <span className="detail-hero__glyph" aria-hidden="true">{sportTheme.glyph}</span>
        <div className="detail-hero__main">
          <div className="inline-meta">
            <span className="tag">#{session.id}</span>
            <span className="tag tag--accent">
              {session.sport ? t(`sports.${session.sport}`, { defaultValue: session.sport }) : t("session.card.noSport")}
            </span>
            <span className="tag">{privacyLabel}</span>
          </div>
          <h2 className="detail-title">{session.groupName || t("session.card.unnamed")}</h2>
          <p className="detail-description">{session.description || t("session.card.noDescription")}</p>
        </div>

        <div className="detail-actions" style={{ display: "flex", flexDirection: "column", gap: "10px", alignItems: "flex-end" }}>
          <span className="tag">{session.currentPlayers ?? 0} / {session.maxPlayers ?? "-"}</span>
          {!isOwner ? (
            <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
              {joinStatus === PARTICIPATION_STATUS.pending ? (
                <span className="tag">{t("sessionJoin.pending")}</span>
              ) : (
                <button className="button-primary" type="button" onClick={onJoin} disabled={isJoining || joinStatus === PARTICIPATION_STATUS.accepted}>
                  {isJoining
                    ? t("sessionJoin.loading")
                    : joinStatus === PARTICIPATION_STATUS.accepted
                      ? t("sessionJoin.joined")
                      : joinLabel}
                </button>
              )}
              {canLeave ? (
                <button className="button-secondary" type="button" onClick={onLeave} disabled={isLeaving}>
                  {isLeaving
                    ? t("sessionParticipantRemove.loading")
                    : joinStatus === PARTICIPATION_STATUS.pending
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
              <button type="button" role="tab" aria-selected={activeTab === tab} onClick={() => onTabChange(tab)}>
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
    </>
  );
}

export default SessionDetailHeader;
