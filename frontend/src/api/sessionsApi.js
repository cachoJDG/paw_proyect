import axios from "axios";
import { saveJwtTokensFromHeaders } from "../auth/tokenStorage";

const API_BASE = import.meta.env.VITE_API_BASE ?? "http://localhost:8080";
const SESSIONS_ACCEPT = "application/vnd.sportrack.session.v1+json";

const api = axios.create({
  baseURL: API_BASE,
  withCredentials: true,
});

function parseLinkHeader(linkHeader) {
  if (!linkHeader) return {};
  const links = {};

  for (const part of linkHeader.split(",")) {
    const section = part.split(";");
    const urlPart = section[0]?.trim();
    const relPart = section.find((item) => item.includes("rel="));
    if (!urlPart || !relPart) continue;
    const url = urlPart.replace(/^<|>$/g, "");
    const rel = relPart.split("=")[1]?.replace(/\"/g, "");
    if (rel) links[rel] = url;
  }

  return links;
}

export async function fetchSessionsPage({ authorization, page }) {
  const response = await api.get("/api/sessions", {
    params: { page },
    headers: {
      Accept: SESSIONS_ACCEPT,
      Authorization: authorization,
    },
    validateStatus: () => true,
  });

  return {
    status: response.status,
    data: Array.isArray(response.data) ? response.data : [],
    links: parseLinkHeader(response.headers.link),
    totalCount: Number(response.headers["x-total-count"]),
    savedAccessToken: saveJwtTokensFromHeaders(response.headers),
  };
}
