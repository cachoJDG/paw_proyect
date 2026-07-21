// Marks an event as finished and invalidates related cached data.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isForbiddenStatus,
  isNotFoundStatus,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { updateEvent } from "../data/eventsApi";

export function useFinishEventMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (eventId) => {
      let response;

      try {
        response = await updateEvent({ eventId, payload: { hasFinished: true } });
      } catch {
        throw buildNetworkError("errors.eventFinish.network");
      }

      if (response.status === 200 || response.status === 204) {
        return true;
      }

      if (isUnauthorizedStatus(response.status)) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (isForbiddenStatus(response.status)) {
        throw buildAppError("errors.eventFinish.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.eventDetail.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.eventFinish.invalid", null, response.message);
      }

      throw buildRequestError("errors.eventFinish.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, eventId) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["events"] }),
        queryClient.invalidateQueries({ queryKey: ["event-summary", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["event-detail", String(eventId)] }),
      ]);
    },
  });
}

export default useFinishEventMutation;
