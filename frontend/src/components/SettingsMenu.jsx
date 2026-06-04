// Minimal settings menu for language and session actions.
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import LanguageSwitcher from "./LanguageSwitcher";

function SettingsMenu() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();

  if (!isAuthenticated) {
    return <LanguageSwitcher />;
  }

  function handleLogout() {
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }

  return (
    <details className="settings-menu">
      <summary className="settings-menu__trigger">{t("settings.trigger")}</summary>

      <div className="settings-menu__content panel">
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
