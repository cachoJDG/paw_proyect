// Compact user card with friend-request action.
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { buildUserDisplayName } from "../data/helpers/users";

function UserCard({ user, isCurrentUser, isSubmitting, actionError, onSendFriendRequest }) {
  const { t } = useTranslation();

  return (
    <article className="entity-card">
      <div className="entity-card__main">
        <div>
          <h3 className="entity-card__title">{buildUserDisplayName(user, t("users.card.unknown"))}</h3>
          <p className="entity-card__subtitle">{user.mail ?? t("settings.notAvailable")}</p>
        </div>

        <div className="inline-meta">
          {user.id ? <span className="tag">{user.id}</span> : null}
          {user.id ? (
            <Link className="button-secondary button-link" to={APP_ROUTES.userDetail(user.id)}>
              {t("users.card.viewDetail")}
            </Link>
          ) : null}
        </div>
      </div>

      <div className="entity-card__actions">
        {isCurrentUser ? <span className="tag">{t("users.card.currentUser")}</span> : null}
        {!isCurrentUser && user.mail ? (
          <button
            className="button-primary"
            type="button"
            onClick={() => onSendFriendRequest(user)}
            disabled={isSubmitting}
          >
            {isSubmitting ? t("friendRequests.create.loading") : t("friendRequests.create.action")}
          </button>
        ) : null}
      </div>

      {actionError ? <div className="status-panel status-panel--error">{t(actionError.key, actionError.values)}</div> : null}
    </article>
  );
}

export default UserCard;
