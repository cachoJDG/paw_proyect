// Applies auth headers and token sync on top of the base client.
import { API_HEADERS } from "../constants/api";
import { AUTH_SCHEMES } from "../constants/auth";
import apiClient from "./apiClient";
import {
  getStoredAccessToken,
  getStoredRefreshToken,
  isJwtExpired,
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
  const refreshToken = getStoredRefreshToken();
  const requestToken = accessToken && isJwtExpired(accessToken) && refreshToken
    ? refreshToken
    : accessToken;

  const response = await apiClient.request({
    ...config,
    headers: {
      ...config.headers,
      ...(requestToken && !config.headers?.[API_HEADERS.authorization]
        ? { [API_HEADERS.authorization]: `${AUTH_SCHEMES.bearer} ${requestToken}` }
        : {}),
    },
  });

  const syncedResponse = syncTokensFromResponse(response);

  if (syncedResponse.status !== 401) {
    return syncedResponse;
  }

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
