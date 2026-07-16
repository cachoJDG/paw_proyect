import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchUserFootballStats } from "../data/usersApi";
import { buildEntityQueryState } from "./queryState";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useUserFootballStatsQuery({ userId, onUnauthorized, enabled = true }) {
  const isQueryEnabled = Boolean(userId) && enabled;

  const query = useQuery({
    queryKey: ["user-football-stats", String(userId)],
    queryFn: ({ signal }) => fetchUserFootballStats({ userId, signal }),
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
    networkErrorKey: "errors.userFootballStats.network",
    requestErrorKey: "errors.userFootballStats.requestFailed",
    notFoundErrorKey: "errors.userFootballStats.notFound",
  });
}
