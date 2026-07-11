// Header shortcuts for settings and logout.
import { useState } from "react";
import { createPortal } from "react-dom";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";

function SettingsMenu() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();
  const [isLogoutConfirmOpen, setIsLogoutConfirmOpen] = useState(false);

  function handleOpenLogoutConfirm() {
    setIsLogoutConfirmOpen(true);
  }

  function handleCancelLogout() {
    setIsLogoutConfirmOpen(false);
  }

  function handleConfirmLogout() {
    setIsLogoutConfirmOpen(false);
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }

  if (!isAuthenticated) return null;

  return (
    <div className="settings-menu">
      <Link
        className="settings-menu__trigger"
        to={APP_ROUTES.settingsEdit}
        state={{ from: `${location.pathname}${location.search}` }}
      >
        <span className="settings-menu__trigger-avatar" aria-hidden="true">S</span>
        <span className="settings-menu__trigger-label">{t("settings.trigger")}</span>
      </Link>

      <button className="settings-menu__logout button-secondary" type="button" onClick={handleOpenLogoutConfirm}>
        {t("settings.logout")}
      </button>

      {isLogoutConfirmOpen ? createPortal(
        <div
          className="app-modal"
          role="dialog"
          aria-modal="true"
          aria-label={t("settings.logoutConfirm.title")}
        >
          <div className="app-modal__backdrop" onClick={handleCancelLogout} aria-hidden="true"></div>

          <div className="app-modal__card app-modal__card--logout-confirm panel panel--padded">
            <h2 className="section-title">{t("settings.logoutConfirm.title")}</h2>
            <p className="helper-text">{t("settings.logoutConfirm.description")}</p>

            <div className="actions filters-form__actions settings-menu__logout-confirm-actions">
              <button className="button-primary" type="button" onClick={handleConfirmLogout}>
                {t("settings.logoutConfirm.accept")}
              </button>
              <button className="button-secondary" type="button" onClick={handleCancelLogout}>
                {t("settings.logoutConfirm.cancel")}
              </button>
            </div>
          </div>
        </div>,
        document.body,
      ) : null}
    </div>
  );
}

export default SettingsMenu;
