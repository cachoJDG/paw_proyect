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

function ProfileSessionsTabs({ currentUserId, onUnauthorized }) {
  const { t } = useTranslation();
  const [activeTab, setActiveTab] = useState(TABS[0]);

  const filters = buildTabFilters(activeTab, currentUserId);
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
          <h2 className="section-title">{t("profile.sessions.title")}</h2>
          <p className="helper-text">{t("profile.sessions.description")}</p>
        </div>
      </div>

      <div className="group-scope-switch">
        <div className="group-scope-tabs" role="tablist" aria-label={t("profile.sessions.title")}>
          {TABS.map((tab) => (
            <button
              key={tab}
              type="button"
              role="tab"
              aria-selected={activeTab === tab}
              className={`group-scope-tabs__button ${activeTab === tab ? "group-scope-tabs__button--active" : ""}`.trim()}
              onClick={() => setActiveTab(tab)}
            >
              {t(`profile.sessions.tabs.${tab}`)}
            </button>
          ))}
        </div>
      </div>

      {status === "loading" ? (
        <div className="status-panel">{t("sessions.loading")}</div>
      ) : null}

      {status === "error" ? (
        <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
      ) : null}

      {status === "empty" ? (
        <div className="status-panel">{t(`profile.sessions.empty.${activeTab}`)}</div>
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
