// Cancels an event and invalidates related cached data.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNoContentStatus,
  isNotFoundStatus,
} from "../data/apiErrors";
import { cancelEvent } from "../data/eventsApi";

export function useCancelEventMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (eventId) => {
      let response;

      try {
        response = await cancelEvent({ eventId });
      } catch {
        throw buildNetworkError("errors.eventCancel.network");
      }

      if (isNoContentStatus(response.status)) {
        return true;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.eventCancel.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.eventDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.eventCancel.requestFailed", response.status, response.message);
    },
    onSuccess: async (_result, eventId) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["events"] }),
        queryClient.removeQueries({ queryKey: ["event-detail", String(eventId)] }),
        queryClient.removeQueries({ queryKey: ["event-summary", String(eventId)] }),
      ]);
    },
  });
}
export default useCancelEventMutation;
