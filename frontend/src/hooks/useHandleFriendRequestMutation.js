// Accepts or rejects a friend request and refreshes related queries.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNoContentStatus,
  isNotFoundStatus,
} from "../data/apiErrors";
import { acceptFriendRequest, rejectFriendRequest } from "../data/usersApi";

export function useHandleFriendRequestMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ action, requestId }) => {
      let response;

      try {
        response = action === "accept"
          ? await acceptFriendRequest({ requestId })
          : await rejectFriendRequest({ requestId });
      } catch {
        throw buildNetworkError("errors.friendRequests.network");
      }

      if (isNoContentStatus(response.status)) {
        return response;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.friendRequests.forbidden", null, response.message);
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
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["friend-requests"] }),
        queryClient.invalidateQueries({ queryKey: ["users"] }),
      ]);
    },
  });
}
