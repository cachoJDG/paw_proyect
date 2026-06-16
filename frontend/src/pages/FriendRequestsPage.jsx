// Friend-request management screen for the current user.
import { useCallback, useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { getStoredUserEmail, getStoredUserId } from "../data/authStorage";
import { buildUserDisplayName } from "../data/helpers/users";
import {
  buildNetworkError,
  buildRequestError,
  isNoContentStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchFriendRequests } from "../data/usersApi";
import { useAuth } from "../hooks/useAuth";
import { useCreateFriendRequestMutation } from "../hooks/useCreateFriendRequestMutation";
import { useHandleFriendRequestMutation } from "../hooks/useHandleFriendRequestMutation";
import { useNavigate } from "react-router-dom";

const FRIEND_TABS = ["friends", "pending", "sent"];
const REQUESTS_INITIAL_STATE = {
  status: "idle",
  items: [],
  error: null,
};

function shortenIdentifier(value) {
  if (!value || value.length <= 12) return value ?? "-";
  return `${value.slice(0, 8)}...${value.slice(-4)}`;
}

function FriendRequestPreviewCard({ request, currentUserId, cancelLabel, isWorking, onCancel }) {
  const receiverFallback = shortenIdentifier(request.receiverId);
  const senderFallback = shortenIdentifier(request.senderId);
  const receiverLabel = buildUserDisplayName(request.receiverUser, receiverFallback);
  const senderLabel = buildUserDisplayName(request.senderUser, senderFallback);
  const isOutgoing = request.senderId === currentUserId;

  return (
    <article className="entity-card">
      <div className="entity-card__main">
        <div className="entity-card__lead">
          <span className="identity-avatar entity-card__icon" aria-hidden="true">📨</span>
          <div>
            <h3 className="entity-card__title">{`#${request.id ?? "-"}`}</h3>
            <p className="entity-card__subtitle">
              {isOutgoing ? `Sent to ${receiverLabel}` : `Received from ${senderLabel}`}
            </p>
            <p className="entity-card__subtitle">Status: {request.status ?? "UNKNOWN"}</p>
          </div>
        </div>

        <div className="inline-meta">
          <span className="tag">{request.status ?? "UNKNOWN"}</span>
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

function FriendRequestsPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const currentUserId = getStoredUserId();
  const currentUserEmail = getStoredUserEmail();
  const [activeTab, setActiveTab] = useState("friends");
  const [actionState, setActionState] = useState({ requestId: null, error: null });
  const [createForm, setCreateForm] = useState({ recipientEmail: "", error: null, success: false });
  const [sentState, setSentState] = useState(REQUESTS_INITIAL_STATE);
  const handleFriendRequestMutation = useHandleFriendRequestMutation();
  const createFriendRequestMutation = useCreateFriendRequestMutation();
  const queryEnabled = Boolean(currentUserId || currentUserEmail);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.friendRequests } });
  }, [logout, navigate]);

  const loadFriendRequests = useCallback(async () => {
    if (!queryEnabled) {
      setSentState(REQUESTS_INITIAL_STATE);
      return;
    }

    setSentState((currentState) => ({ ...currentState, status: "loading", error: null }));

    const sentFilters = currentUserId ? { sentBy: currentUserId } : { sentByMail: currentUserEmail };

    const sentResponse = await fetchFriendRequests({ filters: sentFilters, currentUserId });

    if (isUnauthorizedStatus(sentResponse.status)) {
      handleUnauthorized();
      return;
    }

    setSentState(() => {
      if (isNoContentStatus(sentResponse.status)) {
        return { status: "empty", items: [], error: null };
      }

      if (sentResponse.status !== 200) {
        return {
          status: "error",
          items: [],
          error: buildRequestError("errors.friendRequests.requestFailed", sentResponse.status),
        };
      }

      return {
        status: sentResponse.items.length > 0 ? "success" : "empty",
        items: sentResponse.items,
        error: null,
      };
    });

    setActionState((currentState) => ({
      ...currentState,
      error: null,
    }));
  }, [currentUserEmail, currentUserId, handleUnauthorized, queryEnabled]);

  useEffect(() => {
    loadFriendRequests().catch(() => {
      setSentState({ status: "error", items: [], error: buildNetworkError("errors.friendRequests.network") });
    });
  }, [loadFriendRequests]);

  const sentItems = sentState.items;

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

      setCreateForm({ recipientEmail: "", error: null, success: true });
      setActiveTab("sent");
      await loadFriendRequests();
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
      setActionState({ requestId: request.id, error: null });
      await loadFriendRequests();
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
  const pageError = actionState.error;
  const sentError = sentStatus === "error" ? sentState.error : null;
  const isLoading = sentStatus === "loading";
  const receivedCount = 0;
  const sentCount = sentItems.length;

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
              <span className="tag">{t("friendRequests.friends.title")}</span>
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

        {createForm.error ? <div className="status-panel status-panel--error">{t(createForm.error.key, createForm.error.values)}</div> : null}
        {createForm.success ? <div className="status-panel">{t("friendRequests.create.success")}</div> : null}
      </section>

      {isLoading ? <div className="panel panel--padded list-page-panel"><div className="status-panel">{t("friendRequests.loading")}</div></div> : null}
      {pageError ? <div className="panel panel--padded list-page-panel"><div className="status-panel status-panel--error">{t(pageError.key, pageError.values)}</div></div> : null}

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

      {activeTab === "friends" ? (
        <section className="panel panel--padded list-page-panel">
          <div className="toolbar toolbar--start">
            <div>
              <h2 className="section-title">{t("friendRequests.friends.title")}</h2>
              <p className="helper-text">{t("friendRequests.friends.description")}</p>
            </div>
          </div>

          <div className="status-panel">{t("friendRequests.friends.unavailable")}</div>
        </section>
      ) : null}

      {activeTab === "pending" ? (
        <section className="panel panel--padded list-page-panel">
          <div className="toolbar toolbar--start">
            <div>
              <h2 className="section-title">{t("friendRequests.received.title")}</h2>
              <p className="helper-text">{t("friendRequests.received.description")}</p>
            </div>
          </div>

          <div className="status-panel">{t("friendRequests.pending.unavailable")}</div>
        </section>
      ) : null}

      {activeTab === "sent" && sentStatus !== "loading" ? (
        sentError ? (
          <div className="panel panel--padded list-page-panel">
            <div className="status-panel status-panel--error">{t(sentError.key, sentError.values)}</div>
          </div>
        ) : (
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
        )
      ) : null}
    </section>
  );
}

export default FriendRequestsPage;
