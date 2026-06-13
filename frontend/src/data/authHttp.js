// Applies auth headers and token sync on top of the base client.
import { API_HEADERS } from "../constants/api";
import { AUTH_SCHEMES } from "../constants/auth";
import apiClient from "./apiClient";
import {
  getStoredAccessToken,
  getStoredRefreshToken,
  saveJwtTokensFromHeaders,
} from "./authStorage";

function syncTokensFromResponse(response) {
  saveJwtTokensFromHeaders(response.headers);
  return response;
}

export async function sendAuthorizedRequest({ authorization, ...config }) {
  const response = await apiClient.request({
    ...config,
    headers: {
      ...config.headers,
      [API_HEADERS.authorization]: authorization,
    },
  });

  return syncTokensFromResponse(response);
}

export async function sendAuthenticatedRequest(config) {
  const accessToken = getStoredAccessToken();

  const response = await apiClient.request({
    ...config,
    headers: {
      ...config.headers,
      ...(accessToken && !config.headers?.[API_HEADERS.authorization]
        ? { [API_HEADERS.authorization]: `${AUTH_SCHEMES.bearer} ${accessToken}` }
        : {}),
    },
  });

  const syncedResponse = syncTokensFromResponse(response);

  if (syncedResponse.status !== 401) {
    return syncedResponse;
  }

  const refreshToken = getStoredRefreshToken();

  if (!refreshToken) {
    return syncedResponse;
  }

  const refreshedResponse = await apiClient.request({
    ...config,
    headers: {
      ...config.headers,
      [API_HEADERS.authorization]: `${AUTH_SCHEMES.bearer} ${refreshToken}`,
    },
  });

  return syncTokensFromResponse(refreshedResponse);
}
