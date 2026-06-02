const ACCESS_TOKEN_KEYS = ["jwt", "accessToken", "access_token", "jwtToken", "token", "authToken"];
const REFRESH_TOKEN_KEY = "refreshToken";
const PRIMARY_ACCESS_TOKEN_KEY = "jwt";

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

  if (trimmed.startsWith("Bearer ")) {
    const token = trimmed.slice(7).trim();
    return isLikelyJwt(token) ? token : null;
  }

  if (isLikelyJwt(trimmed)) return trimmed;

  try {
    const parsed = JSON.parse(trimmed);
    if (!parsed || typeof parsed !== "object") return null;

    for (const key of ACCESS_TOKEN_KEYS) {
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

  for (const key of ACCESS_TOKEN_KEYS) {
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

export function hasStoredSession() {
  return Boolean(getStoredAccessToken());
}

export function saveJwtTokensFromHeaders(headers) {
  if (typeof window === "undefined" || !window.localStorage || !headers) return null;

  const accessToken = readHeader(headers, "x-sporttrack-access-token");
  const refreshToken = readHeader(headers, "x-sporttrack-refresh-token");

  if (accessToken) {
    window.localStorage.setItem(PRIMARY_ACCESS_TOKEN_KEY, accessToken);
  }

  if (refreshToken) {
    window.localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
  }

  return accessToken;
}

export function clearStoredSession() {
  if (typeof window === "undefined" || !window.localStorage) return;

  for (const key of ACCESS_TOKEN_KEYS) {
    window.localStorage.removeItem(key);
  }

  window.localStorage.removeItem(REFRESH_TOKEN_KEY);
}

export function buildBasicAuthorization(email, password) {
  return `Basic ${btoa(`${email}:${password}`)}`;
}
