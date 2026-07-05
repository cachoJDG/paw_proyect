// Loads the event stats detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNoContentStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchEventDetail } from "../data/eventsApi";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useEventDetailQuery({ eventId, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["event-detail", String(eventId)],
    queryFn: ({ signal }) => fetchEventDetail({ eventId, signal }),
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
      error: buildNetworkError("errors.eventDetail.network"),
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
      error: buildAppError("errors.eventDetail.forbidden", null, query.data.message),
    };
  }

  if (isNotFoundStatus(responseStatus)) {
    return {
      ...initialState,
      status: "not_found",
      error: buildRequestError("errors.eventDetail.notFound", responseStatus, query.data.message),
    };
  }

  if (isNoContentStatus(responseStatus)) {
    return {
      status: "empty",
      item: {
        sport: null,
        team1: [],
        team2: [],
        unassigned: [],
      },
      error: null,
    };
  }

  if (responseStatus !== 200 || !query.data.item) {
    return {
      ...initialState,
      status: "error",
      error: buildRequestError("errors.eventDetail.requestFailed", responseStatus, query.data.message),
    };
  }

  return {
    status: "success",
    item: query.data.item,
    error: null,
  };
}
