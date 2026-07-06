// Shared helpers to map React Query results into UI-friendly state objects.
import {
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNoContentStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";

export function buildPaginatedQueryState({
  query,
  initialState,
  networkErrorKey,
  requestErrorKey,
}) {
  const responseStatus = query.data?.status;

  if (query.isPending) {
    return {
      ...initialState,
      status: "loading",
    };
  }

  if (query.isError) {
    return {
      ...initialState,
      status: "error",
      error: buildNetworkError(networkErrorKey),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (isUnauthorizedStatus(responseStatus)) {
    return {
      ...initialState,
      status: "unauthorized",
      error: buildUnauthorizedError(),
    };
  }

  if (isNoContentStatus(responseStatus)) {
    return {
      ...initialState,
      status: "empty",
      items: [],
      links: query.data.links ?? initialState.links,
      totalCount: 0,
      error: null,
    };
  }

  if (responseStatus !== 200) {
    return {
      ...initialState,
      status: "error",
      error: buildRequestError(requestErrorKey, responseStatus, query.data.message),
    };
  }

  return {
    ...initialState,
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    links: query.data.links ?? initialState.links,
    totalCount: query.data.totalCount,
    error: null,
  };
}

export function buildEntityQueryState({
  query,
  initialState,
  enabled = true,
  networkErrorKey,
  requestErrorKey,
  notFoundErrorKey,
  getForbiddenState,
  getEmptyState,
  getItem = (data) => data.item,
}) {
  const responseStatus = query.data?.status;

  if (!enabled) {
    return initialState;
  }

  if (query.isPending) {
    return {
      ...initialState,
      status: "loading",
    };
  }

  if (query.isError) {
    return {
      ...initialState,
      status: "error",
      error: buildNetworkError(networkErrorKey),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (isUnauthorizedStatus(responseStatus)) {
    return {
      ...initialState,
      status: "unauthorized",
      error: buildUnauthorizedError(),
    };
  }

  if (getForbiddenState && isForbiddenStatus(responseStatus)) {
    return getForbiddenState(query.data, responseStatus);
  }

  if (notFoundErrorKey && isNotFoundStatus(responseStatus)) {
    return {
      ...initialState,
      status: "not_found",
      error: buildRequestError(notFoundErrorKey, responseStatus, query.data.message),
    };
  }

  if (getEmptyState && isNoContentStatus(responseStatus)) {
    return getEmptyState(query.data, responseStatus);
  }

  const item = getItem(query.data);

  if (responseStatus !== 200 || !item) {
    return {
      ...initialState,
      status: "error",
      error: buildRequestError(requestErrorKey, responseStatus, query.data.message),
    };
  }

  return {
    status: "success",
    item,
    error: null,
  };
}
