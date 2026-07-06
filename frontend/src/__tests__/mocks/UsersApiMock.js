// MSW handlers for the users domain.
//
// URLs are built from the app's own `resolveApiBase()` + `API_ROUTES`, so the
// mocks always target the exact absolute URL axios will request — no drift if
// the base or a route changes.
import { http, HttpResponse } from "msw";
import { API_ACCEPT, API_HEADERS, API_ROUTES, resolveApiBase } from "../../constants/api";

const API_BASE = resolveApiBase();

// Build an absolute mock URL from an app route. Shared by tests that need to
// override a handler with server.use(...).
export function usersUrl(path) {
  return `${API_BASE}${path}`;
}

// A representative user-detail payload as the backend serves it (raw shape,
// before front-end normalization). Override any field for a specific test.
export function buildUserDetailPayload(overrides = {}) {
  const id = overrides.id ?? "11111111-1111-1111-1111-111111111111";

  return {
    id,
    mail: "ada@example.com",
    firstName: "Ada",
    lastName: "Lovelace",
    language: "en",
    isVerified: true,
    isGuest: false,
    links: { self: usersUrl(API_ROUTES.userDetail(id)) },
    ...overrides,
  };
}

export const usersHandlers = [
  http.get(usersUrl(API_ROUTES.userDetail(":userId")), ({ params }) => {
    return HttpResponse.json(buildUserDetailPayload({ id: params.userId }), {
      headers: {
        [API_HEADERS.etag]: '"user-detail-v1"',
        [API_HEADERS.contentType]: API_ACCEPT.userDetail,
      },
    });
  }),
];
