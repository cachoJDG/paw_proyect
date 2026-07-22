// Header shortcuts for settings and logout.
import { useEffect, useState } from "react";
import { createPortal } from "react-dom";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { buildInitials } from "../data/helpers/users";
import { useAuth } from "../hooks/useAuth";
import { useModalDismiss } from "../hooks/useModalDismiss";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";
import RawImage from "./RawImage";

function buildProfileInitial(user) {
  return buildInitials(user?.firstName || user?.mail, "P");
}

function SettingsMenu() {
  const { t, i18n } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout, currentUserId } = useAuth();
  const [isLogoutConfirmOpen, setIsLogoutConfirmOpen] = useState(false);
  const userState = useUserDetailQuery({
    userId: currentUserId,
    enabled: Boolean(isAuthenticated && currentUserId),
  });
  const currentUser = userState.status === "success" ? userState.item : null;
  const profileImageId = extractPositiveIntegerFromLink(currentUser?.links?.Image);
  const profileInitial = buildProfileInitial(currentUser);

  useEffect(() => {
    if (currentUser?.language && currentUser.language !== i18n.resolvedLanguage) {
      i18n.changeLanguage(currentUser.language);
    }
  }, [currentUser?.language, i18n]);

  function handleOpenLogoutConfirm() {
    setIsLogoutConfirmOpen(true);
  }

  function handleCancelLogout() {
    setIsLogoutConfirmOpen(false);
  }

  const logoutModalRef = useModalDismiss(isLogoutConfirmOpen, handleCancelLogout);

  function handleConfirmLogout() {
    setIsLogoutConfirmOpen(false);
    logout();
    navigate(APP_ROUTES.login, { replace: true });
  }

  const AUTH_PATHS = [
    APP_ROUTES.login,
    APP_ROUTES.register,
    APP_ROUTES.forgotPassword,
    APP_ROUTES.resetPassword,
    APP_ROUTES.verifyEmail,
  ];
  const isOnAuthPage = AUTH_PATHS.some((p) => location.pathname.startsWith(p));

  if (!isAuthenticated) {
    if (isOnAuthPage) return null;
    return (
      <div className="settings-menu">
        <Link className="settings-menu__guest-action settings-menu__logout button-secondary" to={APP_ROUTES.login}>
          {t("login.submit")}
        </Link>
        <Link className="settings-menu__guest-action settings-menu__logout button-secondary" to={APP_ROUTES.register}>
          {t("register.submit")}
        </Link>
      </div>
    );
  }

  return (
    <div className="settings-menu">
      <Link
        className="settings-menu__trigger"
        to={APP_ROUTES.userDetail(currentUserId)}
        state={{ from: `${location.pathname}${location.search}` }}
      >
        <RawImage
          imageId={profileImageId}
          alt=""
          className="settings-menu__trigger-avatar settings-menu__trigger-avatar--image"
          fallback={<span className="settings-menu__trigger-avatar" aria-hidden="true">{profileInitial}</span>}
        />
        <span className="settings-menu__trigger-label">{t("settings.trigger")}</span>
      </Link>

      <button className="settings-menu__logout button-secondary" type="button" onClick={handleOpenLogoutConfirm}>
        {t("settings.logout")}
      </button>

      {isLogoutConfirmOpen ? createPortal(
        <div
          ref={logoutModalRef}
          tabIndex={-1}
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
