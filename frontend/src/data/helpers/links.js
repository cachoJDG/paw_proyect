function readString(value) {
  return typeof value === "string" && value.trim() ? value.trim() : null;
}

export function extractLastPathSegment(value) {
  const href = readString(value);
  if (!href) return null;

  try {
    const pathname = new URL(href).pathname;
    return pathname.split("/").filter(Boolean).at(-1) ?? null;
  } catch {
    return null;
  }
}

export function extractUuidFromLink(value) {
  const lastSegment = extractLastPathSegment(value);

  return /^[0-9a-fA-F-]{36}$/.test(lastSegment ?? "") ? lastSegment : null;
}

export function extractPositiveIntegerFromLink(value) {
  const lastSegment = extractLastPathSegment(value);
  const parsedValue = Number(lastSegment);

  return Number.isInteger(parsedValue) && parsedValue > 0 ? parsedValue : null;
}

export function getPositiveIntegerQueryParamFromUrl(url, key) {
  const href = readString(url);
  if (!href) return null;

  try {
    const parsedValue = Number(new URL(href).searchParams.get(key));
    return Number.isInteger(parsedValue) && parsedValue > 0 ? parsedValue : null;
  } catch {
    return null;
  }
}
