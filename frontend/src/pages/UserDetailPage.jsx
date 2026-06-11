// Read-only user detail page for any listed user.
import { useCallback } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { buildUserDisplayName } from "../data/helpers/users";
import { useAuth } from "../hooks/useAuth";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";

function UserDetailPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const { userId } = useParams();
  const { logout } = useAuth();

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.userDetail(userId) } });
  }, [logout, navigate, userId]);

  const { status, item, error } = useUserDetailQuery({
    userId,
    enabled: Boolean(userId),
    onUnauthorized: handleUnauthorized,
  });

  const backTo = location.state?.from ?? APP_ROUTES.users;

  return (
    <section className="page">
      <div>
        <Link className="back-link" to={backTo}>{t("users.detail.back")}</Link>
      </div>

      <div className="panel panel--padded">
        {status === "loading" ? <div className="status-panel">{t("users.detail.loading")}</div> : null}
        {status === "error" || status === "not_found" ? (
          <div className="status-panel status-panel--error">{t(error.key, error.values)}</div>
        ) : null}

        {status === "success" && item ? (
          <div className="detail-grid detail-grid--single">
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">{t("users.detail.endpoint")}</span>
              </div>
              <h1 className="detail-title">{buildUserDisplayName(item, t("users.card.unknown"))}</h1>
              <p className="detail-description">{item.mail ?? t("settings.notAvailable")}</p>
            </div>

            <div className="detail-stats-grid">
              <div className="stat">
                <p className="stat__label">{t("settings.firstName")}</p>
                <p className="stat__value">{item.firstName ?? t("settings.notAvailable")}</p>
              </div>
              <div className="stat">
                <p className="stat__label">{t("settings.lastName")}</p>
                <p className="stat__value">{item.lastName ?? t("settings.notAvailable")}</p>
              </div>
              <div className="stat">
                <p className="stat__label">{t("settings.language")}</p>
                <p className="stat__value">{item.language ?? t("settings.notAvailable")}</p>
              </div>
              <div className="stat">
                <p className="stat__label">{t("settings.verified")}</p>
                <p className="stat__value">{item.verified ? t("settings.yes") : t("settings.no")}</p>
              </div>
            </div>
          </div>
        ) : null}
      </div>
    </section>
  );
}

export default UserDetailPage;
