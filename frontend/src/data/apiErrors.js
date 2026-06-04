// Shared helpers for HTTP status and translated API errors.

export function buildAppError(key, values) {
  return { key, values };
}

export function isUnauthorizedStatus(status) {
  return status === 401;
}

export function isForbiddenStatus(status) {
  return status === 403;
}

export function isNoContentStatus(status) {
  return status === 204;
}

export function isNotFoundStatus(status) {
  return status === 404;
}

export function buildUnauthorizedError() {
  return buildAppError("errors.auth.sessionExpired");
}

export function buildNetworkError(key) {
  return buildAppError(key);
}

export function buildRequestError(key, status) {
  return buildAppError(key, { status });
}
