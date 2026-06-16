// Displays a friend-request collection and available actions.
import { useTranslation } from "react-i18next";

function FriendRequestList({
  title,
  description,
  items,
  emptyKey,
  onAccept,
  onReject,
  rejectLabel,
  isSubmitting,
  activeRequestId,
}) {
  const { t } = useTranslation();

  return (
    <section className="panel panel--padded list-page-panel">
      <div className="toolbar toolbar--start">
        <div>
          <h2 className="section-title">{title}</h2>
          <p className="helper-text">{description}</p>
        </div>
      </div>

      {items.length === 0 ? (
        <div className="status-panel">{t(emptyKey)}</div>
      ) : (
        <div className="participants-list">
          {items.map((request) => {
            const isWorking = isSubmitting && activeRequestId === request.id;

            return (
              <article key={request.id} className="participant-card">
                <div className="participant-card__identity">
                  <span className="identity-avatar participant-card__avatar" aria-hidden="true">🤝</span>
                  <div className="participant-card__main">
                    <p className="participant-card__title">{t("friendRequests.requestLabel", { id: request.id })}</p>
                    <p className="participant-card__subtitle">
                      {t("friendRequests.requestMeta", {
                        senderId: request.senderId,
                        receiverId: request.receiverId,
                        status: request.status ?? t("participants.noStatus"),
                      })}
                    </p>
                  </div>
                </div>

                {onAccept || onReject ? (
                <div className="actions">
                  {onAccept ? (
                    <button
                      className="button-primary"
                      type="button"
                      onClick={() => onAccept(request)}
                      disabled={isWorking}
                    >
                      {isWorking ? t("friendRequests.action.loading") : t("friendRequests.accept")}
                    </button>
                  ) : null}
                  {onReject ? (
                    <button
                      className="button-secondary"
                      type="button"
                      onClick={() => onReject(request)}
                      disabled={isWorking}
                    >
                      {isWorking ? t("friendRequests.action.loading") : rejectLabel || t("friendRequests.reject")}
                    </button>
                  ) : null}
                </div>
                ) : null}
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}

export default FriendRequestList;
