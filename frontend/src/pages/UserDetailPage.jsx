// Page for consolidated user profile details and editing.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams, useSearchParams } from "react-router-dom";
import PasswordInput from "../components/PasswordInput";
import ProfileSessionsTabs from "../components/ProfileSessionsTabs";
import UpdateUserForm from "../components/UpdateUserForm";
import RawImage from "../components/RawImage";
import ProfileStatsTab from "../components/ProfileStatsTab";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { buildInitials } from "../data/helpers/users";
import { useAuth } from "../hooks/useAuth";
import { useUpdateUserDetailMutation } from "../hooks/useUpdateUserDetailMutation";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import { useCreateFriendRequestMutation } from "../hooks/useCreateFriendRequestMutation";
import { useFriendRequestsQuery } from "../hooks/useFriendRequestsQuery";
import { useHandleFriendRequestMutation } from "../hooks/useHandleFriendRequestMutation";
import { useChangePasswordMutation } from "../hooks/useChangePasswordMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";
import { buildUserDisplayName } from "../data/helpers/users";
import { useUsersQuery } from "../hooks/useUsersQuery";

const PROFILE_TABS = ["profile", "stats", "sessions", "friends"];

function UserDetailPage() {
  const { t, i18n } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const { userId: urlUserId } = useParams();
  const { logout, currentUserId, currentUserEmail } = useAuth();

  const isCurrentUser = !urlUserId || urlUserId === currentUserId;
  const userId = isCurrentUser ? currentUserId : urlUserId;

  const updateUserDetailMutation = useUpdateUserDetailMutation();
  const changePasswordMutation = useChangePasswordMutation();
  const [submitError, setSubmitError] = useState(null);
  const [isProfileEditing, setIsProfileEditing] = useState(false);

  const activeTab = searchParams.get("tab") || "profile";
  function setActiveTab(tab) {
    const nextSearchParams = new URLSearchParams(searchParams);
    nextSearchParams.set("tab", tab);
    setSearchParams(nextSearchParams, { replace: true });
  }

  const [isChangePasswordOpen, setIsChangePasswordOpen] = useState(false);
  const [passwordForm, setPasswordForm] = useState({ oldPassword: "", newPassword: "", confirmPassword: "" });
  const [passwordFieldErrors, setPasswordFieldErrors] = useState({});
  const [passwordSubmitError, setPasswordSubmitError] = useState(null);
  const [passwordSuccess, setPasswordSuccess] = useState(false);
  const backTo = location.state?.from ?? APP_ROUTES.sessions;

  // Friend request state
  const createFriendRequestMutation = useCreateFriendRequestMutation();
  const handleFriendRequestMutation = useHandleFriendRequestMutation();
  const [createForm, setCreateForm] = useState({ recipientEmail: "", error: null, success: false });
  const [friendActionState, setFriendActionState] = useState({ requestId: null, error: null });
  const [actionError, setActionError] = useState(null);

  const closeChangePassword = useCallback(() => setIsChangePasswordOpen(false), []);
  const closePasswordSuccess = useCallback(() => setPasswordSuccess(false), []);
  const changePasswordRef = useModalDismiss(isChangePasswordOpen, closeChangePassword);
  const passwordSuccessRef = useModalDismiss(passwordSuccess, closePasswordSuccess);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: location.pathname } });
  }, [logout, navigate, location.pathname]);

  const { status, item, error } = useUserDetailQuery({
    userId,
    enabled: Boolean(userId),
    onUnauthorized: handleUnauthorized,
  });

  // Check if they are friends
  const isFriendQuery = useUsersQuery({
    page: 1,
    filters: { friendsWithUserId: currentUserId, userId: userId },
    enabled: Boolean(currentUserId && userId && !isCurrentUser),
    onUnauthorized: handleUnauthorized,
  });

  const isFriend = isCurrentUser || (isFriendQuery.status === "success" && isFriendQuery.items.length > 0);

  // Friend queries
  const queryEnabled = Boolean(isCurrentUser && (userId || currentUserEmail));
  const friendsFilters = userId
    ? { sentBy: userId, status: "ACCEPTED" }
    : { sentByMail: currentUserEmail, status: "ACCEPTED" };
  const receivedFilters = userId
    ? { sentTo: userId, status: "PENDING" }
    : { sentToMail: currentUserEmail, status: "PENDING" };
  const sentFilters = userId
    ? { sentBy: userId, status: "PENDING" }
    : { sentByMail: currentUserEmail, status: "PENDING" };

  const friendsState = useFriendRequestsQuery({
    page: 1,
    filters: friendsFilters,
    currentUserId: userId,
    enabled: queryEnabled && activeTab === "friends",
    onUnauthorized: handleUnauthorized,
  });
  const receivedState = useFriendRequestsQuery({
    page: 1,
    filters: receivedFilters,
    currentUserId: userId,
    enabled: queryEnabled && activeTab === "friends",
    onUnauthorized: handleUnauthorized,
  });
  const sentState = useFriendRequestsQuery({
    page: 1,
    filters: sentFilters,
    currentUserId: userId,
    enabled: queryEnabled && activeTab === "friends",
    onUnauthorized: handleUnauthorized,
  });

  // Query friends list for other users
  const friendsPage = Number(searchParams.get("friendsPage") || "1");
  const friendsQuery = useUsersQuery({
    page: friendsPage,
    filters: { friendsWithUserId: userId },
    enabled: !isCurrentUser && activeTab === "friends",
    onUnauthorized: handleUnauthorized,
  });

  const profileImageId = extractPositiveIntegerFromLink(item?.links?.Image);
  const profileInitial = buildInitials(item?.firstName || item?.mail, "P");
  const displayName = item ? buildUserDisplayName(item, t("users.card.unknown")) : "";

  async function handleSubmit(payload) {
    try {
      const updatedUser = await updateUserDetailMutation.mutateAsync({ userId, payload });
      if (updatedUser.language && updatedUser.language !== i18n.resolvedLanguage) {
        await i18n.changeLanguage(updatedUser.language);
      }
      setIsProfileEditing(false);
      return updatedUser;
    } catch (updateError) {
      if (updateError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setSubmitError(updateError?.key ? updateError : { key: "errors.userUpdate.network" });
    }
  }

  async function handleCreateFriendRequest(event) {
    event.preventDefault();
    if (!userId || !createForm.recipientEmail.trim()) return;

    setCreateForm((cur) => ({ ...cur, error: null, success: false }));
    try {
      await createFriendRequestMutation.mutateAsync({
        payload: { senderId: userId, recipientEmail: createForm.recipientEmail.trim() },
      });
      setCreateForm({ recipientEmail: "", error: null, success: true });
      setTimeout(() => {
        setCreateForm((cur) => ({ ...cur, success: false }));
      }, 5000);
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setCreateForm((cur) => ({
        ...cur,
        error: requestError?.key ? requestError : { key: "errors.friendRequests.network" },
        success: false,
      }));
    }
  }

  async function handleSendFriendRequest() {
    if (!currentUserId || !item?.mail || isCurrentUser) return;

    setActionError(null);
    try {
      await createFriendRequestMutation.mutateAsync({
        payload: { senderId: currentUserId, recipientEmail: item.mail },
      });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setActionError(requestError?.key ? requestError : { key: "errors.friendRequests.network" });
    }
  }

  async function handleFriendAction(action, request) {
    setFriendActionState({ requestId: request.id, error: null });
    try {
      await handleFriendRequestMutation.mutateAsync({ action, requestId: request.id });
      setFriendActionState({ requestId: null, error: null });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }
      setFriendActionState({
        requestId: request.id,
        error: requestError?.key ? requestError : { key: "errors.friendRequests.network" },
      });
    }
  }

  return (
    <section className="page">
      <div className="page__eyebrow">
        <Link className="back-link" to={backTo}>{t("settingsEdit.back")}</Link>
      </div>

      {status === "loading" ? <div className="status-panel">{t("settings.loading")}</div> : null}
      {status === "error" || status === "not_found" ? (
        <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
      ) : null}

      {status === "success" && item ? (
        <>
          {/* Profile Hero Banner */}
          <div className="legacy-profile-hero">
            <div className="legacy-profile-avatar">
              <RawImage
                imageId={profileImageId}
                alt={displayName}
                fallback={<span className="legacy-profile-avatar-initial">{profileInitial}</span>}
              />
            </div>
            <div className="legacy-profile-hero-info">
              <h2>{displayName}</h2>
              <p>{item.mail ?? t("settings.notAvailable")}</p>
            </div>
            <div className="legacy-profile-hero-actions">
              {isCurrentUser ? (
                <button className="change-password-btn" type="button" onClick={() => {
                  setPasswordForm({ oldPassword: "", newPassword: "", confirmPassword: "" });
                  setPasswordFieldErrors({});
                  setPasswordSubmitError(null);
                  setPasswordSuccess(false);
                  setIsChangePasswordOpen(true);
                }}>
                  🔒 {t("legacy.profile.changePassword")}
                </button>
              ) : (
                !isFriend && (
                  <button
                    className="change-password-btn"
                    type="button"
                    onClick={handleSendFriendRequest}
                    disabled={createFriendRequestMutation.isPending || !item.mail}
                  >
                    🤝 {createFriendRequestMutation.isPending
                      ? t("friendRequests.create.loading")
                      : t("friendRequests.create.action")}
                  </button>
                )
              )}
            </div>
          </div>

          {actionError ? (
            <div className="status-panel status-panel--error" style={{ marginTop: "10px" }}>
              {actionError.message ?? t(actionError.key, actionError.values)}
            </div>
          ) : null}

          {isChangePasswordOpen ? (
            <div
              ref={changePasswordRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("changePassword.title")}
            >
              <div className="app-modal__backdrop" onClick={() => setIsChangePasswordOpen(false)} aria-hidden="true" />
              <div className="app-modal__card panel panel--padded" style={{ maxWidth: "460px", width: "90%", zIndex: 1000 }}>
                <h2 className="section-title">{t("changePassword.title")}</h2>
                <p className="helper-text">{t("changePassword.description")}</p>

                <form
                  onSubmit={async (e) => {
                    e.preventDefault();
                    const errors = {};
                    if (!passwordForm.oldPassword) errors.oldPassword = "errors.changePassword.oldPasswordRequired";
                    if (!passwordForm.newPassword) {
                      errors.newPassword = "errors.changePassword.newPasswordRequired";
                    } else if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
                      errors.newPassword = "errors.changePassword.newPasswordLength";
                    }
                    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
                      errors.confirmPassword = "errors.changePassword.confirmMismatch";
                    }
                    if (Object.keys(errors).length > 0) {
                      setPasswordFieldErrors(errors);
                      return;
                    }
                    setPasswordFieldErrors({});
                    setPasswordSubmitError(null);
                    setPasswordSuccess(false);
                    try {
                      await changePasswordMutation.mutateAsync({
                        userId,
                        oldPassword: passwordForm.oldPassword,
                        newPassword: passwordForm.newPassword,
                      });
                      setPasswordForm({ oldPassword: "", newPassword: "", confirmPassword: "" });
                      setIsChangePasswordOpen(false);
                      setPasswordSuccess(true);
                    } catch (err) {
                      if (err?.key === "errors.auth.sessionExpired") {
                        handleUnauthorized();
                        return;
                      }
                      setPasswordSubmitError(err);
                    }
                  }}
                  style={{ marginTop: "1.5rem" }}
                >
                  <div style={{ display: "grid", gap: "1rem", marginBottom: "1.5rem" }}>
                    <label className="field">
                      <span className="field__label">{t("changePassword.oldPassword.label")}</span>
                      <PasswordInput
                        autoComplete="current-password"
                        value={passwordForm.oldPassword}
                        onChange={(e) => {
                          setPasswordForm((cur) => ({ ...cur, oldPassword: e.target.value }));
                          if (passwordFieldErrors.oldPassword) setPasswordFieldErrors((cur) => { const n = { ...cur }; delete n.oldPassword; return n; });
                        }}
                        placeholder={t("changePassword.oldPassword.placeholder")}
                      />
                      {passwordFieldErrors.oldPassword ? <span className="form-error-text">{t(passwordFieldErrors.oldPassword)}</span> : null}
                    </label>
                    <label className="field">
                      <span className="field__label">{t("changePassword.newPassword.label")}</span>
                      <PasswordInput
                        autoComplete="new-password"
                        value={passwordForm.newPassword}
                        onChange={(e) => {
                          setPasswordForm((cur) => ({ ...cur, newPassword: e.target.value }));
                          if (passwordFieldErrors.newPassword) setPasswordFieldErrors((cur) => { const n = { ...cur }; delete n.newPassword; return n; });
                        }}
                        placeholder={t("changePassword.newPassword.placeholder")}
                      />
                      {passwordFieldErrors.newPassword ? <span className="form-error-text">{t(passwordFieldErrors.newPassword)}</span> : null}
                    </label>
                    <label className="field">
                      <span className="field__label">{t("changePassword.confirmPassword.label")}</span>
                      <PasswordInput
                        autoComplete="new-password"
                        value={passwordForm.confirmPassword}
                        onChange={(e) => {
                          setPasswordForm((cur) => ({ ...cur, confirmPassword: e.target.value }));
                          if (passwordFieldErrors.confirmPassword) setPasswordFieldErrors((cur) => { const n = { ...cur }; delete n.confirmPassword; return n; });
                        }}
                        placeholder={t("changePassword.confirmPassword.placeholder")}
                      />
                      {passwordFieldErrors.confirmPassword ? <span className="form-error-text">{t(passwordFieldErrors.confirmPassword)}</span> : null}
                    </label>
                  </div>

                  {passwordSubmitError ? (
                    <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
                      {passwordSubmitError.message ?? t(passwordSubmitError.key, passwordSubmitError.values)}
                    </div>
                  ) : null}

                  <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                    <button className="button-primary" type="submit" disabled={changePasswordMutation.isPending}>
                      {changePasswordMutation.isPending ? t("changePassword.submit.loading") : t("changePassword.submit.default")}
                    </button>
                    <button className="button-secondary" type="button" onClick={() => setIsChangePasswordOpen(false)} disabled={changePasswordMutation.isPending}>
                      {t("changePassword.cancel")}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          ) : null}

          {passwordSuccess ? (
            <div
              ref={passwordSuccessRef}
              tabIndex={-1}
              className="app-modal"
              role="dialog"
              aria-modal="true"
              aria-label={t("changePassword.success")}
            >
              <div className="app-modal__backdrop" onClick={() => setPasswordSuccess(false)} aria-hidden="true" />
              <div className="app-modal__card panel panel--padded" style={{ maxWidth: "420px", width: "90%", zIndex: 1000 }}>
                <div className="status-panel" style={{ marginBottom: "1.25rem" }}>
                  {t("changePassword.success")}
                </div>
                <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
                  <button className="button-secondary" type="button" onClick={() => setPasswordSuccess(false)}>
                    {t("legacy.profile.close")}
                  </button>
                </div>
              </div>
            </div>
          ) : null}

          {/* Centered UIKit Tabs */}
          <ul className="legacy-profile-tabs" role="tablist">
            {PROFILE_TABS.filter((tab) => {
              if (tab === "stats" || tab === "sessions") return isFriend;
              return true;
            }).map((tab) => (
              <li key={tab} className={activeTab === tab ? "active" : ""}>
                <button type="button" role="tab" aria-selected={activeTab === tab} onClick={() => setActiveTab(tab)}>
                  {t(`legacy.profile.tabs.${tab}`)}
                </button>
              </li>
            ))}
          </ul>

          {/* Profile Tab */}
          {activeTab === "profile" ? (
            <div className="legacy-profile-card">
              <div className="legacy-profile-card-header">
                <h3>{isCurrentUser ? t("legacy.profile.editProfile") : t("legacy.profile.tabs.profile")}</h3>
                {!isProfileEditing && isCurrentUser ? (
                  <button
                    type="button"
                    aria-label={t("legacy.profile.editProfile")}
                    onClick={() => { setSubmitError(null); setIsProfileEditing(true); }}
                  >
                    ✏️
                  </button>
                ) : null}
              </div>
              <UpdateUserForm
                initialValues={item}
                onSubmit={handleSubmit}
                isSubmitting={updateUserDetailMutation.isPending}
                isEditing={isProfileEditing}
                onEditingChange={setIsProfileEditing}
                submitError={submitError}
                onChangeWhileError={() => setSubmitError(null)}
                isCurrentUser={isCurrentUser}
              />
            </div>
          ) : null}

          {/* Stats Tab */}
          {activeTab === "stats" && isFriend ? (
            <ProfileStatsTab userId={userId} onUnauthorized={handleUnauthorized} />
          ) : null}

          {/* Sessions Tab */}
          {activeTab === "sessions" && isFriend ? (
            <ProfileSessionsTabs currentUserId={userId} isCurrentUser={isCurrentUser} onUnauthorized={handleUnauthorized} />
          ) : null}

          {/* Friends Tab */}
          {activeTab === "friends" ? (
            <div className="legacy-profile-card">
              <div className="legacy-profile-card-header">
                <h3>{t("friendRequests.title")}</h3>
              </div>

              {isCurrentUser ? (
                <>
                  {/* Send friend request form */}
                  <div style={{ marginBottom: "24px" }}>
                    <h4 style={{ margin: "0 0 12px", color: "#1b264f", fontSize: "1rem" }}>
                      {t("legacy.profile.friends.sendRequest")}
                    </h4>
                    <form onSubmit={handleCreateFriendRequest} style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
                      <input
                        type="email"
                        name="recipientEmail"
                        placeholder={t("legacy.profile.friends.emailPlaceholder")}
                        value={createForm.recipientEmail}
                        onChange={(e) => setCreateForm({ recipientEmail: e.target.value, error: null, success: false })}
                        style={{ flex: 1, minWidth: "200px" }}
                      />
                      <button className="filter-button filter-button-primary" type="submit" disabled={createFriendRequestMutation.isPending}>
                        {createFriendRequestMutation.isPending ? "..." : t("legacy.profile.friends.send")}
                      </button>
                    </form>
                    {createForm.error ? (
                      <div className="status-panel status-panel--error" style={{ marginTop: "10px" }}>
                        {createForm.error.message ?? t(createForm.error.key, createForm.error.values)}
                      </div>
                    ) : null}
                    {createForm.success ? (
                      <div className="status-panel" style={{ marginTop: "10px" }}>
                        {t("friendRequests.create.success")}
                      </div>
                    ) : null}
                  </div>

                  {/* Friends sub-tabs */}
                  <FriendsSubTabs
                    t={t}
                    friendsState={friendsState}
                    receivedState={receivedState}
                    sentState={sentState}
                    friendActionState={friendActionState}
                    handleFriendRequestMutation={handleFriendRequestMutation}
                    onFriendAction={handleFriendAction}
                    currentUserId={currentUserId}
                  />

                  {friendActionState.error ? (
                    <div className="status-panel status-panel--error" style={{ marginTop: "10px" }}>
                      {friendActionState.error.message ?? t(friendActionState.error.key, friendActionState.error.values)}
                    </div>
                  ) : null}
                </>
              ) : (
                /* Friends list for other users */
                <div>
                  {friendsQuery.status === "loading" ? (
                    <div className="status-panel">{t("friendRequests.loading")}</div>
                  ) : friendsQuery.status === "error" ? (
                    <div className="status-panel status-panel--error">
                      {friendsQuery.error?.message ?? t("errors.users.network")}
                    </div>
                  ) : friendsQuery.status === "empty" || !friendsQuery.items.length ? (
                    <div className="status-panel">{t("users.detail.friends.empty")}</div>
                  ) : (
                    <>
                      <div className="participants-list">
                        {friendsQuery.items.map((friend) => {
                          const displayName = buildUserDisplayName(friend, friend.mail);
                          const initials = [friend?.firstName?.[0], friend?.lastName?.[0]].filter(Boolean).join("").toUpperCase() || friend?.mail?.[0]?.toUpperCase() || "?";
                          return (
                            <article key={friend.id} className="entity-card">
                              <div className="entity-card__main">
                                <div className="entity-card__lead">
                                  <span className="identity-avatar entity-card__icon" aria-hidden="true">
                                    {initials}
                                  </span>
                                  <div>
                                    <h3 className="entity-card__title">
                                      <Link to={APP_ROUTES.userDetail(friend.id)}>
                                        {displayName}
                                      </Link>
                                    </h3>
                                    <p className="entity-card__subtitle">{friend.mail || "-"}</p>
                                  </div>
                                </div>
                                <div className="inline-meta">
                                  <Link
                                    className="button-primary button-link"
                                    to={APP_ROUTES.userDetail(friend.id)}
                                  >
                                    {t("users.card.viewDetail")}
                                  </Link>
                                </div>
                              </div>
                            </article>
                          );
                        })}
                      </div>

                      {friendsQuery.totalCount && friendsQuery.totalCount > 18 ? (
                        <div className="pager pager--spaced">
                          <div className="actions">
                            <button
                              className="button-secondary"
                              type="button"
                              onClick={() => {
                                const prevPage = friendsPage - 1;
                                const nextSearchParams = new URLSearchParams(searchParams);
                                nextSearchParams.set("friendsPage", String(prevPage));
                                setSearchParams(nextSearchParams, { replace: true });
                              }}
                              disabled={friendsPage <= 1}
                            >
                              {t("sessions.pagination.prev")}
                            </button>
                            <button
                              className="button-secondary"
                              type="button"
                              onClick={() => {
                                const nextPage = friendsPage + 1;
                                const nextSearchParams = new URLSearchParams(searchParams);
                                nextSearchParams.set("friendsPage", String(nextPage));
                                setSearchParams(nextSearchParams, { replace: true });
                              }}
                              disabled={friendsQuery.items.length < 18}
                            >
                              {t("sessions.pagination.next")}
                            </button>
                          </div>
                        </div>
                      ) : null}
                    </>
                  )}
                </div>
              )}
            </div>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

function FriendsSubTabs({ t, friendsState, receivedState, sentState, friendActionState, handleFriendRequestMutation, onFriendAction, currentUserId }) {
  const [subTab, setSubTab] = useState("friends");

  const isLoading = friendsState.status === "loading" || receivedState.status === "loading" || sentState.status === "loading";

  return (
    <>
      <ul className="uk-tab uk-tab--spaced" style={{ justifyContent: "flex-start", marginBottom: "20px" }}>
        {["friends", "pending", "sent"].map((tab) => (
          <li key={tab} className={subTab === tab ? "uk-active" : ""}>
            <button type="button" onClick={() => setSubTab(tab)}>
              {t(`friendRequests.tabs.${tab}`)}
            </button>
          </li>
        ))}
      </ul>

      {isLoading ? <div className="status-panel">{t("friendRequests.loading")}</div> : null}

      {!isLoading && subTab === "friends" ? (
        <div>
          {friendsState.items.length === 0 ? (
            <div className="status-panel">{t("friendRequests.friends.empty")}</div>
          ) : (
            <div className="participants-list">
              {friendsState.items.map((request) => {
                const isSenderCurrent = currentUserId && currentUserId === request.senderId;
                const friendUser = isSenderCurrent ? request.receiverUser : request.senderUser;
                const friendId = isSenderCurrent ? request.receiverId : request.senderId;
                return (
                  <article key={request.id} className="entity-card">
                    <div className="entity-card__main">
                      <div className="entity-card__lead">
                        <span className="identity-avatar entity-card__icon" aria-hidden="true">
                          {buildInitials(friendUser?.firstName || friendUser?.mail, "?")}
                        </span>
                        <div>
                          <h3 className="entity-card__title">
                            <Link to={APP_ROUTES.userDetail(friendId)}>
                              {buildUserDisplayName(friendUser, friendId)}
                            </Link>
                          </h3>
                          <p className="entity-card__subtitle">{friendUser?.mail || "-"}</p>
                        </div>
                      </div>
                      <div className="inline-meta">
                        <Link
                          className="button-primary button-link"
                          to={APP_ROUTES.userDetail(friendId)}
                        >
                          {t("users.card.viewDetail")}
                        </Link>
                        <button
                          className="button-secondary"
                          type="button"
                          onClick={() => onFriendAction("reject", request)}
                          disabled={handleFriendRequestMutation.isPending && friendActionState.requestId === request.id}
                        >
                        {handleFriendRequestMutation.isPending && friendActionState.requestId === request.id ? "..." : t("friendRequests.remove")}
                      </button>
                    </div>
                  </div>
                </article>
              )})}
            </div>
          )}
        </div>
      ) : null}

      {!isLoading && subTab === "pending" ? (
        <div>
          {receivedState.items.length === 0 ? (
            <div className="status-panel">{t("friendRequests.received.empty")}</div>
          ) : (
            <div className="participants-list">
              {receivedState.items.map((request) => (
                <article key={request.id} className="entity-card">
                  <div className="entity-card__main">
                    <div className="entity-card__lead">
                      <span className="identity-avatar entity-card__icon" aria-hidden="true">
                        {buildInitials(request.senderUser?.firstName || request.senderUser?.mail, "?")}
                      </span>
                      <div>
                        <h3 className="entity-card__title">{buildUserDisplayName(request.senderUser, request.senderId)}</h3>
                        <p className="entity-card__subtitle">{request.senderUser?.mail || "-"}</p>
                      </div>
                    </div>
                    <div className="inline-meta">
                      <button
                        className="button-primary"
                        type="button"
                        onClick={() => onFriendAction("accept", request)}
                        disabled={handleFriendRequestMutation.isPending && friendActionState.requestId === request.id}
                      >
                        {handleFriendRequestMutation.isPending && friendActionState.requestId === request.id ? "..." : t("friendRequests.accept")}
                      </button>
                      <button
                        className="button-secondary"
                        type="button"
                        onClick={() => onFriendAction("reject", request)}
                        disabled={handleFriendRequestMutation.isPending && friendActionState.requestId === request.id}
                      >
                        {handleFriendRequestMutation.isPending && friendActionState.requestId === request.id ? "..." : t("friendRequests.reject")}
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </div>
      ) : null}

      {!isLoading && subTab === "sent" ? (
        <div>
          {sentState.items.length === 0 ? (
            <div className="status-panel">{t("friendRequests.sent.empty")}</div>
          ) : (
            <div className="participants-list">
              {sentState.items.map((request) => {
                const receiverLabel = buildUserDisplayName(request.receiverUser, request.receiverId);
                return (
                  <article key={request.id} className="entity-card">
                    <div className="entity-card__main">
                      <div className="entity-card__lead">
                        <span className="identity-avatar entity-card__icon" aria-hidden="true">📨</span>
                        <div>
                          <h3 className="entity-card__title">{t("friendRequests.sentTo", { name: receiverLabel })}</h3>
                          <p className="entity-card__subtitle">{t("friendRequests.status.pending")}</p>
                        </div>
                      </div>
                      {request.status === "PENDING" ? (
                        <button
                          className="button-secondary"
                          type="button"
                          onClick={() => onFriendAction("reject", request)}
                          disabled={handleFriendRequestMutation.isPending && friendActionState.requestId === request.id}
                        >
                          {handleFriendRequestMutation.isPending && friendActionState.requestId === request.id ? "..." : t("friendRequests.cancel")}
                        </button>
                      ) : null}
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </div>
      ) : null}
    </>
  );
}

export default UserDetailPage;
