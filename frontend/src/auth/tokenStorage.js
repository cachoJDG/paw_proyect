export function isLikelyJwt(token) {
  return /^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$/.test(token);
}

export function extractJwt(value) {
  if (typeof value !== "string") return null;
  const trimmed = value.trim();
  if (!trimmed) return null;

  if (trimmed.startsWith("Bearer ")) {
    const bearer = trimmed.slice(7).trim();
    return isLikelyJwt(bearer) ? bearer : null;
  }

  if (isLikelyJwt(trimmed)) return trimmed;

  try {
    const parsed = JSON.parse(trimmed);
    if (parsed && typeof parsed === "object") {
      const keys = ["accessToken", "access_token", "jwt", "token", "idToken"];
      for (const key of keys) {
        const token = extractJwt(parsed[key]);
        if (token) return token;
      }
    }
  } catch {
    // ignore invalid json
  }

  return null;
}

export function getJwtFromLocalStorage() {
  if (typeof window === "undefined" || !window.localStorage) return null;

  const priorityKeys = ["jwt", "accessToken", "access_token", "jwtToken", "token", "authToken"];

  for (const key of priorityKeys) {
    const token = extractJwt(window.localStorage.getItem(key));
    if (token) return token;
  }

  for (let i = 0; i < window.localStorage.length; i += 1) {
    const key = window.localStorage.key(i);
    if (!key || key.toLowerCase().includes("refresh")) continue;
    const token = extractJwt(window.localStorage.getItem(key));
    if (token) return token;
  }

  return null;
}

export function saveJwtTokensFromHeaders(headers) {
  if (typeof window === "undefined" || !window.localStorage || !headers) return null;

  const accessToken = headers["x-sporttrack-access-token"];
  const refreshToken = headers["x-sporttrack-refresh-token"];

  if (typeof accessToken === "string" && accessToken.trim()) {
    window.localStorage.setItem("jwt", accessToken.trim());
  }

  if (typeof refreshToken === "string" && refreshToken.trim()) {
    window.localStorage.setItem("refreshToken", refreshToken.trim());
  }

  return typeof accessToken === "string" && accessToken.trim() ? accessToken.trim() : null;
}

export function buildBasicAuthorization(email, password) {
  return `Basic ${btoa(`${email}:${password}`)}`;
}
