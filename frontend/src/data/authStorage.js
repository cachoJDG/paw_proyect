// Helpers for reading and persisting auth tokens locally.
import { API_HEADERS } from "../constants/api";
import { AUTH_SCHEMES, STORAGE_KEYS } from "../constants/auth";

function readHeader(headers, headerName) {
  if (!headers) return null;

  if (typeof headers.get === "function") {
    const headerValue = headers.get(headerName);
    if (typeof headerValue === "string" && headerValue.trim()) {
      return headerValue.trim();
    }
  }

  const candidates = [
    headerName,
    headerName.toLowerCase(),
    headerName.toUpperCase(),
  ];

  for (const candidate of candidates) {
    const headerValue = headers[candidate];
    if (typeof headerValue === "string" && headerValue.trim()) {
      return headerValue.trim();
    }
  }

  return null;
}

export function isLikelyJwt(token) {
  return /^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$/.test(token);
}

export function extractJwt(value) {
  if (typeof value !== "string") return null;

  const trimmed = value.trim();
  if (!trimmed) return null;

  if (trimmed.startsWith(`${AUTH_SCHEMES.bearer} `)) {
    const token = trimmed.slice(`${AUTH_SCHEMES.bearer} `.length).trim();
    return isLikelyJwt(token) ? token : null;
  }

  if (isLikelyJwt(trimmed)) return trimmed;

  try {
    const parsed = JSON.parse(trimmed);
    if (!parsed || typeof parsed !== "object") return null;

    for (const key of STORAGE_KEYS.accessTokenCandidates) {
      const token = extractJwt(parsed[key]);
      if (token) return token;
    }
  } catch {
    return null;
  }

  return null;
}

export function getStoredAccessToken() {
  if (typeof window === "undefined" || !window.localStorage) return null;

  for (const key of STORAGE_KEYS.accessTokenCandidates) {
    const token = extractJwt(window.localStorage.getItem(key));
    if (token) return token;
  }

  for (let index = 0; index < window.localStorage.length; index += 1) {
    const key = window.localStorage.key(index);
    if (!key || key.toLowerCase().includes("refresh")) continue;

    const token = extractJwt(window.localStorage.getItem(key));
    if (token) return token;
  }

  return null;
}

export function getStoredRefreshToken() {
  if (typeof window === "undefined" || !window.localStorage) return null;

  return extractJwt(window.localStorage.getItem(STORAGE_KEYS.refreshToken));
}

export function hasStoredSession() {
  return Boolean(getStoredAccessToken());
}

function decodeJwtPayload(token) {
  if (!token) return null;

  try {
    const payload = token.split(".")[1];
    if (!payload) return null;

    const normalized = payload.replace(/-/g, "+").replace(/_/g, "/");
    const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
    const decoded = atob(padded);
    return JSON.parse(decoded);
  } catch {
    return null;
  }
}

export function isJwtExpired(token, now = Date.now()) {
  const payload = decodeJwtPayload(token);
  const expiration = Number(payload?.exp);

  return Number.isFinite(expiration) && expiration * 1000 <= now;
}

export function getStoredUserEmail() {
  const token = getStoredAccessToken();
  const payload = decodeJwtPayload(token);

  return typeof payload?.sub === "string" && payload.sub.trim() ? payload.sub.trim() : null;
}

export function getStoredUserId() {
  const token = getStoredAccessToken();
  const payload = decodeJwtPayload(token);

  return typeof payload?.id === "string" && payload.id.trim() ? payload.id.trim() : null;
}

export function saveJwtTokensFromHeaders(headers) {
  if (typeof window === "undefined" || !window.localStorage || !headers) return null;

  const accessToken = readHeader(headers, API_HEADERS.accessToken);
  const refreshToken = readHeader(headers, API_HEADERS.refreshToken);

  if (accessToken) {
    window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, accessToken);
  }

  if (refreshToken) {
    window.localStorage.setItem(STORAGE_KEYS.refreshToken, refreshToken);
  }

  return accessToken;
}

export function clearStoredSession() {
  if (typeof window === "undefined" || !window.localStorage) return;

  for (const key of STORAGE_KEYS.accessTokenCandidates) {
    window.localStorage.removeItem(key);
  }

  window.localStorage.removeItem(STORAGE_KEYS.refreshToken);
}

export function buildBasicAuthorization(email, password) {
  return `${AUTH_SCHEMES.basic} ${btoa(`${email}:${password}`)}`;
}
