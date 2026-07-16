// Loads the session stats state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchSessionStats } from "../data/sessionsApi";
import { buildEntityQueryState } from "./queryState";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useSessionStatsQuery({ sessionId, enabled = true, onUnauthorized }) {
  const isQueryEnabled = Boolean(sessionId) && enabled;

  const query = useQuery({
    queryKey: ["session-stats", String(sessionId)],
    enabled: isQueryEnabled,
    queryFn: ({ signal }) => fetchSessionStats({ sessionId, signal }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

  return buildEntityQueryState({
    query,
    initialState,
    enabled: isQueryEnabled,
    networkErrorKey: "errors.sessionStats.network",
    requestErrorKey: "errors.sessionStats.requestFailed",
    notFoundErrorKey: "errors.sessionStats.notFound",
    getEmptyState: () => ({ status: "empty", item: null, error: null }),
  });
}
