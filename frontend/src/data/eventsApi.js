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
    url: API_ROUTES.eventDetail(eventId),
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
    url: API_ROUTES.eventParticipants(eventId),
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
