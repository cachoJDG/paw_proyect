// Mutation hook for changing the current user's password.
import { useMutation } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
} from "../data/apiErrors";
import { changePassword } from "../data/usersApi";

export function useChangePasswordMutation() {
  return useMutation({
    mutationFn: async ({ userId, oldPassword, newPassword }) => {
      let response;

      try {
        response = await changePassword({ userId, oldPassword, newPassword });
      } catch {
        throw buildNetworkError("errors.changePassword.network");
      }

      if (response.status === 204 || response.status === 200) {
        return true;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.changePassword.wrongPassword", null, response.message);
      }

      throw buildRequestError("errors.changePassword.requestFailed", response.status, response.message);
    },
  });
}
