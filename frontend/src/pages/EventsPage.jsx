// Events list page with filters and pagination.
import { useCallback } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate, useSearchParams } from "react-router-dom";
import EventCard from "../components/EventCard";
import EventsFilters from "../components/EventsFilters";
import { APP_ROUTES } from "../constants/routes";
import { useAuth } from "../hooks/useAuth";
import { useEventsQuery } from "../hooks/useEventsQuery";
import { DEFAULT_EVENT_PAGE_SIZE, normalizeEventPageSize } from "../data/eventSearch";

function buildFiltersFromSearchParams(searchParams) {
  return {
    sessionId: searchParams.get("sessionId") ?? "",
    joinedBy: searchParams.get("joinedBy") ?? "",
    pageSize: normalizeEventPageSize(searchParams.get("pageSize")),
    startDate: searchParams.get("startDate") ?? "",
    endDate: searchParams.get("endDate") ?? "",
  };
}

function getPageFromSearchParams(searchParams) {
  const rawPage = Number(searchParams.get("page"));
  return Number.isInteger(rawPage) && rawPage > 0 ? rawPage : 1;
}

function getPageFromLink(url) {
  if (!url) return null;

  try {
    const page = Number(new URL(url).searchParams.get("page"));
    return Number.isInteger(page) && page > 0 ? page : null;
  } catch {
    return null;
  }
}

function EventsPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const page = getPageFromSearchParams(searchParams);
  const filters = buildFiltersFromSearchParams(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: `${APP_ROUTES.events}${window.location.search}` } });
  }, [logout, navigate]);

  const { status, items, links, totalCount, error } = useEventsQuery({
    page,
    filters,
    onUnauthorized: handleUnauthorized,
  });

  function updateSearchParams(nextValues) {
    const nextSearchParams = new URLSearchParams();

    if (nextValues.page > 1) {
      nextSearchParams.set("page", String(nextValues.page));
    }

    if (nextValues.sessionId) {
      nextSearchParams.set("sessionId", nextValues.sessionId);
    }

    if (nextValues.joinedBy) {
      nextSearchParams.set("joinedBy", nextValues.joinedBy);
    }

    if (nextValues.pageSize !== DEFAULT_EVENT_PAGE_SIZE) {
      nextSearchParams.set("pageSize", String(nextValues.pageSize));
    }

    if (nextValues.startDate) {
      nextSearchParams.set("startDate", nextValues.startDate);
    }

    if (nextValues.endDate) {
      nextSearchParams.set("endDate", nextValues.endDate);
    }

    setSearchParams(nextSearchParams);
  }

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    updateSearchParams({ ...filters, page: nextPage });
  }

  function goToLink(rel) {
    goToPage(getPageFromLink(links[rel]));
  }

  function handleApplyFilters(nextFilters) {
    updateSearchParams({
      page: 1,
      sessionId: nextFilters.sessionId.trim(),
      joinedBy: nextFilters.joinedBy.trim(),
      pageSize: Number(nextFilters.pageSize),
      startDate: nextFilters.startDate,
      endDate: nextFilters.endDate,
    });
  }

  function handleResetFilters(resetValues) {
    updateSearchParams({
      page: 1,
      sessionId: resetValues.sessionId,
      joinedBy: resetValues.joinedBy,
      pageSize: resetValues.pageSize,
      startDate: resetValues.startDate,
      endDate: resetValues.endDate,
    });
  }

  const hasActiveFilters = Boolean(filters.sessionId || filters.joinedBy || filters.startDate || filters.endDate);

  return (
    <section className="page">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <p className="list-page-hero__eyebrow">{t("events.meta.endpoint")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("events.title")}</h1>
              <p className="page__description">{t("events.description")}</p>
            </div>

            <div className="list-page-hero__actions inline-meta">
              <span className="tag">{t("events.meta.page", { page })}</span>
              {hasActiveFilters ? <span className="tag">{t("events.meta.filtersActive")}</span> : null}
            </div>
          </div>

          <div className="list-page-highlights">
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("events.meta.page", { page })}</p>
              <p className="list-page-highlight__value">{page}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("events.meta.total", { count: totalCount ?? 0 })}</p>
              <p className="list-page-highlight__value">{totalCount ?? "-"}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("events.filters.title")}</p>
              <p className="list-page-highlight__value">{hasActiveFilters ? t("events.meta.filtersActive") : t("events.filters.reset")}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="toolbar">
          <div className="inline-meta">
            <span className="tag">{t("events.meta.page", { page })}</span>
            {totalCount !== null ? <span className="tag">{t("events.meta.total", { count: totalCount })}</span> : null}
            <span className="tag">{t("events.meta.endpoint")}</span>
            {filters.sessionId ? <span className="tag">{t("events.meta.session", { sessionId: filters.sessionId })}</span> : null}
            {filters.joinedBy ? <span className="tag">{t("events.filters.joinedBy.label")}: {filters.joinedBy}</span> : null}
            {hasActiveFilters ? <span className="tag">{t("events.meta.filtersActive")}</span> : null}
          </div>
          <p className="helper-text">{t("events.meta.baseReady")}</p>
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <div>
            <h2 className="section-title">{t("events.filters.title")}</h2>
            <p className="helper-text">{t("events.filters.description")}</p>
          </div>
          <span className="tag">{t("events.meta.endpoint")}</span>
        </div>

        <EventsFilters
          initialValues={filters}
          onApply={handleApplyFilters}
          onReset={handleResetFilters}
          isLoading={status === "loading"}
        />
      </div>

      <div className="panel panel--padded list-page-panel">
        {status === "loading" ? <div className="status-panel">{t("events.loading")}</div> : null}
        {status === "error" ? <div className="status-panel status-panel--error">{t(error.key, error.values)}</div> : null}
        {status === "empty" ? <div className="status-panel">{t("events.empty")}</div> : null}

        {status === "success" ? (
          <div className="sessions-grid">
            {items.map((event) => (
              <EventCard key={event.id ?? event.links.self} event={event} />
            ))}
          </div>
        ) : null}

        <div className="pager pager--spaced">
          <div className="actions">
            <button className="button-secondary" type="button" onClick={() => goToLink("prev")} disabled={!links.prev}>
              {t("events.pagination.prev")}
            </button>
            <button className="button-secondary" type="button" onClick={() => goToLink("next")} disabled={!links.next}>
              {t("events.pagination.next")}
            </button>
          </div>

          <div className="inline-meta">
            <button className="button-secondary" type="button" onClick={() => goToLink("first")} disabled={!links.first}>
              {t("events.pagination.first")}
            </button>
            <button className="button-secondary" type="button" onClick={() => goToLink("last")} disabled={!links.last}>
              {t("events.pagination.last")}
            </button>
          </div>
        </div>
      </div>
    </section>
  );
}

export default EventsPage;
