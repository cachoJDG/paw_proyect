// In-memory conditional (ETag) cache for revalidatable GET resources.
//
// The backend serves cacheable resources (session/user details) with a strong
// ETag and `Cache-Control: no-cache`, so every read must be revalidated. We
// keep the last validator (ETag) and its payload per resource key: on the next
// read we send `If-None-Match` and, when the server answers `304 Not Modified`
// with an empty body, we reuse the stored payload instead of a fresh transfer.
//
// The cache is intentionally in-memory only: it survives SPA navigation (the
// common revisit case) without persisting other users' payloads to disk.

const store = new Map();

export function getConditionalEntry(key) {
  return store.get(key) ?? null;
}

export function rememberConditionalEntry(key, etag, data) {
  if (!etag) {
    // No validator returned: forget any previous entry so the next read is a
    // full, unconditional request rather than one keyed off a stale ETag.
    store.delete(key);
    return;
  }

  store.set(key, { etag, data });
}

export function clearConditionalEntry(key) {
  store.delete(key);
}

export function clearConditionalCache() {
  store.clear();
}
