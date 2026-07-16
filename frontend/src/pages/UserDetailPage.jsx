// Rich user detail page adapted to the SPA routes and available APIs.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams, useSearchParams } from "react-router-dom";
import RawImage from "../components/RawImage";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { buildUserDisplayName } from "../data/helpers/users";
import { useAuth } from "../hooks/useAuth";
import { useCreateFriendRequestMutation } from "../hooks/useCreateFriendRequestMutation";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import { useUserFootballStatsQuery } from "../hooks/useUserFootballStatsQuery";
import { useUserTennisStatsQuery } from "../hooks/useUserTennisStatsQuery";

const USER_DETAIL_TABS = new Set(["overview", "activity", "network", "statistics"]);

function buildUserInitials(user, fallback) {
  const initials = [user?.firstName?.[0], user?.lastName?.[0]].filter(Boolean).join("").toUpperCase();
  if (initials) return initials;

  return user?.mail?.[0]?.toUpperCase() ?? fallback;
}

function buildFilteredRoute(basePath, filters) {
  const searchParams = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value) {
      searchParams.set(key, value);
    }
  });

  const query = searchParams.toString();
  return query ? `${basePath}?${query}` : basePath;
}

function resolveActiveTab(searchParams) {
  const requestedTab = searchParams.get("tab");
  return USER_DETAIL_TABS.has(requestedTab) ? requestedTab : "overview";
}

function UserActivityCard({ title, description, to, cta, icon = "📂" }) {
  return (
    <article className="entity-card user-activity-card">
      <div className="entity-card__main">
        <div className="entity-card__lead">
          <span className="identity-avatar entity-card__icon" aria-hidden="true">{icon}</span>
          <div>
            <h3 className="entity-card__title">{title}</h3>
            <p className="entity-card__subtitle">{description}</p>
          </div>
        </div>
      </div>

      <div className="entity-card__actions">
        <Link className="button-secondary button-link" to={to}>
          {cta}
        </Link>
      </div>
    </article>
  );
}

function UserDetailPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const [searchParams, setSearchParams] = useSearchParams();
  const { userId } = useParams();
  const { logout, currentUserId } = useAuth();
  const createFriendRequestMutation = useCreateFriendRequestMutation();
  const [actionError, setActionError] = useState(null);
  const isCurrentUser = Boolean(currentUserId) && currentUserId === userId;
  const currentPath = `${location.pathname}${location.search}`;
  const activeTab = resolveActiveTab(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.userDetail(userId) } });
  }, [logout, navigate, userId]);

  const { status, item, error } = useUserDetailQuery({
    userId,
    enabled: Boolean(userId),
    onUnauthorized: handleUnauthorized,
  });

  const footballStatsState = useUserFootballStatsQuery({
    userId,
    enabled: isCurrentUser && activeTab === "statistics",
    onUnauthorized: handleUnauthorized,
  });

  const tennisStatsState = useUserTennisStatsQuery({
    userId,
    enabled: isCurrentUser && activeTab === "statistics",
    onUnauthorized: handleUnauthorized,
  });

  const backTo = location.state?.from ?? APP_ROUTES.sessions;

  async function handleSendFriendRequest() {
    if (!currentUserId || !item?.mail || isCurrentUser) return;

    setActionError(null);

    try {
      await createFriendRequestMutation.mutateAsync({
        payload: {
          senderId: currentUserId,
          recipientEmail: item.mail,
        },
      });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      setActionError(requestError?.key ? requestError : { key: "errors.friendRequests.network" });
    }
  }

  function handleTabChange(tab) {
    const nextSearchParams = new URLSearchParams(searchParams);
    nextSearchParams.set("tab", tab);
    setSearchParams(nextSearchParams, { replace: true });
  }

  return (
    <section className="page social-scope">
      <div>
        <Link className="back-link" to={backTo}>{t("users.detail.back")}</Link>
      </div>

      {status === "loading" ? <div className="panel panel--padded status-panel">{t("users.detail.loading")}</div> : null}
      {status === "error" || status === "not_found" ? (
        <div className="panel panel--padded status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
      ) : null}

      {status === "success" && item ? (
        <>
          <div className="panel panel--padded detail-hero detail-hero--feature detail-hero--sport user-profile-hero">
            <span className="detail-hero__glyph" aria-hidden="true">👤</span>
            <div className="user-profile-hero__identity">
              <div className="user-profile-avatar__wrap">
                <RawImage
                  imageId={extractPositiveIntegerFromLink(item.links?.Image)}
                  alt={buildUserDisplayName(item, "")}
                  className="user-profile-avatar"
                  fallback={
                    <div className="user-profile-avatar" aria-hidden="true">
                      {buildUserInitials(item, "?")}
                    </div>
                  }
                />
                {item.verified ? (
                  <span className="user-profile-avatar__status" title={t("settings.verified")} aria-hidden="true">✓</span>
                ) : null}
              </div>

              <div className="detail-hero__main">
                <p className="detail-hero__eyebrow">{t("users.detail.sections.profile")}</p>
                <h1 className="detail-title">{buildUserDisplayName(item, t("users.card.unknown"))}</h1>
                <p className="detail-description">{item.mail ?? t("settings.notAvailable")}</p>
                <div className="inline-meta">
                  {isCurrentUser ? <span className="tag tag--accent">★ {t("users.card.currentUser")}</span> : null}
                  <span className="tag">{item.guest ? `👤 ${t("settings.guestUser")}` : `✅ ${t("settings.registeredUser")}`}</span>
                  {item.verified ? <span className="tag">🛡️ {t("settings.verified")}</span> : null}
                  {isCurrentUser && item.language ? <span className="tag">🌐 {item.language}</span> : null}
                </div>
              </div>
            </div>

            <div className="detail-actions">
              {isCurrentUser ? (
                <>
                  <Link className="button-primary button-link" to={APP_ROUTES.settingsEdit} state={{ from: currentPath }}>
                    {t("users.detail.actions.edit")}
                  </Link>
                  <Link className="button-secondary button-link" to={APP_ROUTES.friendRequests}>
                    {t("users.detail.actions.friendRequests")}
                  </Link>
                </>
              ) : (
                <>
                  <button
                    className="button-primary"
                    type="button"
                    onClick={handleSendFriendRequest}
                    disabled={createFriendRequestMutation.isPending || !item.mail}
                  >
                    {createFriendRequestMutation.isPending
                      ? t("friendRequests.create.loading")
                      : t("friendRequests.create.action")}
                  </button>
                  <Link className="button-secondary button-link" to={APP_ROUTES.friendRequests}>
                    {t("users.detail.actions.friendRequests")}
                  </Link>
                </>
              )}
            </div>
          </div>

          {actionError ? <div className="status-panel status-panel--error">{actionError.message ?? t(actionError.key, actionError.values)}</div> : null}

          <div className="panel panel--padded detail-section-card">
            <div className="user-detail-tabs" role="tablist" aria-label={t("users.detail.tabs.ariaLabel")}>
              {[
                ["overview", t("users.detail.tabs.overview")],
                ["activity", t("users.detail.tabs.activity")],
                ["network", t("users.detail.tabs.network")],
                ...(isCurrentUser ? [["statistics", t("users.detail.tabs.statistics")]] : []),
              ].map(([tab, label]) => (
                <button
                  key={tab}
                  className={tab === activeTab ? "button-primary" : "button-secondary"}
                  type="button"
                  onClick={() => handleTabChange(tab)}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          {activeTab === "overview" ? (
            <div className="detail-grid detail-grid--feature">
              <section className="panel panel--padded detail-section-card">
                <h2 className="section-title">{t("users.detail.sections.profile")}</h2>
                <p className="helper-text">{t("users.detail.sections.profileDescription")}</p>

                <div className="detail-stats-grid user-detail-stats-grid">
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">🧑</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.firstName")}</p>
                      <p className="stat__value">{item.firstName ?? t("settings.notAvailable")}</p>
                    </div>
                  </div>
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">🪪</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.lastName")}</p>
                      <p className="stat__value">{item.lastName ?? t("settings.notAvailable")}</p>
                    </div>
                  </div>
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">✉️</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.email")}</p>
                      <p className="stat__value">{item.mail ?? t("settings.notAvailable")}</p>
                    </div>
                  </div>
                  {isCurrentUser ? (
                    <div className="stat stat--lead">
                      <span className="stat__icon" aria-hidden="true">🌐</span>
                      <div className="stat__body">
                        <p className="stat__label">{t("settings.language")}</p>
                        <p className="stat__value">{item.language ?? t("settings.notAvailable")}</p>
                      </div>
                    </div>
                  ) : null}
                </div>
              </section>

              <section className="panel panel--padded detail-section-card">
                <h2 className="section-title">{t("users.detail.sections.account")}</h2>
                <p className="helper-text">{t("users.detail.sections.accountDescription")}</p>

                <div className="detail-stats-grid user-detail-stats-grid">
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">🛡️</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.verified")}</p>
                      <p className="stat__value">{item.verified ? t("settings.yes") : t("settings.no")}</p>
                    </div>
                  </div>
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">👤</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.guest")}</p>
                      <p className="stat__value">{item.guest ? t("settings.yes") : t("settings.no")}</p>
                    </div>
                  </div>
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">🏷️</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("settings.accountType")}</p>
                      <p className="stat__value">{item.guest ? t("settings.guestUser") : t("settings.registeredUser")}</p>
                    </div>
                  </div>
                  <div className="stat stat--lead">
                    <span className="stat__icon" aria-hidden="true">🆔</span>
                    <div className="stat__body">
                      <p className="stat__label">{t("users.detail.userId")}</p>
                      <p className="stat__value">{userId ?? t("settings.notAvailable")}</p>
                    </div>
                  </div>
                </div>
              </section>
            </div>
          ) : null}

          {activeTab === "activity" ? (
            <section className="panel panel--padded detail-section-card">
              <div className="toolbar toolbar--start">
                <div>
                  <h2 className="section-title">{t("users.detail.sections.activity")}</h2>
                  <p className="helper-text">{t("users.detail.sections.activityDescription")}</p>
                </div>
              </div>

              <div className="entity-grid">
                <UserActivityCard
                  icon="📋"
                  title={t("users.detail.activity.ownedSessions.title")}
                  description={t("users.detail.activity.ownedSessions.description")}
                  to={buildFilteredRoute(APP_ROUTES.sessions, { ownedBy: userId })}
                  cta={t("users.detail.actions.viewSessions")}
                />
                <UserActivityCard
                  icon="✅"
                  title={t("users.detail.activity.joinedSessions.title")}
                  description={t("users.detail.activity.joinedSessions.description")}
                  to={buildFilteredRoute(APP_ROUTES.sessions, { joinedBy: userId })}
                  cta={t("users.detail.actions.viewSessions")}
                />
                <UserActivityCard
                  icon="🏟️"
                  title={t("users.detail.activity.events.title")}
                  description={t("users.detail.activity.events.description")}
                  to={buildFilteredRoute(APP_ROUTES.events, { joinedBy: userId })}
                  cta={t("users.detail.actions.viewEvents")}
                />
              </div>
            </section>
          ) : null}

          {activeTab === "network" ? (
            <section className="panel panel--padded detail-section-card">
              <div className="toolbar toolbar--start">
                <div>
                  <h2 className="section-title">{t("users.detail.sections.network")}</h2>
                  <p className="helper-text">{t("users.detail.sections.networkDescription")}</p>
                </div>
              </div>

              <div className="entity-grid">
                <UserActivityCard
                  icon="🤝"
                  title={t("users.detail.network.friendsSessions.title")}
                  description={t("users.detail.network.friendsSessions.description")}
                  to={buildFilteredRoute(APP_ROUTES.sessions, { friendsOf: userId })}
                  cta={t("users.detail.actions.viewSessions")}
                />
                {isCurrentUser ? (
                  <UserActivityCard
                    icon="📨"
                    title={t("users.detail.network.requests.title")}
                    description={t("users.detail.network.requests.description")}
                    to={APP_ROUTES.friendRequests}
                    cta={t("users.detail.actions.friendRequests")}
                  />
                ) : null}
              </div>
            </section>
          ) : null}

          {activeTab === "statistics" && isCurrentUser ? (
            <>
              {(footballStatsState.status === "loading" || tennisStatsState.status === "loading") ? (
                <div className="status-panel">{t("users.detail.loading")}</div>
              ) : (footballStatsState.status === "error" || tennisStatsState.status === "error") ? (
                <div className="status-panel status-panel--error">
                  {footballStatsState.error?.message ?? tennisStatsState.error?.message ?? t("errors.userStats.network")}
                </div>
              ) : (
                (() => {
                  const isFootballEmpty = footballStatsState.status === "empty" || !footballStatsState.item || footballStatsState.item.totalMatches === 0;
                  const isTennisEmpty = tennisStatsState.status === "empty" || !tennisStatsState.item || tennisStatsState.item.totalMatches === 0;

                  if (isFootballEmpty && isTennisEmpty) {
                    return (
                      <section className="panel panel--padded detail-section-card">
                        <h2 className="section-title">{t("users.detail.stats.title")}</h2>
                        <p className="helper-text">{t("users.detail.stats.description")}</p>
                        <div className="status-panel">{t("users.detail.stats.empty")}</div>
                      </section>
                    );
                  }

                  return (
                    <div className="detail-grid detail-grid--feature">
                      {!isFootballEmpty ? (
                        <section className="panel panel--padded detail-section-card">
                          <h2 className="section-title">{t("users.detail.stats.footballTitle")}</h2>
                          <p className="helper-text">{t("users.detail.stats.description")}</p>
                          
                          <div className="detail-stats-grid">
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">⚽</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.totalMatches")}</p>
                                <p className="stat__value">{footballStatsState.item.totalMatches}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">📈</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.winRate")}</p>
                                <p className="stat__value">
                                  {((footballStatsState.item.winRate > 1 ? footballStatsState.item.winRate : footballStatsState.item.winRate * 100)).toFixed(1)}%
                                </p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🏆</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.wins")}</p>
                                <p className="stat__value">{footballStatsState.item.wins}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">❌</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.losses")}</p>
                                <p className="stat__value">{footballStatsState.item.losses}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🥅</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.goals")}</p>
                                <p className="stat__value">{footballStatsState.item.goals}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">👟</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.assists")}</p>
                                <p className="stat__value">{footballStatsState.item.assists}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🟨</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.yellowCards")}</p>
                                <p className="stat__value">{footballStatsState.item.yellowCards}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🟥</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.redCards")}</p>
                                <p className="stat__value">{footballStatsState.item.redCards}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">⏱️</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.minutesPlayed")}</p>
                                <p className="stat__value">{footballStatsState.item.minutesPlayed}</p>
                              </div>
                            </div>
                          </div>
                        </section>
                      ) : null}

                      {!isTennisEmpty ? (
                        <section className="panel panel--padded detail-section-card">
                          <h2 className="section-title">{t("users.detail.stats.tennisTitle")}</h2>
                          <p className="helper-text">{t("users.detail.stats.description")}</p>

                          <div className="detail-stats-grid">
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🎾</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.totalMatches")}</p>
                                <p className="stat__value">{tennisStatsState.item.totalMatches}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">📈</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.winRate")}</p>
                                <p className="stat__value">
                                  {((tennisStatsState.item.winRate > 1 ? tennisStatsState.item.winRate : tennisStatsState.item.winRate * 100)).toFixed(1)}%
                                </p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🏆</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.wins")}</p>
                                <p className="stat__value">{tennisStatsState.item.wins}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">❌</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.losses")}</p>
                                <p className="stat__value">{tennisStatsState.item.losses}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">⚡</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.aces")}</p>
                                <p className="stat__value">{tennisStatsState.item.aces}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">⚠️</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.doubleFaults")}</p>
                                <p className="stat__value">{tennisStatsState.item.doubleFaults}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🟢</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.gamesWon")}</p>
                                <p className="stat__value">{tennisStatsState.item.gamesWon}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🔴</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.gamesLost")}</p>
                                <p className="stat__value">{tennisStatsState.item.gamesLost}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🥈</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.setsWon")}</p>
                                <p className="stat__value">{tennisStatsState.item.setsWon}</p>
                              </div>
                            </div>
                            <div className="stat stat--lead">
                              <span className="stat__icon" aria-hidden="true">🥉</span>
                              <div className="stat__body">
                                <p className="stat__label">{t("users.detail.stats.setsLost")}</p>
                                <p className="stat__value">{tennisStatsState.item.setsLost}</p>
                              </div>
                            </div>
                          </div>
                        </section>
                      ) : null}
                    </div>
                  );
                })()
              )}
            </>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

export default UserDetailPage;
