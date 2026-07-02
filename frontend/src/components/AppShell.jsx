// Shared visual shell for all routed pages.
import { Link, Outlet } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import logoUrl from "../assets/branding/logo.png";
import CreateSessionQuickAction from "./CreateSessionQuickAction";
import SettingsMenu from "./SettingsMenu";
import TopNav from "./TopNav";

function AppShell() {
  const { t } = useTranslation();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <Link className="app-header__brand-block" to={APP_ROUTES.sessions}>
            <img className="brand-mark" src={logoUrl} alt="" aria-hidden="true" />
            <div className="brand">
              <p className="brand__title">{t("app.brand.title")}</p>
              <p className="brand__subtitle">{t("app.brand.subtitle")}</p>
            </div>
          </Link>

          <div className="app-header__actions">
            <TopNav />
            <CreateSessionQuickAction />
            <SettingsMenu />
          </div>
        </div>
      </header>

      <main className="app-main">
        <Outlet />
      </main>
    </div>
  );
}

export default AppShell;
