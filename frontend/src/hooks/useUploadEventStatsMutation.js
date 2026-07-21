// Uploads event stats and invalidates related query caches.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { buildAppError, buildNetworkError, buildRequestError, buildUnauthorizedError, isForbiddenStatus, isUnauthorizedStatus } from "../data/apiErrors";
import { uploadEventStats } from "../data/eventsApi";

export function useUploadEventStatsMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ eventId, sport, payload }) => {
      let response;

      try {
        response = await uploadEventStats({ eventId, sport, payload });
      } catch {
        throw buildNetworkError("errors.events.network");
      }

      if (response.status === 201 || response.status === 200 || response.status === 204) {
        return true;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildUnauthorizedError();
      }

      if (isForbiddenStatus(response.status)) {
        throw buildAppError("errors.eventStats.forbidden");
      }

      throw buildRequestError("errors.events.requestFailed", response.status, response.message);
    },
    onSuccess: async (_, { eventId }) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["event-summary", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["event-detail", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["events"] }),
      ]);
    },
  });
}
