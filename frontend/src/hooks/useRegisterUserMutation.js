// Registers a new user against the REST API (happy path).
import { useMutation } from "@tanstack/react-query";
import { buildNetworkError, buildRequestError } from "../data/apiErrors";
import { registerUser } from "../data/usersApi";

export function useRegisterUserMutation() {
  return useMutation({
    mutationFn: async ({ email, password, firstName, lastName }) => {
      let response;

      try {
        response = await registerUser({ email, password, firstName, lastName });
      } catch {
        throw buildNetworkError("errors.register.network");
      }

      if (response.status === 201) {
        return response;
      }

      throw buildRequestError("errors.register.requestFailed", response.status, response.message);
    },
  });
}
