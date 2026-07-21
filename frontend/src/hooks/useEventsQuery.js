// Loads the events list state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchEventsPage } from "../data/eventsApi";
import { buildPaginatedQueryState } from "./queryState";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

export function useEventsQuery({ page, filters, onUnauthorized }) {
  const { sessionId, joinedBy, pageSize, startDate, endDate, finished } = filters;

  const query = useQuery({
    queryKey: ["events", page, sessionId, joinedBy, pageSize, startDate, endDate, finished],
    queryFn: ({ signal }) => fetchEventsPage({
      page,
      filters: { sessionId, joinedBy, pageSize, startDate, endDate, finished },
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
    networkErrorKey: "errors.events.network",
    requestErrorKey: "errors.events.requestFailed",
  });
}
