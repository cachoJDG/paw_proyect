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

  if (import.meta.env.DEV) {
    const headerDump = typeof response.headers?.toJSON === "function"
      ? response.headers.toJSON()
      : response.headers;

    console.info("[auth] login attempt", {
      status: response.status,
      hasAccessToken: Boolean(accessToken),
      headers: headerDump,
    });
  }

  return {
    status: response.status,
    accessToken,
  };
}
