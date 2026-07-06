// Loads the current user detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchUserDetail } from "../data/usersApi";
import { buildEntityQueryState } from "./queryState";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useUserDetailQuery({ userId, enabled = true, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["user-detail", String(userId)],
    enabled,
    queryFn: ({ signal }) => fetchUserDetail({ userId, signal }),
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
    networkErrorKey: "errors.userDetail.network",
    requestErrorKey: "errors.userDetail.requestFailed",
    notFoundErrorKey: "errors.userDetail.notFound",
  });
}
