// Loads the sessions list state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { buildSessionsQueryKey } from "../data/sessionSearch";
import { fetchSessionsPage } from "../data/sessionsApi";
import { buildPaginatedQueryState } from "./queryState";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

export function useSessionsQuery({ page, filters, onUnauthorized }) {
  const query = useQuery({
    queryKey: buildSessionsQueryKey({ page, filters }),
    queryFn: ({ signal }) => fetchSessionsPage({
      page,
      filters,
      signal,
    }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

  return buildPaginatedQueryState({
    query,
    initialState,
    networkErrorKey: "errors.sessions.network",
    requestErrorKey: "errors.sessions.requestFailed",
  });
}
