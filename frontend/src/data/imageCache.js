// In-memory cache of image blobs honoring the server's Cache-Control max-age.
//
// Image responses (GET /api/images/{id}) are addressed by an immutable id and
// served with a long `max-age`. We keep the downloaded Blob per image id until
// that freshness lifetime elapses, so a view that shows the same image again
// reuses the bytes instead of issuing another request until it expires.
//
// The browser's own HTTP disk cache still covers full page reloads (the backend
// sends `max-age` and no `no-store`); this app-level layer avoids the redundant
// XHR + Blob creation on every mount/re-render within a single SPA session.

const store = new Map();

export function getCachedImageBlob(imageId) {
  const key = String(imageId);
  const entry = store.get(key);
  if (!entry) return null;

  if (Date.now() >= entry.expiresAt) {
    store.delete(key);
    return null;
  }

  return entry.blob;
}

export function rememberImageBlob(imageId, blob, maxAgeSeconds) {
  if (!blob || !Number.isFinite(maxAgeSeconds) || maxAgeSeconds <= 0) {
    // No blob or no cacheable freshness lifetime: do not store, so the next
    // read goes back to the network.
    return;
  }

  store.set(String(imageId), {
    blob,
    expiresAt: Date.now() + maxAgeSeconds * 1000,
  });
}

export function clearImageCache() {
  store.clear();
}
