// REST endpoints for the users module.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import { sendAuthenticatedRequest } from "./authHttp";

export async function fetchUserDetail({ userId, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.userDetail(userId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userDetail,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function updateUserDetail({ userId, payload }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: API_ROUTES.userDetail(userId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userDetail,
      [API_HEADERS.accept]: API_ACCEPT.userDetail,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}
