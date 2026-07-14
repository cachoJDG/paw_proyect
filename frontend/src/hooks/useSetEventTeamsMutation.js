// Updates team assignments for an event and invalidates related query caches.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { buildAppError, buildNetworkError, buildRequestError, buildUnauthorizedError, isForbiddenStatus, isUnauthorizedStatus } from "../data/apiErrors";
import { setEventTeams } from "../data/eventsApi";

export function useSetEventTeamsMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ eventId, teamAssignments }) => {
      let response;

      try {
        response = await setEventTeams({ eventId, teamAssignments });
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
        throw buildAppError("errors.eventTeams.forbidden");
      }

      throw buildRequestError("errors.events.requestFailed", response.status, response.message);
    },
    onSuccess: async (_, { eventId }) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["event-teams", String(eventId)] }),
        queryClient.invalidateQueries({ queryKey: ["event-detail", String(eventId)] }),
      ]);
    },
  });
}
