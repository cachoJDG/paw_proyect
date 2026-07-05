// Loads the events list state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isNoContentStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchEventsPage } from "../data/eventsApi";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

export function useEventsQuery({ page, filters, onUnauthorized }) {
  const { sessionId, joinedBy, pageSize, startDate, endDate } = filters;

  const query = useQuery({
    queryKey: ["events", page, sessionId, joinedBy, pageSize, startDate, endDate],
    queryFn: ({ signal }) => fetchEventsPage({
      page,
      filters: { sessionId, joinedBy, pageSize, startDate, endDate },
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

  if (isNoContentStatus(responseStatus)) {
    return {
      status: "empty",
      items: [],
      links: query.data.links,
      totalCount: 0,
      error: null,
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
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    links: query.data.links,
    totalCount: query.data.totalCount,
    error: null,
  };
}
