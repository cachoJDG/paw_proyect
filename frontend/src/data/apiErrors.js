// Shared helpers for HTTP status and translated API errors.

// Pulls the backend-translated error text out of a REST error body. The API
// returns either an ErrorDto ({ message }) or a ValidationErrorDto
// ({ errors: [{ field, message }] }); both carry messages already translated
// by the backend through Accept-Language content negotiation.
export function extractApiErrorMessage(data) {
  if (!data || typeof data !== "object") {
    return null;
  }

  if (typeof data.message === "string" && data.message.trim()) {
    return data.message.trim();
  }

  if (Array.isArray(data.errors)) {
    const joined = data.errors
      .map((detail) => detail?.message)
      .filter((message) => typeof message === "string" && message.trim())
      .join(" ");

    return joined || null;
  }

  return null;
}

// App errors carry a local i18n `key` (fallback + control-flow branching) and,
// when the backend provided one, its already-translated `message`, which is the
// preferred text to display.
export function buildAppError(key, values = null, message = null) {
  return { key, values, message: message ?? null };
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

export function buildRequestError(key, status, message = null) {
  return buildAppError(key, { status }, message);
}
