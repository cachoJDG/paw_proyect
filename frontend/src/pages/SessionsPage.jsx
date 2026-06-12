// Sessions list page with filters and pagination.
import { useCallback } from "react";
import { useTranslation } from "react-i18next";
import { useLocation, useNavigate, useSearchParams } from "react-router-dom";
import CreateSessionPanel from "../components/CreateSessionPanel";
import SessionsFilters from "../components/SessionsFilters";
import { APP_ROUTES } from "../constants/routes";
import {
  buildSessionFiltersFromSearchParams,
  buildSessionsSearchParams,
  getSessionsPageFromLink,
  getSessionsPageFromSearchParams,
} from "../data/sessionSearch";
import SessionCard from "../components/SessionCard";
import { useCreateSessionMutation } from "../hooks/useCreateSessionMutation";
import { useAuth } from "../hooks/useAuth";
import { useSessionsQuery } from "../hooks/useSessionsQuery";

function SessionsPage() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const createSessionMutation = useCreateSessionMutation();
  const [searchParams, setSearchParams] = useSearchParams();
  const page = getSessionsPageFromSearchParams(searchParams);
  const filters = buildSessionFiltersFromSearchParams(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessions } });
  }, [logout, navigate]);

  const { status, items, links, totalCount, error } = useSessionsQuery({
    page,
    filters,
    onUnauthorized: handleUnauthorized,
  });

  async function handleCreateSession(payload) {
    try {
      const createdSession = await createSessionMutation.mutateAsync(payload);
      navigate(APP_ROUTES.sessionDetail(createdSession.id), {
        replace: true,
        state: { from: `${APP_ROUTES.sessions}${window.location.search}` },
      });
    } catch (createError) {
      if (createError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
      }

      throw createError;
    }
  }

  function updateSearchParams(nextValues) {
    setSearchParams(buildSessionsSearchParams(nextValues));
  }

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    updateSearchParams({ page: nextPage, filters });
  }

  function goToLink(rel) {
    goToPage(getSessionsPageFromLink(links[rel]));
  }

  function handleApplyFilters(nextFilters) {
    updateSearchParams({
      page: 1,
      filters: nextFilters,
    });
  }

  function handleResetFilters() {
    updateSearchParams({
      page: 1,
      filters: buildSessionFiltersFromSearchParams(new URLSearchParams()),
    });
  }

  const hasActiveFilters = Boolean(
    filters.groupName
    || filters.location
    || filters.startDate
    || filters.endDate
    || filters.sport
    || filters.ownedBy
    || filters.joinedBy
    || filters.friendsOf
    || filters.isPrivate,
  );

  return (
    <section className="page">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <p className="list-page-hero__eyebrow">{t("sessions.meta.endpoint")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("sessions.title")}</h1>
              <p className="page__description">{t("sessions.description")}</p>
            </div>

            <div className="list-page-hero__actions inline-meta">
              <span className="tag">{t("sessions.meta.page", { page })}</span>
              {hasActiveFilters ? <span className="tag">{t("sessions.meta.filtersActive")}</span> : null}
            </div>
          </div>

          <div className="list-page-highlights">
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("sessions.meta.page", { page })}</p>
              <p className="list-page-highlight__value">{page}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("sessions.meta.total", { count: totalCount ?? 0 })}</p>
              <p className="list-page-highlight__value">{totalCount ?? "-"}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("sessions.filters.title")}</p>
              <p className="list-page-highlight__value">{hasActiveFilters ? t("sessions.meta.filtersActive") : t("sessions.filters.reset")}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        {location.state?.accessDenied ? (
          <div className="status-panel status-panel--error">{t("errors.sessionDetail.forbidden")}</div>
        ) : null}

        <div className="toolbar">
          <div className="inline-meta">
            <span className="tag">{t("sessions.meta.page", { page })}</span>
            {totalCount !== null ? <span className="tag">{t("sessions.meta.total", { count: totalCount })}</span> : null}
            <span className="tag">{t("sessions.meta.endpoint")}</span>
            {hasActiveFilters ? <span className="tag">{t("sessions.meta.filtersActive")}</span> : null}
          </div>
          <p className="helper-text">{t("sessions.meta.baseReady")}</p>
        </div>
      </div>

      <CreateSessionPanel onSubmit={handleCreateSession} />

      <div className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <div>
            <h2 className="section-title">{t("sessions.filters.title")}</h2>
            <p className="helper-text">{t("sessions.filters.description")}</p>
          </div>
          <span className="tag">{t("sessions.meta.endpoint")}</span>
        </div>

        <SessionsFilters
          initialValues={filters}
          onApply={handleApplyFilters}
          onReset={handleResetFilters}
          isLoading={status === "loading"}
        />
      </div>

      <div className="panel panel--padded list-page-panel">
        {status === "loading" ? (
          <div className="status-panel">{t("sessions.loading")}</div>
        ) : null}

        {status === "error" ? (
          <div className="status-panel status-panel--error">{t(error.key, error.values)}</div>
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
