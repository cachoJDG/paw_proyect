// Friend-request management screen for the current user.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import FriendRequestList from "../components/FriendRequestList";
import { APP_ROUTES } from "../constants/routes";
import { getStoredUserId } from "../data/authStorage";
import { useAuth } from "../hooks/useAuth";
import { useFriendRequestsQuery } from "../hooks/useFriendRequestsQuery";
import { useHandleFriendRequestMutation } from "../hooks/useHandleFriendRequestMutation";
import { useNavigate } from "react-router-dom";

function FriendRequestsPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const currentUserId = getStoredUserId();
  const [actionState, setActionState] = useState({ requestId: null, error: null });
  const handleFriendRequestMutation = useHandleFriendRequestMutation();

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.friendRequests } });
  }, [logout, navigate]);

  const receivedQuery = useFriendRequestsQuery({
    currentUserId,
    enabled: Boolean(currentUserId),
    filters: { sentTo: currentUserId, status: "PENDING" },
    onUnauthorized: handleUnauthorized,
  });

  const sentQuery = useFriendRequestsQuery({
    currentUserId,
    enabled: Boolean(currentUserId),
    filters: { sentBy: currentUserId, status: "PENDING" },
    onUnauthorized: handleUnauthorized,
  });

  async function handleAction(action, request) {
    setActionState({ requestId: request.id, error: null });

    try {
      await handleFriendRequestMutation.mutateAsync({ action, requestId: request.id });
      setActionState({ requestId: request.id, error: null });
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

  const receivedStatus = receivedQuery.status;
  const sentStatus = sentQuery.status;
  const pageError = receivedStatus === "error" ? receivedQuery.error : sentStatus === "error" ? sentQuery.error : actionState.error;
  const isLoading = receivedStatus === "loading" || sentStatus === "loading";

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <h1 className="page__title">{t("friendRequests.title")}</h1>
          <p className="page__description">{t("friendRequests.description")}</p>
        </div>
      </div>

      {isLoading ? <div className="status-panel">{t("friendRequests.loading")}</div> : null}
      {pageError ? <div className="status-panel status-panel--error">{t(pageError.key, pageError.values)}</div> : null}

      {receivedStatus !== "loading" ? (
        <FriendRequestList
          title={t("friendRequests.received.title")}
          description={t("friendRequests.received.description")}
          items={receivedQuery.items}
          emptyKey="friendRequests.received.empty"
          onAccept={(request) => handleAction("accept", request)}
          onReject={(request) => handleAction("reject", request)}
          isSubmitting={handleFriendRequestMutation.isPending}
          activeRequestId={actionState.requestId}
        />
      ) : null}

      {sentStatus !== "loading" ? (
        <FriendRequestList
          title={t("friendRequests.sent.title")}
          description={t("friendRequests.sent.description")}
          items={sentQuery.items}
          emptyKey="friendRequests.sent.empty"
          onReject={(request) => handleAction("reject", request)}
          isSubmitting={handleFriendRequestMutation.isPending}
          activeRequestId={actionState.requestId}
        />
      ) : null}
    </section>
  );
}

export default FriendRequestsPage;
