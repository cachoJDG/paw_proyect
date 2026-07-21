// Invites a user to a session by email.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { inviteToSession } from "../data/sessionsApi";

export function useInviteToSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, email }) => {
      let response;

      try {
        response = await inviteToSession({ sessionId, email });
      } catch {
        throw buildNetworkError("errors.sessionInvite.network");
      }

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (isUnauthorizedStatus(response.status)) {
        if (response.status === 403) {
          throw buildAppError("errors.sessionInvite.forbidden", null, response.message);
        }

        throw buildAppError("errors.auth.sessionExpired");
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionInvite.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.sessionInvite.conflict", null, response.message);
      }

      if (response.status === 400) {
        throw buildAppError("errors.sessionInvite.invalid", null, response.message);
      }

      throw buildRequestError("errors.sessionInvite.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, variables) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["session-participants", String(variables.sessionId)] }),
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(variables.sessionId)] }),
      ]);
    },
  });
}
