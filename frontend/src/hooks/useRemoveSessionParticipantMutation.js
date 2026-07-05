// Removes a participant from a session or lets the current user leave it.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNoContentStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { removeSessionParticipant } from "../data/sessionsApi";

export function useRemoveSessionParticipantMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, userId }) => {
      let response;

      try {
        response = await removeSessionParticipant({ sessionId, userId });
      } catch {
        throw buildNetworkError("errors.sessionParticipantRemove.network");
      }

      if (isNoContentStatus(response.status)) {
        return true;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.sessionParticipantRemove.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionParticipantRemove.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.sessionParticipantRemove.conflict", null, response.message);
      }

      throw buildRequestError("errors.sessionParticipantRemove.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, variables) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["sessions"] }),
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(variables.sessionId)] }),
        queryClient.invalidateQueries({ queryKey: ["session-participants", String(variables.sessionId)] }),
      ]);
    },
  });
}
