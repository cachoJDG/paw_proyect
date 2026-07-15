// Updates event details and invalidates related query caches.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { buildAppError, buildNetworkError, buildRequestError, buildUnauthorizedError, isForbiddenStatus, isUnauthorizedStatus } from "../data/apiErrors";
import { updateEvent } from "../data/eventsApi";

export function useUpdateEventMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ eventId, payload }) => {
      let response;

      try {
        response = await updateEvent({ eventId, payload });
      } catch {
        throw buildNetworkError("errors.events.network");
      }

      if (response.status === 204 || response.status === 200) {
        return true;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildUnauthorizedError();
      }

      if (isForbiddenStatus(response.status)) {
        throw buildAppError("errors.eventUpdate.forbidden");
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
