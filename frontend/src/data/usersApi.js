// REST endpoints for the users module.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import apiClient from "./apiClient";
import { sendAuthenticatedRequest } from "./authHttp";
import { extractApiErrorMessage } from "./apiErrors";
import { getConditionalEntry, rememberConditionalEntry } from "./conditionalCache";
import { parseLinkHeader } from "./http";
import {
  extractUserIdFromLink,
  normalizeFriendRequest,
  normalizeUserDetail,
} from "./helpers/users";

async function enrichFriendRequestsWithUsers(items, signal) {
  const userIds = [...new Set(items.flatMap((item) => [
    extractUserIdFromLink(item.links?.sender),
    extractUserIdFromLink(item.links?.receiver),
  ].filter(Boolean)))];

  if (userIds.length === 0) {
    return items;
  }

  const responses = await Promise.all(userIds.map(async (userId) => {
    try {
      const response = await fetchUserDetail({ userId, signal });
      return response.status === 200 && response.item ? [userId, response.item] : [userId, null];
    } catch {
      return [userId, null];
    }
  }));

  const usersById = new Map(responses);

  return items.map((item) => {
    const senderUserId = extractUserIdFromLink(item.links?.sender);
    const receiverUserId = extractUserIdFromLink(item.links?.receiver);

    return {
      ...item,
      senderUser: senderUserId ? usersById.get(senderUserId) ?? null : null,
      receiverUser: receiverUserId ? usersById.get(receiverUserId) ?? null : null,
    };
  });
}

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
  const cacheKey = `user-detail:${userId}`;
  const cached = getConditionalEntry(cacheKey);

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.userDetail(userId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userDetail,
      ...(cached ? { [API_HEADERS.ifNoneMatch]: cached.etag } : {}),
    },
    validateStatus: () => true,
  });

  if (response.status === 304 && cached) {
    return { status: 200, message: null, item: cached.data };
  }

  const item = response.data && typeof response.data === "object" ? normalizeUserDetail(response.data) : null;

  if (response.status === 200 && item) {
    rememberConditionalEntry(cacheKey, response.headers[API_HEADERS.etag], item);
  }

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item,
  };
}

export async function updateUserDetail({ userId, payload }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: API_ROUTES.userDetail(userId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userPatch,
      [API_HEADERS.accept]: API_ACCEPT.userDetail,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? normalizeUserDetail(response.data) : null,
  };
}

export async function registerUser({ email, password, firstName, lastName }) {
  const response = await apiClient.request({
    method: "post",
    url: API_ROUTES.users,
    data: { email, password, firstName, lastName },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userRegister,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    location: response.headers.location ?? null,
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
    message: extractApiErrorMessage(response.data),
  };
}

export async function resetPasswordWithToken({ userId, password, requestToken }) {
  const response = await apiClient.request({
    method: "put",
    url: API_ROUTES.userPassword(userId),
    data: { password, requestToken },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userPasswordChangeToken,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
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
  const enrichedItems = response.status === 200
    ? await enrichFriendRequestsWithUsers(normalizedItems, signal)
    : normalizedItems;

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: enrichedItems,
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
    message: extractApiErrorMessage(response.data),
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
    message: extractApiErrorMessage(response.data),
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
    message: extractApiErrorMessage(response.data),
  };
}

export async function fetchUserByVerificationId({ requestId, signal }) {
  const response = await apiClient.request({
    method: "get",
    url: API_ROUTES.verifyUser(requestId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userList,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? normalizeUserDetail(response.data) : null,
  };
}

export async function resendVerificationRequest({ email }) {
  const response = await apiClient.request({
    method: "post",
    url: API_ROUTES.resendVerification,
    data: { email },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userResendVerification,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function fetchUserTennisStats({ userId, signal }) {
  const cacheKey = `user-tennis-stats:${userId}`;
  const cached = getConditionalEntry(cacheKey);

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.userTennisStats(userId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userTennisStats,
      ...(cached ? { [API_HEADERS.ifNoneMatch]: cached.etag } : {}),
    },
    validateStatus: () => true,
  });

  if (response.status === 304 && cached) {
    return { status: 200, message: null, item: cached.data };
  }

  const item = response.data && typeof response.data === "object" ? response.data : null;

  if (response.status === 200 && item) {
    rememberConditionalEntry(cacheKey, response.headers[API_HEADERS.etag], item);
  }

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item,
  };
}

export async function fetchUserFootballStats({ userId, signal }) {
  const cacheKey = `user-football-stats:${userId}`;
  const cached = getConditionalEntry(cacheKey);

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.userFootballStats(userId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userFootballStats,
      ...(cached ? { [API_HEADERS.ifNoneMatch]: cached.etag } : {}),
    },
    validateStatus: () => true,
  });

  if (response.status === 304 && cached) {
    return { status: 200, message: null, item: cached.data };
  }

  const item = response.data && typeof response.data === "object" ? response.data : null;

  if (response.status === 200 && item) {
    rememberConditionalEntry(cacheKey, response.headers[API_HEADERS.etag], item);
  }

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item,
  };
}

export async function changePassword({ userId, oldPassword, newPassword }) {
  const response = await sendAuthenticatedRequest({
    method: "put",
    url: API_ROUTES.userPassword(userId),
    data: { oldPassword, newPassword },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.userPasswordChange,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function fetchUsers({ page = 1, filters = {}, signal }) {
  const requestParams = {
    page,
    pageSize: filters.pageSize || 18,
    firstName: filters.firstName || undefined,
    lastName: filters.lastName || undefined,
    mail: filters.mail || undefined,
    userId: filters.userId || undefined,
    joinedInSessionId: filters.joinedInSessionId || undefined,
    joinedInEventId: filters.joinedInEventId || undefined,
    friendsWithUserId: filters.friendsWithUserId || undefined,
    friendRequestSentByUserId: filters.friendRequestSentByUserId || undefined,
    friendRequestReceivedByUserId: filters.friendRequestReceivedByUserId || undefined,
  };

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.users,
    params: requestParams,
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.userList,
    },
    validateStatus: () => true,
  });

  const rawItems = readArrayPayload(response.data);
  const normalizedItems = rawItems.map((item) => normalizeUserDetail(item));

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: normalizedItems,
    links: parseLinkHeader(response.headers[API_HEADERS.link]),
    totalCount: Number.isNaN(Number(response.headers[API_HEADERS.totalCount]))
      ? null
      : Number(response.headers[API_HEADERS.totalCount]),
  };
}
