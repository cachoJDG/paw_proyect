// Mutation hook for uploading a new image.
import { useMutation } from "@tanstack/react-query";
import {
  buildAppError,
  buildNetworkError,
  buildRequestError,
} from "../data/apiErrors";
import { uploadImage } from "../data/imagesApi";

export function useUploadImageMutation() {
  return useMutation({
    mutationFn: async ({ file }) => {
      let response;

      try {
        response = await uploadImage({ file });
      } catch {
        throw buildNetworkError("errors.imageUpload.network");
      }

      if (response.status === 201 && response.item) {
        return response.item;
      }

      if (response.status === 401) {
        throw buildAppError("errors.auth.sessionExpired");
      }

      if (response.status === 403) {
        throw buildAppError("errors.imageUpload.forbidden", null, response.message);
      }

      throw buildRequestError("errors.imageUpload.requestFailed", response.status, response.message);
    },
  });
}
