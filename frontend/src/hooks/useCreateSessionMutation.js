// Creates a session and invalidates the sessions list cache.
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { createSession } from "../data/sessionsApi";

function buildError(key, values) {
  return { key, values };
}

export function useCreateSessionMutation() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (payload) => {
      const response = await createSession({ payload });

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (response.status === 401 || response.status === 403) {
        throw buildError("errors.auth.sessionExpired");
      }

      throw buildError("errors.sessionCreate.requestFailed", { status: response.status });
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["sessions"] });
    },
  });
}
