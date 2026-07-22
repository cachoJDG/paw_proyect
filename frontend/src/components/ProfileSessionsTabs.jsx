// Tabbed sessions panel embedded in the profile/settings page.
// Each tab activates one of the personal session filters (friends, requests, invitations).
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { useQueryClient } from "@tanstack/react-query";
import SessionCard from "./SessionCard";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { DEFAULT_SESSION_FILTERS, getSessionsPageFromLink } from "../data/sessionSearch";
import { useHandleSessionParticipationMutation } from "../hooks/useHandleSessionParticipationMutation";
import { useSessionsQuery } from "../hooks/useSessionsQuery";

const TABS = ["friends", "requests", "invitations"];
const JOINED_TAB = "joined";
const MAX_VISIBLE_PAGES = 5;
const PROFILE_SESSIONS_PAGE_SIZE = 12;

function buildVisiblePages(page, totalPages) {
  if (!totalPages || totalPages < 1) {
    return [];
  }

  const visiblePageCount = Math.min(totalPages, MAX_VISIBLE_PAGES);
  const startPage = Math.min(
    Math.max(page - Math.floor(visiblePageCount / 2), 1),
    totalPages - visiblePageCount + 1,
  );

  return Array.from({ length: visiblePageCount }, (_, index) => startPage + index);
}

function buildTabFilters(tab, currentUserId) {
  return {
    ...DEFAULT_SESSION_FILTERS,
    pageSize: PROFILE_SESSIONS_PAGE_SIZE,
    friendsOf: tab === "friends" ? currentUserId : "",
    withRequestsFrom: tab === "requests" ? currentUserId : "",
    withInvitationsTo: tab === "invitations" ? currentUserId : "",
  };
}

function ProfileSessionsTabs({ currentUserId, isCurrentUser = true, onUnauthorized }) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const handleParticipationMutation = useHandleSessionParticipationMutation();
  const [processingInvitationId, setProcessingInvitationId] = useState(null);
  const [activeTab, setActiveTab] = useState(TABS[0]);
  const [pagesByTab, setPagesByTab] = useState({
    friends: 1,
    requests: 1,
    invitations: 1,
    [JOINED_TAB]: 1,
  });

  useEffect(() => {
    setActiveTab(TABS[0]);
    setPagesByTab({
      friends: 1,
      requests: 1,
      invitations: 1,
      [JOINED_TAB]: 1,
    });
  }, [currentUserId, isCurrentUser]);

  const filters = isCurrentUser
    ? buildTabFilters(activeTab, currentUserId)
    : { ...DEFAULT_SESSION_FILTERS, pageSize: PROFILE_SESSIONS_PAGE_SIZE, joinedBy: currentUserId };
  const pageKey = isCurrentUser ? activeTab : JOINED_TAB;
  const page = pagesByTab[pageKey] ?? 1;

  const { status, items, links, totalCount, error } = useSessionsQuery({
    page,
    filters,
    onUnauthorized,
  });
  const totalPages = totalCount && filters.pageSize
    ? Math.max(1, Math.ceil(totalCount / filters.pageSize))
    : getSessionsPageFromLink(links.last) ?? (status === "success" ? page : null);
  const visiblePages = buildVisiblePages(page, totalPages);
  const shouldShowPagination = status === "success" && totalPages > 1;

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    setPagesByTab((current) => ({
      ...current,
      [pageKey]: nextPage,
    }));
  }

  function goToLink(rel) {
    goToPage(getSessionsPageFromLink(links[rel]));
  }

  async function resolveInvitation(session, status) {
    if (processingInvitationId) return;

    setProcessingInvitationId(session.id);

    try {
      await handleParticipationMutation.mutateAsync({
        sessionId: session.id,
        userId: currentUserId,
        status,
      });
      await queryClient.invalidateQueries({ queryKey: ["sessions"] });
    } catch (mutationError) {
      if (mutationError?.key === "errors.auth.sessionExpired") {
        onUnauthorized?.();
        return;
      }

      alert(mutationError?.message ?? t(mutationError?.key ?? "errors.sessionRequests.network", mutationError?.values));
    } finally {
      setProcessingInvitationId(null);
    }
  }

  const showInvitationActions = isCurrentUser && activeTab === "invitations";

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
            <SessionCard
              key={session.id ?? session.links?.self}
              session={session}
              isPendingInScope={isCurrentUser && activeTab === "requests"}
              invitationActions={showInvitationActions ? {
                onAccept: () => resolveInvitation(session, PARTICIPATION_STATUS.accepted),
                onReject: () => resolveInvitation(session, PARTICIPATION_STATUS.rejected),
                isProcessing: processingInvitationId === session.id,
              } : undefined}
            />
          ))}
        </div>
      ) : null}

      {shouldShowPagination ? (
        <div className="pager pager--spaced">
          <div className="actions">
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("prev")}
              disabled={!links.prev}
            >
              {t("sessions.pagination.prev")}
            </button>
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("next")}
              disabled={!links.next}
            >
              {t("sessions.pagination.next")}
            </button>
          </div>

          {visiblePages.length > 0 ? (
            <div className="pager__pages" aria-label={t("sessions.pagination.pages")}>
              {visiblePages.map((visiblePage) => {
                const isCurrentPage = visiblePage === page;

                return (
                  <button
                    key={visiblePage}
                    className={`button-secondary pager__page ${isCurrentPage ? "pager__page--active" : ""}`.trim()}
                    type="button"
                    onClick={() => goToPage(visiblePage)}
                    disabled={isCurrentPage}
                    aria-current={isCurrentPage ? "page" : undefined}
                  >
                    {visiblePage}
                  </button>
                );
              })}
            </div>
          ) : null}

          <div className="inline-meta">
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("first")}
              disabled={!links.first}
            >
              {t("sessions.pagination.first")}
            </button>
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("last")}
              disabled={!links.last}
            >
              {t("sessions.pagination.last")}
            </button>
          </div>
        </div>
      ) : null}
    </div>
  );
}

export default ProfileSessionsTabs;
