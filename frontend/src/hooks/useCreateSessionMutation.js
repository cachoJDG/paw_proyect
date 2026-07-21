// Creates a session and invalidates the sessions list cache.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { buildNetworkError, buildRequestError, buildUnauthorizedError, isUnauthorizedStatus } from "../data/apiErrors";
import { createSession } from "../data/sessionsApi";

export function useCreateSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (payload) => {
      let response;

      try {
        response = await createSession({ payload });
      } catch {
        throw buildNetworkError("errors.sessionCreate.network");
      }

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildUnauthorizedError();
      }

      throw buildRequestError("errors.sessionCreate.requestFailed", response.status, response.message);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["sessions"] });
    },
  });
}
