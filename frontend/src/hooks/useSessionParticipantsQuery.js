// Loads accepted session participants with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { PARTICIPATION_STATUS } from "../constants/domain";
import {
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isNoContentStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchSessionParticipants } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  error: null,
};

export function useSessionParticipantsQuery({ sessionId, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["session-participants", sessionId, PARTICIPATION_STATUS.accepted],
    queryFn: ({ signal }) => fetchSessionParticipants({
      sessionId,
      status: PARTICIPATION_STATUS.accepted,
      signal,
    }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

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
      error: buildNetworkError("errors.participants.network"),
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
      error: buildRequestError("errors.participants.requestFailed", responseStatus),
    };
  }

  return {
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    error: null,
  };
}
