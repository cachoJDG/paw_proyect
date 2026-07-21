// Completes the password reset flow using a backend-issued token.
import { useMutation } from "@tanstack/react-query";
import { buildAppError, buildNetworkError, buildRequestError, isNoContentStatus } from "../data/apiErrors";
import { resetPasswordWithToken } from "../data/usersApi";

export function useResetPasswordMutation() {
  return useMutation({
    mutationFn: async ({ userId, password, requestToken }) => {
      let response;

      try {
        response = await resetPasswordWithToken({ userId, password, requestToken });
      } catch {
        throw buildNetworkError("errors.passwordReset.network");
      }

      if (isNoContentStatus(response.status)) {
        return response;
      }

      if (response.status === 404) {
        throw buildAppError("errors.passwordReset.notFound", null, response.message);
      }

      if (response.status === 409) {
        throw buildAppError("errors.passwordReset.invalidToken", null, response.message);
      }

      throw buildRequestError("errors.passwordReset.requestFailed", response.status, response.message);
    },
  });
}
