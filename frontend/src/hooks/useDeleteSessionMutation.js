// Deletes a session and refreshes related cached data.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNoContentStatus,
  isNotFoundStatus,
} from "../data/apiErrors";
import { deleteSession } from "../data/sessionsApi";

export function useDeleteSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (sessionId) => {
      let response;

      try {
        response = await deleteSession({ sessionId });
      } catch {
        throw buildNetworkError("errors.sessionDelete.network");
      }

      if (isNoContentStatus(response.status)) {
        return true;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.sessionDelete.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.sessionDelete.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, sessionId) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["sessions"] }),
        queryClient.removeQueries({ queryKey: ["session-detail", String(sessionId)] }),
        queryClient.removeQueries({ queryKey: ["session-participants", String(sessionId)] }),
      ]);
    },
  });
}
