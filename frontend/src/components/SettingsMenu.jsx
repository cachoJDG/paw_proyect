// Opens the settings details menu and loads the current user data lazily.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { getStoredUserId } from "../data/authStorage";
import { useAuth } from "../hooks/useAuth";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import LanguageSwitcher from "./LanguageSwitcher";

function buildDisplayName(item, t) {
  if (!item) return t("settings.notAvailable");

  const fullName = [item.firstName, item.lastName].filter(Boolean).join(" ").trim();
  return fullName || item.mail || t("settings.notAvailable");
}

function buildUserInitials(item, fallback) {
  const initials = [item?.firstName?.[0], item?.lastName?.[0]].filter(Boolean).join("").toUpperCase();
  if (initials) return initials;

  return item?.mail?.[0]?.toUpperCase() ?? fallback;
}

function SettingsMenu() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();
  const [isOpen, setIsOpen] = useState(false);
  const userId = getStoredUserId();

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }, [logout, navigate]);

  const { status, item, error } = useUserDetailQuery({
    userId,
    enabled: isOpen && Boolean(userId),
    onUnauthorized: handleUnauthorized,
  });

  if (!isAuthenticated) {
    return <LanguageSwitcher />;
  }

  const displayName = buildDisplayName(item, t);
  const displayInitials = buildUserInitials(item, "?");

  function handleLogout() {
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }

  return (
    <details className="settings-menu" open={isOpen} onToggle={(event) => setIsOpen(event.currentTarget.open)}>
      <summary className="settings-menu__trigger">
        <span className="settings-menu__trigger-avatar" aria-hidden="true">{displayInitials}</span>
        <span className="settings-menu__trigger-label">{t("settings.trigger")}</span>
      </summary>

      <div className="settings-menu__content panel">
        <div className="settings-menu__section">
          <p className="settings-menu__label">{t("settings.profile")}</p>

          {status === "loading" ? <div className="status-panel">{t("settings.loading")}</div> : null}

          {status === "error" || status === "not_found"
            ? <div className="status-panel status-panel--error">{t(error.key, error.values)}</div>
            : null}

          {status === "success" && item ? (
            <div className="settings-menu__profile">
              <div className="settings-menu__profile-head">
                <div className="settings-menu__profile-main">
                  <p className="settings-menu__name">{displayName}</p>
                  <p className="settings-menu__mail">{item.mail ?? t("settings.notAvailable")}</p>
                </div>

                <Link
                  className="settings-menu__edit-link"
                  to={APP_ROUTES.settingsEdit}
                  state={{ from: `${location.pathname}${location.search}` }}
                  aria-label={t("settings.edit")}
                  title={t("settings.edit")}
                >
                  ✎
                </Link>
              </div>

              <div className="settings-menu__stats">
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
                  <p className="stat__label">{t("settings.accountType")}</p>
                  <p className="stat__value">{item.guest ? t("settings.guestUser") : t("settings.registeredUser")}</p>
                </div>
              </div>

              <div className="inline-meta">
                <span className="tag">{t("settings.verified")}: {item.verified ? t("settings.yes") : t("settings.no")}</span>
                <span className="tag">{t("settings.guest")}: {item.guest ? t("settings.yes") : t("settings.no")}</span>
              </div>
            </div>
          ) : null}
        </div>

        <div className="settings-menu__section">
          <p className="settings-menu__label">{t("settings.navigation")}</p>
          <div className="settings-menu__links">
            <Link className="button-secondary button-link" to={APP_ROUTES.users}>{t("navigation.users")}</Link>
            <Link className="button-secondary button-link" to={APP_ROUTES.friendRequests}>{t("navigation.friendRequests")}</Link>
          </div>
        </div>

        <div className="settings-menu__section">
          <p className="settings-menu__label">{t("settings.language")}</p>
          <LanguageSwitcher />
        </div>

        <div className="settings-menu__section">
          <button className="button-secondary settings-menu__logout" type="button" onClick={handleLogout}>
            {t("settings.logout")}
          </button>
        </div>
      </div>
    </details>
  );
}

export default SettingsMenu;
