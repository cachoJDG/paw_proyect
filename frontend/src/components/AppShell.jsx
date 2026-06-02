import { Outlet } from "react-router-dom";

function AppShell() {
  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="brand">
            <p className="brand__title">SportTrack</p>
            <p className="brand__subtitle">SPA frontend en migracion hacia API REST</p>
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
