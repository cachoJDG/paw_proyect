// Events list page with filters and pagination.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import EventCard from "../components/EventCard";
import EventsFilters from "../components/EventsFilters";
import CreateEventModal from "../components/CreateEventModal";
import { APP_ROUTES } from "../constants/routes";
import { getPositiveIntegerQueryParamFromUrl } from "../data/helpers/links";
import { useAuth } from "../hooks/useAuth";
import { useEventsQuery } from "../hooks/useEventsQuery";
import { useSessionDetailQuery } from "../hooks/useSessionDetailQuery";
import { extractUserIdFromLink } from "../data/helpers/users";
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
  return getPositiveIntegerQueryParamFromUrl(url, "page");
}

function EventsPage() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const { currentUserId, logout } = useAuth();

  const page = getPageFromSearchParams(searchParams);
  const filters = buildFiltersFromSearchParams(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.events } });
  }, [logout, navigate]);

  const { items, links, totalCount, status, error } = useEventsQuery({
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
      joinedBy: nextFilters.joinedBy ? nextFilters.joinedBy.trim() : "",
      pageSize: Number(nextFilters.pageSize),
      startDate: nextFilters.startDate,
      endDate: nextFilters.endDate,
    });
  }

  function handleResetFilters(resetValues) {
    updateSearchParams({
      page: 1,
      sessionId: resetValues.sessionId,
      joinedBy: "",
      pageSize: resetValues.pageSize,
      startDate: resetValues.startDate,
      endDate: resetValues.endDate,
    });
  }

  const hasActiveFilters = Boolean(filters.sessionId || filters.joinedBy || filters.startDate || filters.endDate);

  const sessionQuery = useSessionDetailQuery({
    sessionId: filters.sessionId,
  });
  const isSessionOwner = sessionQuery?.item && currentUserId
    ? extractUserIdFromLink(sessionQuery.item.creator) === currentUserId
    : false;

  const [isCreateEventOpen, setIsCreateEventOpen] = useState(false);
  const backTo = filters.sessionId ? APP_ROUTES.sessionDetail(filters.sessionId) : APP_ROUTES.sessions;
  const backState = filters.sessionId && location.state?.from ? { from: location.state.from } : undefined;

  return (
    <section className="page">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <div className="page__eyebrow">
            <Link className="back-link" to={backTo} state={backState}>{t("events.back")}</Link>
          </div>

          <p className="list-page-hero__eyebrow">{t("events.filters.title")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("events.title")}</h1>
              <p className="page__description">{t("events.description")}</p>
            </div>

            <div className="list-page-hero__actions inline-meta">
              {currentUserId ? <span className="tag">{t("events.meta.mine")}</span> : null}
              <span className="tag">{t("events.meta.page", { page })}</span>
              {hasActiveFilters ? <span className="tag">{t("events.meta.filtersActive")}</span> : null}
            </div>
          </div>

        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="toolbar toolbar--between">
          <div className="inline-meta">
            <span className="tag">{t("events.meta.page", { page })}</span>
            {totalCount !== null ? <span className="tag">{t("events.meta.total", { count: totalCount })}</span> : null}
            {currentUserId ? <span className="tag">{t("events.meta.mine")}</span> : null}
            {filters.sessionId ? <span className="tag">{t("events.meta.session", { sessionId: filters.sessionId })}</span> : null}
            {hasActiveFilters ? <span className="tag">{t("events.meta.filtersActive")}</span> : null}
          </div>
          {filters.sessionId && isSessionOwner ? (
            <button className="button-primary" type="button" onClick={() => setIsCreateEventOpen(true)}>
              + {t("eventCreate.open")}
            </button>
          ) : null}
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <div>
            <h2 className="section-title">{t("events.filters.title")}</h2>
            <p className="helper-text">{t("events.filters.description")}</p>
          </div>
        </div>

        <EventsFilters
          initialValues={filters}
          currentUserId={currentUserId}
          onApply={handleApplyFilters}
          onReset={handleResetFilters}
          isLoading={status === "loading"}
        />
      </div>

      <div className="panel panel--padded list-page-panel">
        {status === "loading" ? <div className="status-panel">{t("events.loading")}</div> : null}
        {status === "error" ? <div className="status-panel status-panel--error">{error.message ?? t(error.key, error.values)}</div> : null}
        {status === "empty" ? <div className="status-panel">{t("events.empty")}</div> : null}

        {status === "success" ? (
          <div className="sessions-grid">
            {items.map((event) => (
              <EventCard key={event.id ?? event.links.self} event={event} activeSessionId={filters.sessionId} />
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

      <CreateEventModal
        sessionId={filters.sessionId}
        isOpen={isCreateEventOpen}
        onClose={() => setIsCreateEventOpen(false)}
        onCreated={() => {
          setIsCreateEventOpen(false);
          goToPage(1);
        }}
      />
    </section>
  );
}

export default EventsPage;
