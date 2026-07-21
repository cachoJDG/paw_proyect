// Loads the user tennis stats state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchUserTennisStats } from "../data/usersApi";
import { buildEntityQueryState } from "./queryState";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useUserTennisStatsQuery({ userId, enabled = true, onUnauthorized }) {
  const isQueryEnabled = Boolean(userId) && enabled;

  const query = useQuery({
    queryKey: ["user-tennis-stats", String(userId)],
    enabled: isQueryEnabled,
    queryFn: ({ signal }) => fetchUserTennisStats({ userId, signal }),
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
    networkErrorKey: "errors.userTennisStats.network",
    requestErrorKey: "errors.userTennisStats.requestFailed",
    notFoundErrorKey: "errors.userTennisStats.notFound",
    getEmptyState: () => ({ status: "empty", item: null, error: null }),
  });
}
