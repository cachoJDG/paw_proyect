// Sessions list page with filters and pagination.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { useLocation, useNavigate, useSearchParams } from "react-router-dom";
import SessionsFilters from "../components/SessionsFilters";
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
  const [filtersOpen, setFiltersOpen] = useState(true);
  const page = getSessionsPageFromSearchParams(searchParams);
  const filters = buildSessionFiltersFromSearchParams(searchParams);
  const scope = getSessionScopeFromSearchParams(searchParams);
  const scopedFilters = buildScopedFilters(filters, scope, currentUserId);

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

  const hasActiveFilters = Boolean(
    filters.groupName
    || filters.location
    || filters.startDate
    || filters.endDate
    || filters.sport
    || filters.isPrivate,
  );

  return (
    <section className="page">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <p className="list-page-hero__eyebrow">{t("sessions.filters.title")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("sessions.title")}</h1>
              <p className="page__description">{t("sessions.description")}</p>
            </div>

            {hasActiveFilters ? (
              <div className="list-page-hero__actions inline-meta">
                <span className="tag">{t("sessions.meta.filtersActive")}</span>
              </div>
            ) : null}
          </div>

        </div>
      </div>

      {location.state?.accessDenied ? (
        <div className="panel panel--padded list-page-panel">
          <div className="status-panel status-panel--error">{t("errors.sessionDetail.forbidden")}</div>
        </div>
      ) : null}

      <div className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <button
            className="filters-toggle"
            type="button"
            onClick={() => setFiltersOpen((current) => !current)}
            aria-expanded={filtersOpen}
          >
            <span className="filters-toggle__copy">
              <span className="filters-toggle__eyebrow">{t("sessions.filters.title")}</span>
              <span className="filters-toggle__title">
                {filtersOpen ? t("sessions.filters.collapse") : t("sessions.filters.expand")}
              </span>
              <span className="filters-toggle__description">{t("sessions.filters.description")}</span>
            </span>
            <span className="filters-toggle__icon" aria-hidden="true">{filtersOpen ? "▴" : "▾"}</span>
          </button>
        </div>

        <div className="group-scope-switch">
          <span className="group-scope-switch__label">{t("groups.scope.label")}</span>
          <div className="group-scope-tabs" role="tablist" aria-label={t("groups.scope.label")}>
            <button
              className={`group-scope-tabs__button ${scope === SESSION_SCOPE.all ? "group-scope-tabs__button--active" : ""}`.trim()}
              type="button"
              onClick={() => handleScopeChange(SESSION_SCOPE.all)}
            >
              {t("groups.scope.all")}
            </button>
            <button
              className={`group-scope-tabs__button ${scope === SESSION_SCOPE.mine ? "group-scope-tabs__button--active" : ""}`.trim()}
              type="button"
              onClick={() => handleScopeChange(SESSION_SCOPE.mine)}
              disabled={!currentUserId}
            >
              {t("groups.scope.mine")}
            </button>
            <button
              className={`group-scope-tabs__button ${scope === SESSION_SCOPE.joined ? "group-scope-tabs__button--active" : ""}`.trim()}
              type="button"
              onClick={() => handleScopeChange(SESSION_SCOPE.joined)}
              disabled={!currentUserId}
            >
              {t("groups.scope.joined")}
            </button>
          </div>
        </div>

        {filtersOpen ? (
          <>
            <SessionsFilters
              initialValues={filters}
              onApply={handleApplyFilters}
              onReset={handleResetFilters}
              isLoading={status === "loading"}
            />
          </>
        ) : null}
      </div>

      <div className="panel panel--padded list-page-panel">
        {status === "loading" ? (
          <div className="status-panel">{t("sessions.loading")}</div>
        ) : null}

        {status === "error" ? (
          <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div>
        ) : null}

        {status === "empty" ? (
          <div className="status-panel">{t("sessions.empty")}</div>
        ) : null}

        {status === "success" ? (
          <div className="sessions-grid">
            {items.map((session) => (
              <SessionCard key={session.id ?? session.links?.self} session={session} />
            ))}
          </div>
        ) : null}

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
      </div>
    </section>
  );
}

export default SessionsPage;
