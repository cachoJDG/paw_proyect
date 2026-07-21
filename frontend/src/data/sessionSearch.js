// Centralizes sessions URL state, query keys and request params.

import { getPositiveIntegerQueryParamFromUrl } from "./helpers/links";

export const DEFAULT_SESSIONS_PAGE = 1;
export const DEFAULT_SESSIONS_PAGE_SIZE = 18;
export const SESSION_PAGE_SIZE_OPTIONS = [6, 12, 18, 24, 30];
export const SESSION_SCOPE = {
  all: "all",
  mine: "mine",
  joined: "joined",
};

export const DEFAULT_SESSION_FILTERS = {
  groupName: "",
  location: "",
  startDate: "",
  endDate: "",
  sport: "",
  ownedBy: "",
  joinedBy: "",
  withRequestsFrom: "",
  withInvitationsTo: "",
  friendsOf: "",
  isPrivate: false,
  pageSize: DEFAULT_SESSIONS_PAGE_SIZE,
};

export function normalizeSessionScope(value) {
  return Object.values(SESSION_SCOPE).includes(value) ? value : SESSION_SCOPE.all;
}

function normalizePositiveInteger(value, fallback, { min = 1, max = Number.MAX_SAFE_INTEGER } = {}) {
  const parsedValue = Number(value);

  if (!Number.isInteger(parsedValue) || parsedValue < min || parsedValue > max) {
    return fallback;
  }

  return parsedValue;
}

function normalizeString(value) {
  return typeof value === "string" ? value.trim() : "";
}

export function getSessionsPageFromSearchParams(searchParams) {
  return normalizePositiveInteger(
    searchParams.get("page"),
    DEFAULT_SESSIONS_PAGE,
  );
}

export function buildSessionFiltersFromSearchParams(searchParams) {
  return {
    groupName: searchParams.get("groupName") ?? DEFAULT_SESSION_FILTERS.groupName,
    location: searchParams.get("location") ?? DEFAULT_SESSION_FILTERS.location,
    startDate: searchParams.get("startDate") ?? DEFAULT_SESSION_FILTERS.startDate,
    endDate: searchParams.get("endDate") ?? DEFAULT_SESSION_FILTERS.endDate,
    sport: searchParams.get("sport") ?? DEFAULT_SESSION_FILTERS.sport,
    ownedBy: searchParams.get("ownedBy") ?? DEFAULT_SESSION_FILTERS.ownedBy,
    joinedBy: searchParams.get("joinedBy") ?? DEFAULT_SESSION_FILTERS.joinedBy,
    withRequestsFrom: searchParams.get("withRequestsFrom") ?? DEFAULT_SESSION_FILTERS.withRequestsFrom,
    withInvitationsTo: searchParams.get("withInvitationsTo") ?? DEFAULT_SESSION_FILTERS.withInvitationsTo,
    friendsOf: searchParams.get("friendsOf") ?? DEFAULT_SESSION_FILTERS.friendsOf,
    isPrivate: searchParams.get("isPrivate") === "true",
    pageSize: normalizePositiveInteger(
      searchParams.get("pageSize"),
      DEFAULT_SESSIONS_PAGE_SIZE,
      { min: 1, max: 30 },
    ),
  };
}

export function getSessionScopeFromSearchParams(searchParams) {
  return normalizeSessionScope(searchParams.get("scope"));
}

export function buildSessionsSearchParams({ page, filters, scope = SESSION_SCOPE.all }) {
  const nextSearchParams = new URLSearchParams();

  if (page > DEFAULT_SESSIONS_PAGE) {
    nextSearchParams.set("page", String(page));
  }

  if (filters.pageSize !== DEFAULT_SESSIONS_PAGE_SIZE) {
    nextSearchParams.set("pageSize", String(filters.pageSize));
  }

  if (scope !== SESSION_SCOPE.all) {
    nextSearchParams.set("scope", scope);
  }

  for (const key of ["groupName", "location", "startDate", "endDate", "sport", "withRequestsFrom", "withInvitationsTo", "friendsOf"]) {
    const value = normalizeString(filters[key]);
    if (value) {
      nextSearchParams.set(key, value);
    }
  }

  if (filters.isPrivate) {
    nextSearchParams.set("isPrivate", "true");
  }

  return nextSearchParams;
}

export function buildSessionsRequestParams({ page, filters }) {
  return {
    page,
    pageSize: normalizePositiveInteger(filters.pageSize, DEFAULT_SESSIONS_PAGE_SIZE, { min: 1, max: 30 }),
    location: normalizeString(filters.location) || undefined,
    groupName: normalizeString(filters.groupName) || undefined,
    startDate: normalizeString(filters.startDate) || undefined,
    endDate: normalizeString(filters.endDate) || undefined,
    sport: normalizeString(filters.sport) || undefined,
    ownedBy: normalizeString(filters.ownedBy) || undefined,
    joinedBy: normalizeString(filters.joinedBy) || undefined,
    withRequestsFrom: normalizeString(filters.withRequestsFrom) || undefined,
    withInvitationsTo: normalizeString(filters.withInvitationsTo) || undefined,
    friendsOf: normalizeString(filters.friendsOf) || undefined,
    isPrivate: filters.isPrivate ? true : undefined,
  };
}

export function buildSessionsQueryKey({ page, filters }) {
  const requestParams = buildSessionsRequestParams({ page, filters });

  return [
    "sessions",
    requestParams.page,
    requestParams.pageSize,
    requestParams.groupName ?? "",
    requestParams.location ?? "",
    requestParams.startDate ?? "",
    requestParams.endDate ?? "",
    requestParams.sport ?? "",
    requestParams.ownedBy ?? "",
    requestParams.joinedBy ?? "",
    requestParams.withRequestsFrom ?? "",
    requestParams.withInvitationsTo ?? "",
    requestParams.friendsOf ?? "",
    requestParams.isPrivate ?? false,
  ];
}

export function getSessionsPageFromLink(url) {
  return getPositiveIntegerQueryParamFromUrl(url, "page");
}
