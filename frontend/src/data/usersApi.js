// REST endpoints for the users module.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import apiClient from "./apiClient";
import { sendAuthenticatedRequest } from "./authHttp";
import { parseLinkHeader } from "./http";
import {
  normalizeFriendRequest,
  normalizeUserDetail,
} from "./helpers/users";

function readArrayPayload(data) {
  if (Array.isArray(data)) {
    return data;
  }

  if (typeof data === "string") {
    try {
      const parsed = JSON.parse(data);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  return [];
}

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
    item: response.data && typeof response.data === "object" ? normalizeUserDetail(response.data) : null,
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
    item: response.data && typeof response.data === "object" ? normalizeUserDetail(response.data) : null,
  };
}

export async function requestPasswordReset({ email }) {
  const response = await apiClient.request({
    method: "post",
    url: API_ROUTES.users,
    data: { email },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userForgotPassword,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
  };
}

export async function resetPasswordWithToken({ userId, password, requestToken }) {
  const response = await apiClient.request({
    method: "patch",
    url: API_ROUTES.userDetail(userId),
    data: { password, requestToken },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userPasswordChange,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
  };
}

export async function fetchFriendRequests({ page = 1, filters = {}, currentUserId, signal }) {
  const requestParams = {
    page,
    pageSize: 18,
    sentBy: filters.sentBy || undefined,
    sentTo: filters.sentTo || undefined,
    sentByMail: filters.sentByMail || undefined,
    sentToMail: filters.sentToMail || undefined,
    status: filters.status || undefined,
  };

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.friendRequests,
    params: requestParams,
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.friendRequestList,
    },
    validateStatus: () => true,
  });

  const rawItems = readArrayPayload(response.data);

  const normalizedItems = rawItems.map((item) => normalizeFriendRequest(item, currentUserId));

  return {
    status: response.status,
    items: normalizedItems,
    links: parseLinkHeader(response.headers[API_HEADERS.link]),
    totalCount: Number.isNaN(Number(response.headers[API_HEADERS.totalCount]))
      ? null
      : Number(response.headers[API_HEADERS.totalCount]),
  };
}

export async function createFriendRequest({ payload }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.friendRequests,
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.friendRequestCreate,
      [API_HEADERS.accept]: API_ACCEPT.friendRequestList,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    location: response.headers.location ?? null,
  };
}

export async function acceptFriendRequest({ requestId }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: API_ROUTES.friendRequestDetail(requestId),
    data: "",
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.friendRequestAccept,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
  };
}

export async function rejectFriendRequest({ requestId }) {
  const response = await sendAuthenticatedRequest({
    method: "delete",
    url: API_ROUTES.friendRequestDetail(requestId),
    validateStatus: () => true,
  });

  return {
    status: response.status,
  };
}
