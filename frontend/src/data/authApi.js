import apiClient from "./apiClient";
import {
  buildBasicAuthorization,
  getStoredAccessToken,
  saveJwtTokensFromHeaders,
} from "./authStorage";

const SESSIONS_ACCEPT = "application/vnd.sportrack.session.v1+json";

export async function authenticateWithBasicCredentials({ email, password }) {
  const response = await apiClient.get("/api/sessions", {
    params: { page: 1 },
    headers: {
      Accept: SESSIONS_ACCEPT,
      Authorization: buildBasicAuthorization(email, password),
    },
    validateStatus: () => true,
  });

  const accessToken = saveJwtTokensFromHeaders(response.headers) ?? getStoredAccessToken();

  return {
    status: response.status,
    accessToken,
  };
}
