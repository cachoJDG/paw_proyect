// Main authenticated navigation links.
import { NavLink } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";

function TopNav() {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return null;
  }

  return (
    <nav className="top-nav" aria-label={t("navigation.label")}>
      <NavLink
        className={({ isActive }) => `top-nav__link${isActive ? " top-nav__link--active" : ""}`}
        to={APP_ROUTES.sessions}
      >
        {t("navigation.sessions")}
      </NavLink>
      <NavLink
        className={({ isActive }) => `top-nav__link${isActive ? " top-nav__link--active" : ""}`}
        to={APP_ROUTES.events}
      >
        {t("navigation.events")}
      </NavLink>
      <NavLink
        className={({ isActive }) => `top-nav__link${isActive ? " top-nav__link--active" : ""}`}
        to={APP_ROUTES.users}
      >
        {t("navigation.users")}
      </NavLink>
      <NavLink
        className={({ isActive }) => `top-nav__link${isActive ? " top-nav__link--active" : ""}`}
        to={APP_ROUTES.friendRequests}
      >
        {t("navigation.friendRequests")}
      </NavLink>
    </nav>
  );
}

export default TopNav;
