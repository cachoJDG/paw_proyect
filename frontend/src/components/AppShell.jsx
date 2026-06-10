// Shared visual shell for all routed pages.
import { NavLink, Outlet } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import SettingsMenu from "./SettingsMenu";

function AppShell() {
  const { t } = useTranslation();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="app-header__main">
            <div className="brand">
              <p className="brand__title">{t("app.brand.title")}</p>
              <p className="brand__subtitle">{t("app.brand.subtitle")}</p>
            </div>

            <nav className="app-nav" aria-label={t("app.nav.label")}>
              <NavLink
                className={({ isActive }) => `app-nav__link${isActive ? " app-nav__link--active" : ""}`}
                to={APP_ROUTES.sessions}
              >
                {t("app.nav.sessions")}
              </NavLink>
              <NavLink
                className={({ isActive }) => `app-nav__link${isActive ? " app-nav__link--active" : ""}`}
                to={APP_ROUTES.events}
              >
                {t("app.nav.events")}
              </NavLink>
            </nav>
          </div>
          <SettingsMenu />
        </div>
      </header>

      <main className="app-main">
        <Outlet />
      </main>
    </div>
  );
}

export default AppShell;
