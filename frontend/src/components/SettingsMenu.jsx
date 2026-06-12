// Header shortcuts for settings, locale, and logout.
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import LanguageSwitcher from "./LanguageSwitcher";

function SettingsMenu() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();

  function handleLogout() {
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }

  if (!isAuthenticated) {
    return <LanguageSwitcher />;
  }

  return (
    <div className="settings-menu">
      <LanguageSwitcher />

      <Link
        className="settings-menu__trigger"
        to={APP_ROUTES.settingsEdit}
        state={{ from: `${location.pathname}${location.search}` }}
      >
        <span className="settings-menu__trigger-avatar" aria-hidden="true">S</span>
        <span className="settings-menu__trigger-label">{t("settings.trigger")}</span>
      </Link>

      <button className="settings-menu__logout button-secondary" type="button" onClick={handleLogout}>
        {t("settings.logout")}
      </button>
    </div>
  );
}

export default SettingsMenu;
