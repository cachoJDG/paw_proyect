// Shared HTTP helpers for low-level response parsing.

// Reads the freshness lifetime (in seconds) advertised by a Cache-Control
// header. Returns null when caching is not allowed (`no-store`) or no
// `max-age` directive is present.
export function parseMaxAgeSeconds(cacheControlHeader) {
  if (!cacheControlHeader) return null;

  const headerValue = Array.isArray(cacheControlHeader)
    ? cacheControlHeader.join(",")
    : String(cacheControlHeader);

  if (/(?:^|[\s,])no-store(?:[\s,]|$)/i.test(headerValue)) return null;

  const match = headerValue.match(/max-age\s*=\s*(\d+)/i);
  if (!match) return null;

  const seconds = Number(match[1]);
  return Number.isFinite(seconds) ? seconds : null;
}

export function parseLinkHeader(linkHeader) {
  if (!linkHeader) return {};

  const links = {};
  const headerValue = Array.isArray(linkHeader) ? linkHeader.join(",") : linkHeader;

  for (const entry of headerValue.split(",")) {
    const [urlPart, ...params] = entry.split(";");
    const relPart = params.find((param) => param.includes("rel="));
    if (!urlPart || !relPart) continue;

    const rel = relPart.split("=")[1]?.replace(/"/g, "").trim();
    const url = urlPart.trim().replace(/^<|>$/g, "");

    if (rel && url) {
      links[rel] = url;
    }
  }

  return links;
}
