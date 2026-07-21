// Sends a friend request and refreshes related queries.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
} from "../data/apiErrors";
import { createFriendRequest } from "../data/usersApi";

export function useCreateFriendRequestMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ payload }) => {
      let response;

      try {
        response = await createFriendRequest({ payload });
      } catch {
        throw buildNetworkError("errors.friendRequests.network");
      }

      if (response.status === 201) {
        return response;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.friendRequests.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.friendRequests.conflict", null, response.message);
      }

      throw buildRequestError("errors.friendRequests.requestFailed", response.status, response.message);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["friend-requests"] });
    },
  });
}
