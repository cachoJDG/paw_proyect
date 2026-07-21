// Creates an event and invalidates the events list cache.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { buildNetworkError, buildRequestError, buildUnauthorizedError, isUnauthorizedStatus } from "../data/apiErrors";
import { createEvent } from "../data/eventsApi";

export function useCreateEventMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (payload) => {
      let response;

      try {
        response = await createEvent({ payload });
      } catch {
        throw buildNetworkError("errors.events.network");
      }

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildUnauthorizedError();
      }

      throw buildRequestError("errors.events.requestFailed", response.status, response.message);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["events"] });
    },
  });
}
