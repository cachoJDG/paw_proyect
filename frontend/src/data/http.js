// Shared HTTP helpers for low-level response parsing.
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
