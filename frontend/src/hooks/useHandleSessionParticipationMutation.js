// Accepts or rejects pending requests for a private session.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { handleSessionParticipation } from "../data/sessionsApi";

export function useHandleSessionParticipationMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, userId, status }) => {
      let response;

      try {
        response = await handleSessionParticipation({ sessionId, userId, status });
      } catch {
        throw buildNetworkError("errors.sessionRequests.network");
      }

      if (response.status === 200 && response.item) {
        return response.item;
      }

      if (isUnauthorizedStatus(response.status)) {
        if (response.status === 403) {
          throw buildAppError("errors.sessionRequests.forbidden", null, response.message);
        }

        throw buildAppError("errors.auth.sessionExpired");
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionRequests.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.sessionRequests.conflict", null, response.message);
      }

      throw buildRequestError("errors.sessionRequests.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, variables) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["session-participants", String(variables.sessionId)] }),
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(variables.sessionId)] }),
      ]);
    },
  });
}
