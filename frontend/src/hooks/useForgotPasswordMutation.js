// Starts the forgot-password flow.
import { useMutation } from "@tanstack/react-query";
import { buildAppError, buildNetworkError, buildRequestError, isNoContentStatus } from "../data/apiErrors";
import { requestPasswordReset } from "../data/usersApi";

export function useForgotPasswordMutation() {
  return useMutation({
    mutationFn: async ({ email }) => {
      let response;

      try {
        response = await requestPasswordReset({ email });
      } catch {
        throw buildNetworkError("errors.passwordForgot.network");
      }

      if (isNoContentStatus(response.status)) {
        return response;
      }

      if (response.status === 404) {
        throw buildAppError("errors.passwordForgot.notFound", null, response.message);
      }

      throw buildRequestError("errors.passwordForgot.requestFailed", response.status, response.message);
    },
  });
}
