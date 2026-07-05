// Updates the current user details and refreshes related cached data.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
  isNotFoundStatus,
} from "../data/apiErrors";
import { updateUserDetail } from "../data/usersApi";

export function useUpdateUserDetailMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ userId, payload }) => {
      let response;

      try {
        response = await updateUserDetail({ userId, payload });
      } catch {
        throw buildNetworkError("errors.userUpdate.network");
      }

      if (response.status === 200 && response.item) {
        return response.item;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.userUpdate.forbidden", null, response.message);
      }

      if (isNotFoundStatus(response.status)) {
        throw buildAppError("errors.userDetail.notFound", null, response.message);
      }

      throw buildRequestError("errors.userUpdate.requestFailed", response.status, response.message);
    },
    onSuccess: async (updatedUser, variables) => {
      queryClient.setQueryData(["user-detail", String(variables.userId)], {
        status: 200,
        item: updatedUser,
      });

      await queryClient.invalidateQueries({ queryKey: ["user-detail"] });
    },
  });
}
