// Joins a public session or sends a private join request.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { joinSession } from "../data/sessionsApi";
import { useAuth } from "./useAuth";

export function useJoinSessionMutation() {
  const queryClient = useQueryClient();
  const { currentUserEmail } = useAuth();

  return useMutation({
    mutationFn: async (sessionId) => {
      let response;

      if (!currentUserEmail) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      try {
        response = await joinSession({ sessionId, email: currentUserEmail });
      } catch {
        throw buildNetworkError("errors.sessionJoin.network");
      }

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 409) {
        throw buildAppError("errors.sessionJoin.conflict", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.sessionJoin.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, sessionId) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(sessionId)] }),
        queryClient.invalidateQueries({ queryKey: ["sessions"] }),
        queryClient.invalidateQueries({ queryKey: ["session-participants", String(sessionId)] }),
      ]);
    },
  });
}
