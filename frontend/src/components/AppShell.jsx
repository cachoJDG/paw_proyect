// Shared visual shell for all routed pages.
import { Outlet } from "react-router-dom";
import { useTranslation } from "react-i18next";
import SettingsMenu from "./SettingsMenu";
import TopNav from "./TopNav";

function AppShell() {
  const { t } = useTranslation();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="brand">
            <p className="brand__title">{t("app.brand.title")}</p>
            <p className="brand__subtitle">{t("app.brand.subtitle")}</p>
          </div>

          <TopNav />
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
