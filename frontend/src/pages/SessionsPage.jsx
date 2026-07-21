// Sessions list page with filters and pagination.
import { useCallback, useState } from "react";
import { createPortal } from "react-dom";
import { useTranslation } from "react-i18next";
import { useLocation, useNavigate, useSearchParams } from "react-router-dom";
import SessionsFilters from "../components/SessionsFilters";
import CreateSessionForm from "../components/CreateSessionForm";
import { APP_ROUTES } from "../constants/routes";
import {
  buildSessionFiltersFromSearchParams,
  buildSessionsSearchParams,
  getSessionsPageFromLink,
  getSessionsPageFromSearchParams,
  getSessionScopeFromSearchParams,
  SESSION_SCOPE,
} from "../data/sessionSearch";
import SessionCard from "../components/SessionCard";
import { useAuth } from "../hooks/useAuth";
import { useSessionsQuery } from "../hooks/useSessionsQuery";
import { useCreateSessionMutation } from "../hooks/useCreateSessionMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";

const MAX_VISIBLE_PAGES = 5;

function buildScopedFilters(filters, scope, currentUserId) {
  return {
    ...filters,
    ownedBy: scope === SESSION_SCOPE.mine ? (currentUserId ?? "") : "",
    joinedBy: scope === SESSION_SCOPE.joined ? (currentUserId ?? "") : "",
  };
}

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

function SessionsPage() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { logout, currentUserId } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const [filtersOpen, setFiltersOpen] = useState(false);
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const createSessionMutation = useCreateSessionMutation();

  const page = getSessionsPageFromSearchParams(searchParams);
  const filters = buildSessionFiltersFromSearchParams(searchParams);
  const scope = getSessionScopeFromSearchParams(searchParams);
  const scopedFilters = buildScopedFilters(filters, scope, currentUserId);

  const hasActiveFilters = Boolean(
    filters.groupName
    || filters.location
    || filters.startDate
    || filters.endDate
    || filters.sport
    || filters.isPrivate,
  );

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessions } });
  }, [logout, navigate]);

  const { status, items, links, totalCount, error } = useSessionsQuery({
    page,
    filters: scopedFilters,
    onUnauthorized: handleUnauthorized,
  });

  const totalPages = totalCount && filters.pageSize
    ? Math.max(1, Math.ceil(totalCount / filters.pageSize))
    : getSessionsPageFromLink(links.last) ?? (status === "success" ? page : null);
  const visiblePages = buildVisiblePages(page, totalPages);

  function updateSearchParams(nextValues) {
    setSearchParams(buildSessionsSearchParams(nextValues));
  }

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    updateSearchParams({ page: nextPage, filters, scope });
  }

  function goToLink(rel) {
    goToPage(getSessionsPageFromLink(links[rel]));
  }

  function handleApplyFilters(nextFilters) {
    updateSearchParams({
      page: 1,
      filters: nextFilters,
      scope,
    });
  }

  function handleResetFilters() {
    updateSearchParams({
      page: 1,
      filters: buildSessionFiltersFromSearchParams(new URLSearchParams()),
      scope,
    });
  }

  function handleScopeChange(nextScope) {
    updateSearchParams({
      page: 1,
      filters,
      scope: nextScope,
    });
  }

  function handleCreateGroupClick() {
    if (!currentUserId) {
      navigate(APP_ROUTES.login, { state: { from: APP_ROUTES.sessions } });
    } else {
      setIsCreateModalOpen(true);
    }
  }

  function handleCloseCreateModal() {
    setSubmitError(null);
    setIsCreateModalOpen(false);
  }

  const createModalRef = useModalDismiss(isCreateModalOpen, handleCloseCreateModal);

  async function handleCreateSubmit(payload) {
    setSubmitError(null);
    try {
      const createdSession = await createSessionMutation.mutateAsync(payload);
      setIsCreateModalOpen(false);
      navigate(APP_ROUTES.sessionDetail(createdSession.id), {
        replace: true,
        state: { from: APP_ROUTES.sessions },
      });
    } catch (createError) {
      if (createError?.key === "errors.auth.sessionExpired") {
        logout();
        navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessions } });
        return;
      }
      setSubmitError(createError?.key ? createError : { key: "errors.sessionCreate.network" });
    }
  }

  const createModal = isCreateModalOpen
    ? createPortal(
        <div
          ref={createModalRef}
          tabIndex={-1}
          className="app-modal"
          role="dialog"
          aria-modal="true"
          aria-label={t("sessionCreate.title")}
        >
          <div className="app-modal__backdrop" onClick={handleCloseCreateModal} aria-hidden="true"></div>

          <div className="app-modal__card panel panel--padded create-session-panel">
            <div className="toolbar">
              <div>
                <h2 className="section-title">{t("sessionCreate.title")}</h2>
                <p className="helper-text">{t("sessionCreate.description")}</p>
              </div>
            </div>

            <CreateSessionForm
              onSubmit={handleCreateSubmit}
              onCancel={handleCloseCreateModal}
              isSubmitting={createSessionMutation.isPending}
              submitError={submitError}
              onChangeWhileError={() => setSubmitError(null)}
            />
          </div>
        </div>,
        document.body,
      )
    : null;

  return (
    <section className="page" style={{ padding: 0 }}>
      {/* Hero Welcome Section */}
      <div className="hero-section">
        <div className="hero-content">
          <h1 className="hero-title">{t("legacy.landing.welcome.title")}</h1>
          <p className="hero-subtitle">{t("legacy.landing.welcome.subtitle")}</p>

          <div className="hero-options">
            <div className="option-card">
              <div className="option-content">
                <h3>{t("legacy.landing.create.title")}</h3>
                <p>{t("legacy.landing.create.description")}</p>
                <button
                  className="create-button primary-color"
                  type="button"
                  onClick={handleCreateGroupClick}
                >
                  {t("legacy.landing.create.button")}
                </button>
              </div>
            </div>

            <div className="option-card">
              <div className="option-content">
                <h3>{t("legacy.landing.join.title")}</h3>
                <p>{t("legacy.landing.join.description")}</p>
                <a href="#available-sessions" className="create-button text-primary-color">
                  {t("legacy.landing.join.button")}
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div id="available-sessions" className="container-legacy">
        {location.state?.accessDenied ? (
          <div className="status-panel status-panel--error" style={{ marginBottom: "20px" }}>
            {t("errors.sessionDetail.forbidden")}
          </div>
        ) : null}

        {/* Centered Switching Tabs */}
        <ul className="uk-tab">
          <li className={scope === SESSION_SCOPE.all ? "uk-active" : ""}>
            <button type="button" onClick={() => handleScopeChange(SESSION_SCOPE.all)}>
              {t("legacy.session.tabs.allGroups")}
            </button>
          </li>
          {currentUserId ? (
            <>
              <li className={scope === SESSION_SCOPE.mine ? "uk-active" : ""}>
                <button type="button" onClick={() => handleScopeChange(SESSION_SCOPE.mine)}>
                  {t("legacy.session.tabs.myGroups")}
                </button>
              </li>
              <li className={scope === SESSION_SCOPE.joined ? "uk-active" : ""}>
                <button type="button" onClick={() => handleScopeChange(SESSION_SCOPE.joined)}>
                  {t("legacy.session.tabs.joinedGroups")}
                </button>
              </li>
            </>
          ) : null}
        </ul>

        {/* Filters Toggle Button */}
        <div className="filter-button-section">
          <button
            id="toggle-filters-btn"
            type="button"
            onClick={() => setFiltersOpen((current) => !current)}
            aria-expanded={filtersOpen}
          >
            {filtersOpen ? t("sessions.filters.collapse") : t("sessions.filters.expand")}
          </button>
          {hasActiveFilters ? (
            <span className="tag" style={{ marginLeft: "10px" }}>{t("sessions.meta.filtersActive")}</span>
          ) : null}
        </div>

        {/* Filters Form Panel */}
        {filtersOpen ? (
          <div className="filter-section">
            <SessionsFilters
              initialValues={filters}
              onApply={handleApplyFilters}
              onReset={handleResetFilters}
              isLoading={status === "loading"}
              currentUserId={currentUserId}
            />
          </div>
        ) : null}

        {/* Status Panels */}
        {status === "loading" ? (
          <div className="status-panel" style={{ marginTop: "20px" }}>
            {t("sessions.loading")}
          </div>
        ) : null}

        {status === "error" ? (
          <div className="status-panel status-panel--error" style={{ marginTop: "20px" }}>
            {error.message ?? t(error.key, error.values)}
          </div>
        ) : null}

        {/* Empty States */}
        {status === "empty" ? (
          <div className="no-sessions-message">
            <span>
              {scope === SESSION_SCOPE.mine ? "👥" : scope === SESSION_SCOPE.joined ? "🔗" : "🔍"}
            </span>
            <p style={{ margin: 0 }}>
              {scope === SESSION_SCOPE.mine
                ? t("legacy.session.all.noMyGroups")
                : scope === SESSION_SCOPE.joined
                  ? t("legacy.session.all.noJoinedGroups")
                  : t("legacy.session.all.noSessions")}
            </p>
          </div>
        ) : null}

        {/* Success Grid */}
        {status === "success" ? (
          <div className="sessions-grid-legacy">
            {items.map((session) => (
              <SessionCard
                key={session.id ?? session.links?.self}
                session={session}
                isJoinedInScope={scope === SESSION_SCOPE.joined}
              />
            ))}
          </div>
        ) : null}

        {/* Pagination Section */}
        {status === "success" && totalPages > 1 ? (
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

      {createModal}
    </section>
  );
}

export default SessionsPage;
