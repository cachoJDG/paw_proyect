// Persists local join feedback per session.

const STORAGE_PREFIX = "session-join-state:";

function buildKey(sessionId) {
  return `${STORAGE_PREFIX}${sessionId}`;
}

export function getStoredJoinState(sessionId) {
  if (typeof window === "undefined" || !window.sessionStorage) return null;

  const value = window.sessionStorage.getItem(buildKey(sessionId));
  return value === "ACCEPTED" || value === "PENDING" ? value : null;
}

export function saveJoinState(sessionId, status) {
  if (typeof window === "undefined" || !window.sessionStorage || !status) return;
  window.sessionStorage.setItem(buildKey(sessionId), status);
}

export function clearJoinState(sessionId) {
  if (typeof window === "undefined" || !window.sessionStorage) return;
  window.sessionStorage.removeItem(buildKey(sessionId));
}
