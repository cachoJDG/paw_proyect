// Loads the current user's own participation status for a session.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import { isUnauthorizedStatus } from "../data/apiErrors";
import { fetchMyParticipation } from "../data/sessionsApi";

export function myParticipationQueryKey(sessionId, userId) {
  return ["my-participation", String(sessionId), userId ?? null];
}

// Returns the stored joinType ("ACCEPTED" | "PENDING" | "REJECTED") or null
// when the user has no participation for the session.
export function useMyParticipationQuery({ sessionId, userId, enabled = true, onUnauthorized }) {
  const isEnabled = enabled && Boolean(sessionId) && Boolean(userId);

  const query = useQuery({
    queryKey: myParticipationQueryKey(sessionId, userId),
    enabled: isEnabled,
    queryFn: ({ signal }) => fetchMyParticipation({ sessionId, userId, signal }),
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

  if (!isEnabled || responseStatus !== 200) {
    return null;
  }

  return query.data.joinType;
}
