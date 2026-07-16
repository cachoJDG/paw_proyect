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
  const query = useQuery({
    queryKey: ["user-tennis-stats", String(userId)],
    enabled,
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
    enabled,
    networkErrorKey: "errors.userStats.network",
    requestErrorKey: "errors.userStats.requestFailed",
    getEmptyState: () => ({ status: "empty", item: null, error: null }),
  });
}
