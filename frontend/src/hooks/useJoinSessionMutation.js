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

export function useJoinSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, email }) => {
      let response;
      const trimmedEmail = typeof email === "string" ? email.trim() : "";

      if (!trimmedEmail) {
        throw buildAppError("errors.sessionJoin.missingEmail");
      }

      try {
        response = await joinSession({ sessionId, email: trimmedEmail });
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
    onSuccess: async (_result, variables) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(variables.sessionId)] }),
        queryClient.invalidateQueries({ queryKey: ["sessions"] }),
        queryClient.invalidateQueries({ queryKey: ["session-participants", String(variables.sessionId)] }),
      ]);
    },
  });
}
