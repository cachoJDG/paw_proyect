// Updates a session and refreshes related cached data.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
} from "../data/apiErrors";
import { updateSession } from "../data/sessionsApi";

export function useUpdateSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, payload }) => {
      let response;

      try {
        response = await updateSession({ sessionId, payload });
      } catch {
        throw buildNetworkError("errors.sessionUpdate.network");
      }

      if (response.status === 200 && response.item) {
        return response.item;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.sessionUpdate.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.sessionDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.sessionUpdate.requestFailed", response.status, response.message);
    },
    onSuccess: async (updatedSession) => {
      queryClient.setQueryData(["session-detail", String(updatedSession.id)], {
        status: 200,
        item: updatedSession,
      });

      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["session-detail", String(updatedSession.id)] }),
        queryClient.invalidateQueries({ queryKey: ["sessions"] }),
      ]);
    },
  });
}
