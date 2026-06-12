// Shared visual shell for all routed pages.
import { Outlet } from "react-router-dom";
import { useTranslation } from "react-i18next";
import CreateSessionQuickAction from "./CreateSessionQuickAction";
import SettingsMenu from "./SettingsMenu";
import TopNav from "./TopNav";

function AppShell() {
  const { t } = useTranslation();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="app-header__brand-block">
            <div className="brand-mark" aria-hidden="true">PAW</div>
            <div className="brand">
              <p className="brand__title">{t("app.brand.title")}</p>
              <p className="brand__subtitle">{t("app.brand.subtitle")}</p>
            </div>
          </div>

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
