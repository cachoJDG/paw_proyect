// Sessions list page with filters and pagination.
import { useCallback } from "react";
import { useTranslation } from "react-i18next";
import CreateSessionPanel from "../components/CreateSessionPanel";
import SessionsFilters from "../components/SessionsFilters";
import { useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import SessionCard from "../components/SessionCard";
import { useCreateSessionMutation } from "../hooks/useCreateSessionMutation";
import { useAuth } from "../hooks/useAuth";
import { useSessionsQuery } from "../hooks/useSessionsQuery";

function buildFiltersFromSearchParams(searchParams) {
  return {
    groupName: searchParams.get("groupName") ?? "",
    location: searchParams.get("location") ?? "",
    sport: searchParams.get("sport") ?? "",
    isPrivate: searchParams.get("isPrivate") === "true",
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

function SessionsPage() {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const createSessionMutation = useCreateSessionMutation();
  const [searchParams, setSearchParams] = useSearchParams();
  const page = getPageFromSearchParams(searchParams);
  const filters = buildFiltersFromSearchParams(searchParams);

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
    const nextSearchParams = new URLSearchParams();

    if (nextValues.page > 1) {
      nextSearchParams.set("page", String(nextValues.page));
    }

    if (nextValues.groupName) {
      nextSearchParams.set("groupName", nextValues.groupName);
    }

    if (nextValues.location) {
      nextSearchParams.set("location", nextValues.location);
    }

    if (nextValues.sport) {
      nextSearchParams.set("sport", nextValues.sport);
    }

    if (nextValues.isPrivate) {
      nextSearchParams.set("isPrivate", "true");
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
      groupName: nextFilters.groupName.trim(),
      location: nextFilters.location.trim(),
      sport: nextFilters.sport,
      isPrivate: nextFilters.isPrivate,
    });
  }

  function handleResetFilters() {
    updateSearchParams({
      page: 1,
      groupName: "",
      location: "",
      sport: "",
      isPrivate: false,
    });
  }

  const hasActiveFilters = Boolean(
    filters.groupName || filters.location || filters.sport || filters.isPrivate,
  );

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <h1 className="page__title">{t("sessions.title")}</h1>
          <p className="page__description">{t("sessions.description")}</p>
        </div>
      </div>

      <div className="panel panel--padded">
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

      <div className="panel panel--padded">
        <div className="toolbar toolbar--start">
          <div>
            <h2 className="section-title">{t("sessions.filters.title")}</h2>
            <p className="helper-text">{t("sessions.filters.description")}</p>
          </div>
        </div>

        <SessionsFilters
          initialValues={filters}
          onApply={handleApplyFilters}
          onReset={handleResetFilters}
          isLoading={status === "loading"}
        />
      </div>

      <div className="panel panel--padded">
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
