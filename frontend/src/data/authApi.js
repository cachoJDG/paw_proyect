// Handles the initial login handshake with the API.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import apiClient from "./apiClient";
import {
  buildBasicAuthorization,
  getStoredAccessToken,
  saveJwtTokensFromHeaders,
} from "./authStorage";

export async function authenticateWithBasicCredentials({ email, password }) {
  const response = await apiClient.get(API_ROUTES.sessions, {
    params: { page: 1 },
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionList,
      [API_HEADERS.authorization]: buildBasicAuthorization(email, password),
    },
    validateStatus: () => true,
  });

  const accessToken = saveJwtTokensFromHeaders(response.headers) ?? getStoredAccessToken();

  return {
    status: response.status,
    accessToken,
  };
}
