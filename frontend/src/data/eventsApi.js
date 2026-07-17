// REST endpoints for the events module.
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../constants/api";
import { sendAuthenticatedRequest } from "./authHttp";
import { extractApiErrorMessage } from "./apiErrors";
import { DEFAULT_EVENT_PAGE_SIZE } from "./eventSearch";
import { normalizeEventListItem, normalizeEventStatsResponse } from "./helpers/events";
import { parseLinkHeader } from "./http";

export async function fetchEventsPage({ page = 1, filters = {}, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.events,
    signal,
    params: {
      page,
      pageSize: filters.pageSize || DEFAULT_EVENT_PAGE_SIZE,
      sessionId: filters.sessionId || undefined,
      joinedBy: filters.joinedBy || undefined,
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined,
      finished: typeof filters.finished === "boolean" ? filters.finished : undefined,
    },
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.eventList,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: Array.isArray(response.data) ? response.data.map(normalizeEventListItem) : [],
    links: parseLinkHeader(response.headers[API_HEADERS.link]),
    totalCount: Number.isNaN(Number(response.headers[API_HEADERS.totalCount]))
      ? null
      : Number(response.headers[API_HEADERS.totalCount]),
  };
}

export async function fetchEventDetail({ eventId, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.eventStats(eventId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.eventStats,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.status === 200 ? normalizeEventStatsResponse(response.data) : null,
  };
}

export async function joinEvent({ eventId, payload }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.eventTeams(eventId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.eventAddParticipant,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    location: response.headers.location ?? null,
  };
}

export async function createEvent({ payload }) {
  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.events,
    data: payload,
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.eventCreate,
      [API_HEADERS.accept]: API_ACCEPT.eventList,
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

export async function fetchEventTeams({ eventId, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.eventTeams(eventId),
    signal,
    headers: {
      [API_HEADERS.accept]: API_ACCEPT.eventTeams,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    items: Array.isArray(response.data) ? response.data : [],
  };
}

export async function setEventTeams({ eventId, teamAssignments }) {
  const response = await sendAuthenticatedRequest({
    method: "put",
    url: API_ROUTES.eventTeams(eventId),
    data: { teamAssignments },
    headers: {
      [API_HEADERS.contentType]: API_ACCEPT.eventSetTeams,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function fetchEventSummary({ eventId, signal }) {
  const response = await sendAuthenticatedRequest({
    method: "get",
    url: API_ROUTES.eventDetail(eventId),
    signal,
    headers: {
      [API_HEADERS.accept]: "application/vnd.sportrack.eventdetails.v1+json",
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.status === 200 ? normalizeEventListItem(response.data) : null,
  };
}

export async function updateEvent({ eventId, payload }) {
  const response = await sendAuthenticatedRequest({
    method: "patch",
    url: API_ROUTES.eventDetail(eventId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: "application/vnd.sportrack.eventupdate.v1+json",
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function cancelEvent({ eventId }) {
  const response = await sendAuthenticatedRequest({
    method: "delete",
    url: API_ROUTES.eventDetail(eventId),
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}

export async function finishEvent({ eventId }) {
  const response = await sendAuthenticatedRequest({
    method: "put",
    url: API_ROUTES.eventCompletion(eventId),
    headers: {
      [API_HEADERS.accept]: "application/vnd.sportrack.eventdetails.v1+json",
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
    item: response.data && typeof response.data === "object" ? normalizeEventListItem(response.data) : null,
  };
}

export async function uploadEventStats({ eventId, sport, payload }) {
  const contentType = String(sport).toUpperCase() === "FOOTBALL"
    ? "application/vnd.sportrack.uploadfootballstats.v1+json"
    : "application/vnd.sportrack.uploadtennisstats.v1+json";

  const response = await sendAuthenticatedRequest({
    method: "post",
    url: API_ROUTES.eventStats(eventId),
    data: payload,
    headers: {
      [API_HEADERS.contentType]: contentType,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    message: extractApiErrorMessage(response.data),
  };
}
