// Loads team assignments for an event using React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchEventTeams } from "../data/eventsApi";

const initialState = {
  status: "idle",
  items: [],
  error: null,
};

export function useEventTeamsQuery({ eventId, onUnauthorized, enabled = true }) {
  const isQueryEnabled = Boolean(eventId) && enabled;

  const query = useQuery({
    queryKey: ["event-teams", String(eventId)],
    queryFn: ({ signal }) => fetchEventTeams({ eventId, signal }),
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
      error: buildNetworkError("errors.events.network"),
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
      error: buildRequestError("errors.eventDetail.forbidden", responseStatus, query.data.message),
    };
  }

  if (isNotFoundStatus(responseStatus)) {
    return {
      ...initialState,
      status: "not_found",
      error: buildRequestError("errors.eventDetail.notFound", responseStatus, query.data.message),
    };
  }

  if (responseStatus !== 200) {
    return {
      ...initialState,
      status: "error",
      error: buildRequestError("errors.events.requestFailed", responseStatus, query.data.message),
    };
  }

  return {
    status: "success",
    items: query.data.items,
    error: null,
  };
}
