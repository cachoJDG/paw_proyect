// REST endpoints for the sessions module.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { buildSessionsRequestParams } from "./sessionSearch";
import { sendAuthenticatedRequest } from "./authHttp";
import { extractApiErrorMessage } from "./apiErrors";
import { getConditionalEntry, rememberConditionalEntry } from "./conditionalCache";
import { parseLinkHeader } from "./http";

export async function fetchSessionsPage({ page = 1, filters = {}, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.sessions,
    params: buildSessionsRequestParams({ page, filters }),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionList,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: Array.isArray(response.data) ? response.data : [],
    links: parseLinkHeader(response.headers[API_HEADERS.link]),
    totalCount: Number.isNaN(Number(response.headers[API_HEADERS.totalCount]))
      ? null
      : Number(response.headers[API_HEADERS.totalCount]),
  };
}

export async function createSession({ payload }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.sessions,
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.sessionCreate,
      [API_HEADERS.accept]: API_ACCEPT.sessionDetail,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? response.data : null,
    location: response.headers.location ?? null,
  };
}

export async function updateSession({ sessionId, payload }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: API_ROUTES.sessionDetail(sessionId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.sessionUpdate,
      [API_HEADERS.accept]: API_ACCEPT.sessionDetail,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function deleteSession({ sessionId }) {
  const response = await sendAuthenticatedRequest({
    method: "delete",
    url: API_ROUTES.sessionDetail(sessionId),
    headers: {
      [API_HEADERS.contentType]: "text/plain",
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function joinSession({ sessionId, email }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.sessionParticipants(sessionId),
    data: { email },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.sessionInvite,
      [API_HEADERS.accept]: API_ACCEPT.sessionParticipant,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function inviteToSession({ sessionId, email }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.sessionParticipants(sessionId),
    data: { email },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.sessionInvite,
      [API_HEADERS.accept]: API_ACCEPT.sessionParticipant,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function handleSessionParticipation({ sessionId, userId, status }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: `${API_ROUTES.sessionParticipants(sessionId)}/${userId}`,
    data: { status },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.sessionHandleParticipation,
      [API_HEADERS.accept]: API_ACCEPT.sessionParticipant,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function fetchSessionDetail({ sessionId, signal }) {
  const cacheKey = `session-detail:${sessionId}`;
  const cached = getConditionalEntry(cacheKey);

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.sessionDetail(sessionId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionDetail,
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

export async function fetchSessionParticipants({ sessionId, status = PARTICIPATION_STATUS.accepted, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.sessionParticipants(sessionId),
    signal,
    params: { status },
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionParticipants,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: Array.isArray(response.data) ? response.data : [],
  };
}

export async function fetchMyParticipation({ sessionId, userId, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: `${API_ROUTES.sessionParticipants(sessionId)}/${userId}`,
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionSingleParticipant,
    },
    validateStatus: () => true,
  });

  // A 404 means the current user has no participation for this session.
  if (response.status === 404) {
    return { status: 200, message: null, joinType: null };
  }

  const item = response.data && typeof response.data === "object" ? response.data : null;

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    joinType: item?.joinType ?? null,
  };
}

export async function removeSessionParticipant({ sessionId, userId }) {
  const response = await sendAuthenticatedRequest({
    method: "delete",
    url: `${API_ROUTES.sessionParticipants(sessionId)}/${userId}`,
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function fetchSessionStats({ sessionId, signal }) {
  const cacheKey = `session-stats:${sessionId}`;
  const cached = getConditionalEntry(cacheKey);

  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.sessionStats(sessionId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.sessionStats,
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
