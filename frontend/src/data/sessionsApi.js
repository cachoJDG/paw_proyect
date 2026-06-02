import apiClient from "./apiClient";
import { parseLinkHeader } from "./http";

const SESSIONS_ACCEPT = "application/vnd.sportrack.session.v1+json";

export async function fetchSessionsPage({ page = 1, signal }) {
  const response = await apiClient.get("/api/sessions", {
    params: { page },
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
