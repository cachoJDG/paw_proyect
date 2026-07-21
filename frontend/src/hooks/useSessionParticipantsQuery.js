// Loads session participants by status with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { PARTICIPATION_STATUS } from "../constants/domain";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNoContentStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchSessionParticipants } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  error: null,
};

export function useSessionParticipantsQuery({
  sessionId,
  status = PARTICIPATION_STATUS.accepted,
  enabled = true,
  onUnauthorized,
  requestErrorKey = "errors.participants.requestFailed",
  networkErrorKey = "errors.participants.network",
}) {
  const query = useQuery({
    queryKey: ["session-participants", String(sessionId), status],
    enabled,
    queryFn: ({ signal }) => fetchSessionParticipants({
      sessionId,
      status,
      signal,
    }),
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
    return {
      ...initialState,
      status: "loading",
    };
  }

  if (query.isError) {
    return {
      ...initialState,
      status: "error",
      error: buildNetworkError(networkErrorKey),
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
      error: buildAppError(requestErrorKey, null, query.data.message),
    };
  }

  if (isNoContentStatus(responseStatus)) {
    return {
      status: "empty",
      items: [],
      error: null,
    };
  }

  if (responseStatus !== 200) {
    return {
      status: "error",
      items: [],
      error: buildRequestError(requestErrorKey, responseStatus, query.data.message),
    };
  }

  return {
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    error: null,
  };
}
