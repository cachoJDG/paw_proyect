// Handles the initial login handshake with the API.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import { sendAuthorizedRequest } from "./authHttp";
import { extractApiErrorMessage } from "./apiErrors";
import {
  buildBasicAuthorization,
  getStoredAccessToken,
  saveJwtTokensFromHeaders,
} from "./authStorage";

export async function authenticateWithBasicCredentials({ email, password }) {
  const response = await sendAuthorizedRequest({
    method: "get",
    url: API_ROUTES.sessions,
    params: { page: 1 },
    authorization: buildBasicAuthorization(email, password),
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionList,
    },
    validateStatus: () => true,
  });

  const accessToken = saveJwtTokensFromHeaders(response.headers) ?? getStoredAccessToken();
  
  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    errorType: response.data?.error ?? null,
    accessToken,
  };
}
