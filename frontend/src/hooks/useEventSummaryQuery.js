// Loads the basic event summary state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildAppError,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchEventSummary } from "../data/eventsApi";
import { buildEntityQueryState } from "./queryState";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

export function useEventSummaryQuery({ eventId, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["event-summary", String(eventId)],
    queryFn: ({ signal }) => fetchEventSummary({ eventId, signal }),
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
    networkErrorKey: "errors.eventDetail.network",
    requestErrorKey: "errors.eventDetail.requestFailed",
    notFoundErrorKey: "errors.eventDetail.notFound",
    getForbiddenState: (data) => ({
      ...initialState,
      status: "forbidden",
      error: buildAppError("errors.eventDetail.forbidden", null, data.message),
    }),
    getEmptyState: () => ({
      status: "empty",
      item: null,
      error: null,
    }),
  });
}
