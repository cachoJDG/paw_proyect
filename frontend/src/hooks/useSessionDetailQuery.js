// Loads the session detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchSessionDetail } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useSessionDetailQuery({ sessionId, onUnauthorized, enabled = true }) {
  const isQueryEnabled = Boolean(sessionId) && enabled;

  const query = useQuery({
    queryKey: ["session-detail", String(sessionId)],
    queryFn: ({ signal }) => fetchSessionDetail({ sessionId, signal }),
    enabled: isQueryEnabled,
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

  if (!isQueryEnabled) {
    return initialState;
  }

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
      error: buildNetworkError("errors.sessionDetail.network"),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (isUnauthorizedStatus(responseStatus)) {
    return {
      ...initialState,
      status: "unauthorized",
      error: buildUnauthorizedError(),
    };
  }

  if (isForbiddenStatus(responseStatus)) {
    return {
      ...initialState,
      status: "forbidden",
      error: buildAppError("errors.sessionDetail.forbidden", null, query.data.message),
    };
  }

  if (isNotFoundStatus(responseStatus)) {
    return {
      ...initialState,
      status: "not_found",
      error: buildRequestError("errors.sessionDetail.notFound", responseStatus, query.data.message),
    };
  }

  if (responseStatus !== 200 || !query.data.item) {
    return {
      ...initialState,
      status: "error",
      error: buildRequestError("errors.sessionDetail.requestFailed", responseStatus, query.data.message),
    };
  }

  return {
    status: "success",
    item: query.data.item,
    error: null,
  };
}
