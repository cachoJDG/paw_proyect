// Loads accepted session participants with React Query.
import { useQuery } from "@tanstack/react-query";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { fetchSessionParticipants } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionParticipantsQuery({ sessionId }) {
  const query = useQuery({
    queryKey: ["session-participants", sessionId, PARTICIPATION_STATUS.accepted],
    queryFn: ({ signal }) => fetchSessionParticipants({
      sessionId,
      status: PARTICIPATION_STATUS.accepted,
      signal,
    }),
  });

  const responseStatus = query.data?.status;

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
      error: buildError("errors.participants.network"),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (responseStatus === 204) {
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
      error: buildError("errors.participants.requestFailed"),
    };
  }

  return {
    status: query.data.items.length > 0 ? "success" : "empty",
    items: query.data.items,
    error: null,
  };
}
