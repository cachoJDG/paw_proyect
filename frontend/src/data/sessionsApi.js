import apiClient from "./apiClient";
import { parseLinkHeader } from "./http";

const SESSIONS_ACCEPT = "application/vnd.sportrack.session.v1+json";
const SESSION_DETAILS_ACCEPT = "application/vnd.sportrack.sessiondetails.v1+json";
const SESSION_PARTICIPANTS_ACCEPT = "application/vnd.sportrack.sessionparticipantstatus.v1+json";

export async function fetchSessionsPage({ page = 1, filters = {}, signal }) {
  const response = await apiClient.get("/api/sessions", {
    params: {
      page,
      location: filters.location || undefined,
      groupName: filters.groupName || undefined,
      sport: filters.sport || undefined,
      isPrivate: filters.isPrivate ? true : undefined,
    },
    signal,
    headers: {
      Accept: SESSIONS_ACCEPT,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    items: Array.isArray(response.data) ? response.data : [],
    links: parseLinkHeader(response.headers.link),
    totalCount: Number.isNaN(Number(response.headers["x-total-count"]))
      ? null
      : Number(response.headers["x-total-count"]),
  };
}

export async function fetchSessionDetail({ sessionId, signal }) {
  const response = await apiClient.get(`/api/sessions/${sessionId}`, {
    signal,
    headers: {
      Accept: SESSION_DETAILS_ACCEPT,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    item: response.data && typeof response.data === "object" ? response.data : null,
  };
}

export async function fetchSessionParticipants({ sessionId, status = "ACCEPTED", signal }) {
  const response = await apiClient.get(`/api/sessions/${sessionId}/participants`, {
    signal,
    params: { status },
    headers: {
      Accept: SESSION_PARTICIPANTS_ACCEPT,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    items: Array.isArray(response.data) ? response.data : [],
  };
}
