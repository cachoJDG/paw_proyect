// Loads the users list state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchUsers } from "../data/usersApi";
import { buildPaginatedQueryState } from "./queryState";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

export function useUsersQuery({ page = 1, filters = {}, enabled = true, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["users", page, JSON.stringify(filters)],
    enabled,
    queryFn: ({ signal }) => fetchUsers({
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
    enabled,
    networkErrorKey: "errors.users.network",
    requestErrorKey: "errors.users.requestFailed",
  });
}
