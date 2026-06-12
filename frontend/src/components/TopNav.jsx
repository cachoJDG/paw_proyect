// Main authenticated navigation links.
import { NavLink } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";

function TopNav() {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();

  const navItems = [
    [APP_ROUTES.sessions, t("navigation.sessions")],
    [APP_ROUTES.events, t("navigation.events")],
    [APP_ROUTES.users, t("navigation.users")],
    [APP_ROUTES.friendRequests, t("navigation.friendRequests")],
  ];

  if (!isAuthenticated) {
    return null;
  }

  return (
    <nav className="top-nav" aria-label={t("navigation.label")}>
      {navItems.map(([to, label]) => (
        <NavLink
          key={to}
          className={({ isActive }) => `top-nav__link${isActive ? " top-nav__link--active" : ""}`}
          to={to}
        >
          {label}
        </NavLink>
      ))}
    </nav>
  );
}

export default TopNav;
