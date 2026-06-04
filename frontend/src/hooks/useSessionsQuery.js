// Loads the sessions list state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { fetchSessionsPage } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionsQuery({ page, filters, onUnauthorized }) {
  const { groupName, location, sport, isPrivate } = filters;

  const query = useQuery({
    queryKey: ["sessions", page, groupName, location, sport, isPrivate],
    queryFn: ({ signal }) => fetchSessionsPage({
      page,
      filters: { groupName, location, sport, isPrivate },
      signal,
    }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (responseStatus === 401 || responseStatus === 403) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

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
      error: buildError("errors.sessions.network"),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (responseStatus === 401 || responseStatus === 403) {
    return {
      ...initialState,
      status: "unauthorized",
      error: buildError("errors.auth.sessionExpired"),
    };
  }

  if (responseStatus === 204) {
    return {
      status: "empty",
      items: [],
      links: query.data.links,
      totalCount: 0,
      error: null,
    };
  }

  if (responseStatus !== 200) {
    return {
      ...initialState,
      status: "error",
      error: buildError("errors.sessions.requestFailed", { status: responseStatus }),
    };
  }

  return {
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    links: query.data.links,
    totalCount: query.data.totalCount,
    error: null,
  };
}
