// Joins an event and invalidates the related caches.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  buildUnauthorizedError,
  isForbiddenStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { joinEvent } from "../data/eventsApi";
import { buildJoinEventPayload } from "../data/helpers/events";

export function useJoinEventMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ eventId, userId }) => {
      let response;

      try {
        response = await joinEvent({
          eventId,
          payload: buildJoinEventPayload(userId),
        });
      } catch {
        throw buildNetworkError("errors.eventJoin.network");
      }

      if (response.status === 201) {
        return response;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildUnauthorizedError();
      }

      if (isForbiddenStatus(response.status)) {
        throw buildAppError("errors.eventJoin.forbidden", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.eventJoin.conflict", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.eventDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.eventJoin.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, { eventId }) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["events"] }),
        queryClient.invalidateQueries({ queryKey: ["event-detail", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["event-summary", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["event-teams", String(eventId)] }),
      ]);
    },
  });
}
