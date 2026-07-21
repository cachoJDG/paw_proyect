// REST endpoints for the images module.
import { API_HEADERS, API_ROUTES } from "../constants/api";
import apiClient from "./apiClient";
import { extractApiErrorMessage } from "./apiErrors";
import { sendAuthenticatedRequest } from "./authHttp";
import { parseMaxAgeSeconds } from "./http";
import { getCachedImageBlob, rememberImageBlob } from "./imageCache";

/**
 * Fetches the raw bytes of an image as a Blob.
 * This is public and does not require authentication.
 *
 * @param {Object} params
 * @param {number|string} params.imageId - Unique image identifier.
 * @param {AbortSignal} [params.signal] - Abort signal.
 * @returns {Promise<{ status: number, data: Blob|null }>}
 */
export async function fetchImageBlob({ imageId, signal }) {
  // Serve from the app-level cache while the server-advertised max-age is
  // still fresh, without hitting the network at all.
  const cachedBlob = getCachedImageBlob(imageId);
  if (cachedBlob) {
    return { status: 200, data: cachedBlob };
  }

  const response = await apiClient.request({
    method: "get",
    url: API_ROUTES.imageDetail(imageId),
    responseType: "blob",
    signal,
    validateStatus: () => true,
  });

  if (response.status === 200 && response.data) {
    rememberImageBlob(imageId, response.data, parseMaxAgeSeconds(response.headers[API_HEADERS.cacheControl]));
    return { status: 200, data: response.data };
  }

  return { status: response.status, data: null };
}

/**
 * Uploads a binary image file to the server.
 * Requires the user to be authenticated.
 *
 * @param {Object} params
 * @param {File|Blob} params.file - Binary file of the photo.
 * @returns {Promise<{ status: number, item: Object|null, location: string|null }>}
 */
export async function uploadImage({ file }) {
  const formData = new FormData();
  formData.append("image", file);

  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.images,
    data: formData,
    headers: {
      [API_HEADERS.contentType]: "multipart/form-data",
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.status === 201 && response.data ? response.data : null,
    location: response.headers.location ?? null,
  };
}
