// Users directory with list filters and friend-request creation.
import { useCallback, useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate, useSearchParams } from "react-router-dom";
import UserCard from "../components/UserCard";
import UsersFilters from "../components/UsersFilters";
import { APP_ROUTES } from "../constants/routes";
import { getStoredUserId } from "../data/authStorage";
import { useAuth } from "../hooks/useAuth";
import { useCreateFriendRequestMutation } from "../hooks/useCreateFriendRequestMutation";
import { useUsersQuery } from "../hooks/useUsersQuery";

function buildFiltersFromSearchParams(searchParams) {
  return {
    firstName: searchParams.get("firstName") ?? "",
    lastName: searchParams.get("lastName") ?? "",
    mail: searchParams.get("mail") ?? "",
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

function UsersPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const [requestState, setRequestState] = useState({ userId: null, error: null });
  const createFriendRequestMutation = useCreateFriendRequestMutation();
  const currentUserId = getStoredUserId();
  const page = getPageFromSearchParams(searchParams);
  const filters = buildFiltersFromSearchParams(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.users } });
  }, [logout, navigate]);

  const { status, items, links, totalCount, error } = useUsersQuery({
    page,
    filters,
    onUnauthorized: handleUnauthorized,
  });

  const hasActiveFilters = Boolean(filters.firstName || filters.lastName || filters.mail);

  function updateSearchParams(nextValues) {
    const nextSearchParams = new URLSearchParams();

    if (nextValues.page > 1) nextSearchParams.set("page", String(nextValues.page));
    if (nextValues.firstName) nextSearchParams.set("firstName", nextValues.firstName);
    if (nextValues.lastName) nextSearchParams.set("lastName", nextValues.lastName);
    if (nextValues.mail) nextSearchParams.set("mail", nextValues.mail);

    setSearchParams(nextSearchParams);
  }

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    updateSearchParams({ ...filters, page: nextPage });
  }

  function handleApplyFilters(nextFilters) {
    updateSearchParams({
      page: 1,
      firstName: nextFilters.firstName.trim(),
      lastName: nextFilters.lastName.trim(),
      mail: nextFilters.mail.trim(),
    });
  }

  function handleResetFilters() {
    updateSearchParams({
      page: 1,
      firstName: "",
      lastName: "",
      mail: "",
    });
  }

  async function handleSendFriendRequest(user) {
    if (!currentUserId || !user.mail) return;

    setRequestState({ userId: user.id, error: null });

    try {
      await createFriendRequestMutation.mutateAsync({
        payload: {
          senderId: currentUserId,
          recipientEmail: user.mail,
        },
      });
      setRequestState({ userId: user.id, error: null });
    } catch (requestError) {
      if (requestError?.key === "errors.auth.sessionExpired") {
        handleUnauthorized();
        return;
      }

      setRequestState({
        userId: user.id,
        error: requestError?.key ? requestError : { key: "errors.friendRequests.network" },
      });
    }
  }

  return (
    <section className="page">
      <div className="list-page-hero">
        <div className="list-page-hero__content">
          <p className="list-page-hero__eyebrow">{t("users.meta.endpoint")}</p>

          <div className="list-page-hero__summary">
            <div className="list-page-hero__copy">
              <h1 className="page__title">{t("users.title")}</h1>
              <p className="page__description">{t("users.description")}</p>
            </div>

            <div className="list-page-hero__actions inline-meta">
              <span className="tag">{t("users.meta.page", { page })}</span>
              {hasActiveFilters ? <span className="tag">{t("users.meta.filtersActive")}</span> : null}
            </div>
          </div>

          <div className="list-page-highlights">
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("users.meta.page", { page })}</p>
              <p className="list-page-highlight__value">{page}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("users.meta.total", { count: totalCount ?? 0 })}</p>
              <p className="list-page-highlight__value">{totalCount ?? "-"}</p>
            </div>
            <div className="list-page-highlight">
              <p className="list-page-highlight__label">{t("friendRequests.title")}</p>
              <p className="list-page-highlight__value">{t("navigation.friendRequests")}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="toolbar">
          <div className="inline-meta">
            <span className="tag">{t("users.meta.page", { page })}</span>
            {totalCount !== null ? <span className="tag">{t("users.meta.total", { count: totalCount })}</span> : null}
            <span className="tag">{t("users.meta.endpoint")}</span>
            {hasActiveFilters ? <span className="tag">{t("users.meta.filtersActive")}</span> : null}
          </div>
        </div>
      </div>

      <div className="panel panel--padded list-page-panel">
        <div className="list-page-section__header">
          <div>
            <h2 className="section-title">{t("users.filters.title")}</h2>
            <p className="helper-text">{t("users.filters.description")}</p>
          </div>
          <span className="tag">{t("users.meta.endpoint")}</span>
        </div>

        <UsersFilters
          initialValues={filters}
          onApply={handleApplyFilters}
          onReset={handleResetFilters}
          isLoading={status === "loading"}
        />
      </div>

      <div className="panel panel--padded list-page-panel">
        {status === "loading" ? <div className="status-panel">{t("users.loading")}</div> : null}
        {status === "error" ? <div className="status-panel status-panel--error">{t(error.key, error.values)}</div> : null}
        {status === "empty" ? <div className="status-panel">{t("users.empty")}</div> : null}

        {status === "success" ? (
          <div className="entity-grid">
            {items.map((user) => (
              <UserCard
                key={user.id ?? user.mail}
                user={user}
                isCurrentUser={Boolean(currentUserId) && currentUserId === user.id}
                isSubmitting={createFriendRequestMutation.isPending && requestState.userId === user.id}
                actionError={requestState.userId === user.id ? requestState.error : null}
                onSendFriendRequest={handleSendFriendRequest}
              />
            ))}
          </div>
        ) : null}

        <div className="pager pager--spaced">
          <div className="actions">
            <button className="button-secondary" type="button" onClick={() => goToPage(getPageFromLink(links.prev))} disabled={!links.prev}>
              {t("sessions.pagination.prev")}
            </button>
            <button className="button-secondary" type="button" onClick={() => goToPage(getPageFromLink(links.next))} disabled={!links.next}>
              {t("sessions.pagination.next")}
            </button>
          </div>

          <div className="actions">
            <button className="button-secondary" type="button" onClick={() => goToPage(getPageFromLink(links.first))} disabled={!links.first}>
              {t("sessions.pagination.first")}
            </button>
            <button className="button-secondary" type="button" onClick={() => goToPage(getPageFromLink(links.last))} disabled={!links.last}>
              {t("sessions.pagination.last")}
            </button>
          </div>
        </div>
      </div>
    </section>
  );
}

export default UsersPage;
