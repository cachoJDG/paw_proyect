import apiClient from "./apiClient";
import { parseLinkHeader } from "./http";

const SESSIONS_ACCEPT = "application/vnd.sportrack.session.v1+json";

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
