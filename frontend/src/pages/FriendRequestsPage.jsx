// Friend-request management screen for the current user.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { buildUserDisplayName, buildInitials } from "../data/helpers/users";
import { useAuth } from "../hooks/useAuth";
import { useCreateFriendRequestMutation } from "../hooks/useCreateFriendRequestMutation";
import { useFriendRequestsQuery } from "../hooks/useFriendRequestsQuery";
import { useHandleFriendRequestMutation } from "../hooks/useHandleFriendRequestMutation";
import { Link, useNavigate } from "react-router-dom";

const FRIEND_TABS = ["friends", "pending", "sent"];

function shortenIdentifier(value) {
  if (!value || value.length <= 12) return value ?? "-";
  return `${value.slice(0, 8)}...${value.slice(-4)}`;
}

function FriendRequestPreviewCard({ request, currentUserId, cancelLabel, isWorking, onCancel }) {
  const { t } = useTranslation();
  const receiverFallback = shortenIdentifier(request.receiverId);
  const senderFallback = shortenIdentifier(request.senderId);
  const receiverLabel = buildUserDisplayName(request.receiverUser, receiverFallback);
  const senderLabel = buildUserDisplayName(request.senderUser, senderFallback);
  const isOutgoing = request.senderId === currentUserId;

  const subtitle = isOutgoing
    ? t("friendRequests.sentTo", { name: receiverLabel })
    : t("friendRequests.receivedFrom", { name: senderLabel });
  const statusVal = request.status?.toLowerCase() ?? "unknown";
  const localizedStatus = t(`friendRequests.status.${statusVal}`);
  const statusLabel = t("friendRequests.statusLabel", { status: localizedStatus });

  return (
    <article className="entity-card">
      <div className="entity-card__main">
        <div className="entity-card__lead">
          <span className="identity-avatar entity-card__icon" aria-hidden="true">📨</span>
          <div>
            <h3 className="entity-card__title">{`#${request.id ?? "-"}`}</h3>
            <p className="entity-card__subtitle">{subtitle}</p>
            <p className="entity-card__subtitle">{statusLabel}</p>
          </div>
        </div>

        <div className="inline-meta">
          <span className="tag">{localizedStatus}</span>
          {request.status === "PENDING" && onCancel ? (
            <button className="button-secondary" type="button" onClick={() => onCancel(request)} disabled={isWorking}>
              {isWorking ? "..." : cancelLabel}
            </button>
          ) : null}
        </div>
      </div>
    </article>
  );
}

function FriendPreviewCard({ friendRequest, removeLabel, isWorking, onRemove }) {
  const { t } = useTranslation();
  const { currentUserId } = useAuth();
  const isSenderCurrent = currentUserId && currentUserId === friendRequest.senderId;
  const friend = isSenderCurrent ? friendRequest.receiverUser : friendRequest.senderUser;
  const friendId = isSenderCurrent ? friendRequest.receiverId : friendRequest.senderId;
  const displayName = buildUserDisplayName(friend, shortenIdentifier(friendId));
  const initials = buildInitials(friend?.firstName || friend?.mail || displayName, "?");

  return (
    <article className="entity-card">
      <div className="entity-card__main">
        <div className="entity-card__lead">
          <span className="identity-avatar entity-card__icon" aria-hidden="true">
            {initials}
          </span>
          <div>
            <h3 className="entity-card__title">
              <Link to={APP_ROUTES.userDetail(friendId)}>
                {displayName}
              </Link>
            </h3>
            <p className="entity-card__subtitle">{friend?.mail || "-"}</p>
          </div>
        </div>
        <div className="inline-meta">
          <Link
            className="button-primary button-link"
            to={APP_ROUTES.userDetail(friendId)}
          >
            {t("users.card.viewDetail")}
          </Link>
          {onRemove ? (
            <button className="button-secondary" type="button" onClick={() => onRemove(friendRequest)} disabled={isWorking}>
              {isWorking ? "..." : removeLabel}
            </button>
          ) : null}
        </div>
      </div>
    </article>
  );
}

function ReceivedRequestCard({ request, isWorking, acceptLabel, rejectLabel, onAccept, onReject }) {
  const sender = request.senderUser;
  const senderId = request.senderId;
  const displayName = buildUserDisplayName(sender, shortenIdentifier(senderId));
  const initials = buildInitials(sender?.firstName || sender?.mail || displayName, "?");

  return (
    <article className="entity-card">
      <div className="entity-card__main">
        <div className="entity-card__lead">
          <span className="identity-avatar entity-card__icon" aria-hidden="true">
            {initials}
          </span>
          <div>
            <h3 className="entity-card__title">{displayName}</h3>
            <p className="entity-card__subtitle">{sender?.mail || "-"}</p>
          </div>
        </div>
        <div className="inline-meta">
          <button className="button-primary" type="button" onClick={() => onAccept(request)} disabled={isWorking}>
            {isWorking ? "..." : acceptLabel}
          </button>
          <button className="button-secondary" type="button" onClick={() => onReject(request)} disabled={isWorking}>
            {isWorking ? "..." : rejectLabel}
          </button>
        </div>
      </div>
    </article>
  );
}

function FriendRequestsPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout, currentUserId, currentUserEmail } = useAuth();
  const [activeTab, setActiveTab] = useState("friends");
  const [actionState, setActionState] = useState({ requestId: null, error: null });
  const [createForm, setCreateForm] = useState({ recipientEmail: "", error: null, success: false });
  const handleFriendRequestMutation = useHandleFriendRequestMutation();
  const createFriendRequestMutation = useCreateFriendRequestMutation();
  const queryEnabled = Boolean(currentUserId || currentUserEmail);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.friendRequests } });
  }, [logout, navigate]);

  const sentFilters = currentUserId
    ? { sentBy: currentUserId, status: "PENDING" }
    : { sentByMail: currentUserEmail, status: "PENDING" };

  const receivedFilters = currentUserId
    ? { sentTo: currentUserId, status: "PENDING" }
    : { sentToMail: currentUserEmail, status: "PENDING" };

  const friendsFilters = currentUserId
    ? { sentBy: currentUserId, status: "ACCEPTED" }
    : { sentByMail: currentUserEmail, status: "ACCEPTED" };

  const sentState = useFriendRequestsQuery({
    page: 1,
    filters: sentFilters,
    currentUserId,
    enabled: queryEnabled,
    onUnauthorized: handleUnauthorized,
  });

  const receivedState = useFriendRequestsQuery({
    page: 1,
    filters: receivedFilters,
    currentUserId,
    enabled: queryEnabled,
    onUnauthorized: handleUnauthorized,
  });

  const friendsState = useFriendRequestsQuery({
    page: 1,
    filters: friendsFilters,
    currentUserId,
    enabled: queryEnabled,
    onUnauthorized: handleUnauthorized,
  });

  const sentItems = sentState.items;
  const receivedItems = receivedState.items;
  const friendsItems = friendsState.items;

  async function handleCreateRequest(event) {
    event.preventDefault();

    if (!currentUserId || !createForm.recipientEmail.trim()) {
      return;
    }

    setCreateForm((currentForm) => ({
      ...currentForm,
      error: null,
      success: false,
    }));

    try {
      await createFriendRequestMutation.mutateAsync({
        payload: {
          senderId: currentUserId,
          recipientEmail: createForm.recipientEmail.trim(),
        },
      });

      setActionState({ requestId: null, error: null });
      setCreateForm({ recipientEmail: "", error: null, success: true });
      setActiveTab("sent");
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      setCreateForm((currentForm) => ({
        ...currentForm,
        error: requestError?.key ? requestError : { key: "errors.friendRequests.network" },
        success: false,
      }));
    }
  }

  async function handleAction(action, request) {
    setActionState({ requestId: request.id, error: null });

    try {
      await handleFriendRequestMutation.mutateAsync({ action, requestId: request.id });
      setActionState({ requestId: null, error: null });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      setActionState({
        requestId: request.id,
        error: requestError?.key ? requestError : { key: "errors.friendRequests.network" },
      });
    }
  }

  const sentStatus = sentState.status;
  const receivedStatus = receivedState.status;
  const friendsStatus = friendsState.status;

  const pageError = actionState.error || 
    (sentStatus === "error" ? sentState.error : null) ||
    (receivedStatus === "error" ? receivedState.error : null) ||
    (friendsStatus === "error" ? friendsState.error : null);

  const isLoading = sentStatus === "loading" || receivedStatus === "loading" || friendsStatus === "loading";
  const receivedCount = receivedItems.length;
  const sentCount = sentItems.length;
  const friendsCount = friendsItems.length;

  return (
    <section className="page social-scope">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <p className="list-page-hero__eyebrow">{t("navigation.friendRequests")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("friendRequests.title")}</h1>
              <p className="page__description">{t("friendRequests.description")}</p>
            </div>

            <div className="list-page-hero__actions inline-meta">
              <span className="tag">{t("friendRequests.friends.title")}: {friendsCount}</span>
              <span className="tag">{t("friendRequests.received.title")}: {receivedCount}</span>
              <span className="tag">{t("friendRequests.sent.title")}: {sentCount}</span>
            </div>
          </div>

        </div>
      </div>

      <section className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <div>
            <h2 className="section-title">{t("friendRequests.create.title")}</h2>
            <p className="helper-text">{t("friendRequests.create.description")}</p>
          </div>
        </div>

        <form className="filters-form" onSubmit={handleCreateRequest}>
          <label className="field create-friend-request__field">
            <span className="field__label">{t("friendRequests.create.emailLabel")}</span>
            <input
              name="recipientEmail"
              type="email"
              placeholder={t("friendRequests.create.emailPlaceholder")}
              value={createForm.recipientEmail}
              onChange={(event) => setCreateForm({ recipientEmail: event.target.value, error: null, success: false })}
            />
          </label>

          <div className="actions filters-form__actions">
            <button className="button-primary" type="submit" disabled={createFriendRequestMutation.isPending}>
              {createFriendRequestMutation.isPending ? t("friendRequests.create.loading") : t("friendRequests.create.action")}
            </button>
          </div>
        </form>

        {createForm.error ? <div className="status-panel status-panel--error">{createForm.error.message ?? t(createForm.error.key, createForm.error.values)}</div> : null}
        {createForm.success ? <div className="status-panel">{t("friendRequests.create.success")}</div> : null}
      </section>

      {isLoading ? <div className="panel panel--padded list-page-panel"><div className="status-panel">{t("friendRequests.loading")}</div></div> : null}
      {pageError ? <div className="panel panel--padded list-page-panel"><div className="status-panel status-panel--error">{pageError.message ?? t(pageError.key, pageError.values)}</div></div> : null}

      <section className="panel panel--padded list-page-panel">
        <div className="user-detail-tabs" role="tablist" aria-label={t("friendRequests.tabs.ariaLabel")}>
          {FRIEND_TABS.map((tab) => (
            <button
              key={tab}
              className={tab === activeTab ? "button-primary" : "button-secondary"}
              type="button"
              onClick={() => setActiveTab(tab)}
            >
              {t(`friendRequests.tabs.${tab}`)}
            </button>
          ))}
        </div>
      </section>

      {activeTab === "friends" && friendsStatus !== "loading" ? (
        <section className="panel panel--padded list-page-panel">
          <div className="toolbar toolbar--start">
            <div>
              <h2 className="section-title">{t("friendRequests.friends.title")}</h2>
              <p className="helper-text">{t("friendRequests.friends.description")}</p>
            </div>
            <span className="tag">{t("friendRequests.meta.total", { count: friendsItems.length })}</span>
          </div>

          {friendsItems.length === 0 ? (
            <div className="status-panel">{t("friendRequests.friends.empty")}</div>
          ) : (
            <div className="participants-list">
              {friendsItems.map((request) => (
                <FriendPreviewCard
                  key={request.id}
                  friendRequest={request}
                  removeLabel={t("friendRequests.remove")}
                  isWorking={handleFriendRequestMutation.isPending && actionState.requestId === request.id}
                  onRemove={(item) => handleAction("reject", item)}
                />
              ))}
            </div>
          )}
        </section>
      ) : null}

      {activeTab === "pending" && receivedStatus !== "loading" ? (
        <section className="panel panel--padded list-page-panel">
          <div className="toolbar toolbar--start">
            <div>
              <h2 className="section-title">{t("friendRequests.received.title")}</h2>
              <p className="helper-text">{t("friendRequests.received.description")}</p>
            </div>
            <span className="tag">{t("friendRequests.meta.total", { count: receivedItems.length })}</span>
          </div>

          {receivedItems.length === 0 ? (
            <div className="status-panel">{t("friendRequests.received.empty")}</div>
          ) : (
            <div className="participants-list">
              {receivedItems.map((request) => (
                <ReceivedRequestCard
                  key={request.id}
                  request={request}
                  isWorking={handleFriendRequestMutation.isPending && actionState.requestId === request.id}
                  acceptLabel={t("friendRequests.accept")}
                  rejectLabel={t("friendRequests.reject")}
                  onAccept={(item) => handleAction("accept", item)}
                  onReject={(item) => handleAction("reject", item)}
                />
              ))}
            </div>
          )}
        </section>
      ) : null}

      {activeTab === "sent" && sentStatus !== "loading" ? (
        <section className="panel panel--padded list-page-panel">
          <div className="toolbar toolbar--start">
            <div>
              <h2 className="section-title">{t("friendRequests.sent.title")}</h2>
              <p className="helper-text">{t("friendRequests.sent.description")}</p>
            </div>

            <span className="tag">{t("friendRequests.meta.total", { count: sentItems.length })}</span>
          </div>

          {sentItems.length === 0 ? (
            <div className="status-panel">{t("friendRequests.sent.empty")}</div>
          ) : (
            <div className="participants-list">
              {sentItems.map((request) => (
                <FriendRequestPreviewCard
                  key={request.id}
                  request={request}
                  currentUserId={currentUserId}
                  cancelLabel={t("friendRequests.cancel")}
                  isWorking={handleFriendRequestMutation.isPending && actionState.requestId === request.id}
                  onCancel={request.status === "PENDING" ? (item) => handleAction("reject", item) : null}
                />
              ))}
            </div>
          )}
        </section>
      ) : null}
    </section>
  );
}

export default FriendRequestsPage;
