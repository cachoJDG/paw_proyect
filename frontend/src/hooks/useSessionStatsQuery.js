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

export function useSessionStatsQuery({ sessionId, onUnauthorized, enabled = true }) {
  const isQueryEnabled = Boolean(sessionId) && enabled;

  const query = useQuery({
    queryKey: ["session-stats", String(sessionId)],
    queryFn: ({ signal }) => fetchSessionStats({ sessionId, signal }),
    enabled: isQueryEnabled,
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
  });
}
