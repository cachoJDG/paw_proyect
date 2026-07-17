// Tabbed sessions panel embedded in the profile/settings page.
// Each tab activates one of the personal session filters (friends, requests, invitations).
import { useState } from "react";
import { useTranslation } from "react-i18next";
import SessionCard from "./SessionCard";
import { DEFAULT_SESSION_FILTERS } from "../data/sessionSearch";
import { useSessionsQuery } from "../hooks/useSessionsQuery";

const TABS = ["friends", "requests", "invitations"];

function buildTabFilters(tab, currentUserId) {
  return {
    ...DEFAULT_SESSION_FILTERS,
    friendsOf: tab === "friends" ? currentUserId : "",
    withRequestsFrom: tab === "requests" ? currentUserId : "",
    withInvitationsTo: tab === "invitations" ? currentUserId : "",
  };
}

function ProfileSessionsTabs({ currentUserId, isCurrentUser = true, onUnauthorized }) {
  const { t } = useTranslation();
  const [activeTab, setActiveTab] = useState(TABS[0]);

  const filters = isCurrentUser
    ? buildTabFilters(activeTab, currentUserId)
    : { ...DEFAULT_SESSION_FILTERS, joinedBy: currentUserId };

  const { status, items, error } = useSessionsQuery({
    page: 1,
    filters,
    onUnauthorized,
  });

  if (!currentUserId) {
    return null;
  }

  return (
    <div className="panel panel--padded detail-section-card">
      <div className="toolbar toolbar--start">
        <div>
          <h2 className="section-title">
            {isCurrentUser ? t("profile.sessions.title") : t("users.detail.sections.joinedSessionsTitle", { defaultValue: "Joined Groups" })}
          </h2>
          <p className="helper-text">
            {isCurrentUser ? t("profile.sessions.description") : t("users.detail.sections.joinedSessionsDesc", { defaultValue: "Groups this user participates in." })}
          </p>
        </div>
      </div>

      {isCurrentUser ? (
        <ul className="uk-tab uk-tab--spaced" role="tablist" aria-label={t("profile.sessions.title")}>
          {TABS.map((tab) => (
            <li key={tab} className={activeTab === tab ? "uk-active" : ""}>
              <button
                type="button"
                role="tab"
                aria-selected={activeTab === tab}
                onClick={() => setActiveTab(tab)}
              >
                {t(`profile.sessions.tabs.${tab}`)}
              </button>
            </li>
          ))}
        </ul>
      ) : null}

      {status === "loading" ? (
        <div className="status-panel">{t("sessions.loading")}</div>
      ) : null}

      {status === "error" ? (
        <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
      ) : null}

      {status === "empty" ? (
        <div className="status-panel">
          {isCurrentUser
            ? t(`profile.sessions.empty.${activeTab}`)
            : t("users.detail.sections.joinedSessionsEmpty", { defaultValue: "This user has not joined any groups yet." })}
        </div>
      ) : null}

      {status === "success" ? (
        <div className="sessions-grid">
          {items.map((session) => (
            <SessionCard key={session.id ?? session.links?.self} session={session} />
          ))}
        </div>
      ) : null}
    </div>
  );
}

export default ProfileSessionsTabs;
