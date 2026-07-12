// Page for editing the current user profile details.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate } from "react-router-dom";
import ProfileSessionsTabs from "../components/ProfileSessionsTabs";
import UpdateUserForm from "../components/UpdateUserForm";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useUpdateUserDetailMutation } from "../hooks/useUpdateUserDetailMutation";
import { useUserDetailQuery } from "../hooks/useUserDetailQuery";

function SettingsEditPage() {
  const { t, i18n } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { logout, currentUserId: userId } = useAuth();
  const updateUserDetailMutation = useUpdateUserDetailMutation();
  const [submitError, setSubmitError] = useState(null);
  const [isProfileEditing, setIsProfileEditing] = useState(false);
  const backTo = location.state?.from ?? APP_ROUTES.sessions;

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.settingsEdit } });
  }, [logout, navigate]);

  const { status, item, error } = useUserDetailQuery({
    userId,
    enabled: Boolean(userId),
    onUnauthorized: handleUnauthorized,
  });

  async function handleSubmit(payload) {
    try {
      const updatedUser = await updateUserDetailMutation.mutateAsync({ userId, payload });
      if (updatedUser.language && updatedUser.language !== i18n.resolvedLanguage) {
        await i18n.changeLanguage(updatedUser.language);
      }
      setIsProfileEditing(false);
      return updatedUser;
    } catch (updateError) {
      if (updateError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      setSubmitError(updateError?.key ? updateError : { key: "errors.userUpdate.network" });
    }
  }

  return (
    <section className="page social-scope">
      <div className="list-page-hero settings-page-hero">
        <div className="list-page-hero__content">
          <div className="page__eyebrow">
            <Link className="back-link" to={backTo}>{t("settingsEdit.back")}</Link>
          </div>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <p className="list-page-hero__eyebrow">{t("settings.title")}</p>
              <h1 className="page__title">{t("settingsEdit.title")}</h1>
              <p className="page__description">{t("settingsEdit.description")}</p>
            </div>

          </div>
        </div>
      </div>

      <div className="panel panel--padded settings-edit-page detail-section-card">
        <div className="toolbar toolbar--between">
          <div>
            <h2 className="section-title">{t("settings.profile")}</h2>
            <p className="helper-text">{t("settingsEdit.description")}</p>
          </div>
          {status === "success" && item && !isProfileEditing ? (
            <button
              className="button-primary"
              type="button"
              onClick={() => {
                setSubmitError(null);
                setIsProfileEditing(true);
              }}
            >
              <span aria-hidden="true">✏</span> {t("userUpdate.edit")}
            </button>
          ) : null}
        </div>

        {status === "loading" ? <div className="status-panel">{t("settings.loading")}</div> : null}
        {status === "error" ? <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div> : null}
        {status === "not_found" ? <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div> : null}

        {status === "success" && item ? (
          <UpdateUserForm
            initialValues={item}
            onSubmit={handleSubmit}
            isSubmitting={updateUserDetailMutation.isPending}
            isEditing={isProfileEditing}
            onEditingChange={setIsProfileEditing}
            submitError={submitError}
            onChangeWhileError={() => setSubmitError(null)}
          />
        ) : null}
      </div>

      <ProfileSessionsTabs currentUserId={userId} onUnauthorized={handleUnauthorized} />
    </section>
  );
}

export default SettingsEditPage;
