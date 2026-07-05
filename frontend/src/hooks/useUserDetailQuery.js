// Loads the current user detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchUserDetail } from "../data/usersApi";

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

  if (!enabled) {
    return initialState;
  }

  if (query.isPending) {
    return { ...initialState, status: "loading" };
  }

  if (query.isError) {
    return { ...initialState, status: "error", error: buildNetworkError("errors.userDetail.network") };
  }

  if (!query.data) {
    return initialState;
  }

  if (isUnauthorizedStatus(responseStatus)) {
    return { ...initialState, status: "unauthorized", error: buildUnauthorizedError() };
  }

  if (isNotFoundStatus(responseStatus)) {
    return { ...initialState, status: "not_found", error: buildRequestError("errors.userDetail.notFound", responseStatus, query.data.message) };
  }

  if (responseStatus !== 200 || !query.data.item) {
    return { ...initialState, status: "error", error: buildRequestError("errors.userDetail.requestFailed", responseStatus, query.data.message) };
  }

  return { status: "success", item: query.data.item, error: null };
}
