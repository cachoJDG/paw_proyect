// Loads the session detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildAppError,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchSessionDetail } from "../data/sessionsApi";
import { buildEntityQueryState } from "./queryState";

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

  return buildEntityQueryState({
    query,
    initialState,
    enabled: isQueryEnabled,
    networkErrorKey: "errors.sessionDetail.network",
    requestErrorKey: "errors.sessionDetail.requestFailed",
    notFoundErrorKey: "errors.sessionDetail.notFound",
    getForbiddenState: (data) => ({
      ...initialState,
      status: "forbidden",
      error: buildAppError("errors.sessionDetail.forbidden", null, data.message),
    }),
  });
}
