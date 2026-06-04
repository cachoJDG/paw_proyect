// Loads the session detail state with React Query.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { fetchSessionDetail } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionDetailQuery({ sessionId, onUnauthorized }) {
  const query = useQuery({
    queryKey: ["session-detail", sessionId],
    queryFn: ({ signal }) => fetchSessionDetail({ sessionId, signal }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (responseStatus === 401 || responseStatus === 403) {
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
      error: buildError("errors.sessionDetail.network"),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (responseStatus === 401 || responseStatus === 403) {
    return {
      ...initialState,
      status: "unauthorized",
      error: buildError("errors.auth.sessionExpired"),
    };
  }

  if (responseStatus === 404) {
    return {
      ...initialState,
      status: "not_found",
      error: buildError("errors.sessionDetail.notFound"),
    };
  }

  if (responseStatus !== 200 || !query.data.item) {
    return {
      ...initialState,
      status: "error",
      error: buildError("errors.sessionDetail.requestFailed", { status: responseStatus }),
    };
  }

  return {
    status: "success",
    item: query.data.item,
    error: null,
  };
}
