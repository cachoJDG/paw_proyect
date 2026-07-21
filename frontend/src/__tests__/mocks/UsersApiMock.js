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

export function buildFriendRequestPayload(overrides = {}) {
  const id = overrides.id ?? 17;
  const senderId = overrides.senderId ?? "11111111-1111-1111-1111-111111111111";
  const receiverId = overrides.receiverId ?? "22222222-2222-2222-2222-222222222222";

  return {
    id,
    senderId,
    receiverId,
    status: "PENDING",
    links: {
      self: usersUrl(API_ROUTES.friendRequestDetail(id)),
      sender: usersUrl(API_ROUTES.userDetail(senderId)),
      receiver: usersUrl(API_ROUTES.userDetail(receiverId)),
    },
    ...overrides,
  };
}

function requestHasContentType(request, mediaType) {
  return (request.headers.get(API_HEADERS.contentType) ?? "").includes(mediaType);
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

  // User registration: the backend answers 201 with a Location header pointing
  // at the created resource and no body.
  http.post(usersUrl(API_ROUTES.users), ({ request }) => {
    if (requestHasContentType(request, API_ACCEPT.userForgotPassword)) {
      return new HttpResponse(null, { status: 204 });
    }

    return new HttpResponse(null, {
      status: 201,
      headers: {
        location: usersUrl(API_ROUTES.userDetail("00000000-0000-0000-0000-000000000abc")),
      },
    });
  }),

  http.patch(usersUrl(API_ROUTES.userDetail(":userId")), async ({ params, request }) => {
    if (requestHasContentType(request, API_ACCEPT.userPatch)) {
      const body = await request.json().catch(() => ({}));

      return HttpResponse.json(buildUserDetailPayload({
        id: params.userId,
        firstName: body.firstName ?? "Ada",
        lastName: body.lastName ?? "Lovelace",
        language: body.language ?? "en",
        links: { self: usersUrl(API_ROUTES.userDetail(params.userId)) },
      }), {
        status: 200,
        headers: {
          [API_HEADERS.contentType]: API_ACCEPT.userDetail,
        },
      });
    }

    return HttpResponse.json({ message: "Unsupported request" }, { status: 400 });
  }),

  http.put(usersUrl(API_ROUTES.userPassword(":userId")), ({ request }) => {
    if (
      requestHasContentType(request, API_ACCEPT.userPasswordChange)
      || requestHasContentType(request, API_ACCEPT.userPasswordChangeToken)
    ) {
      return new HttpResponse(null, { status: 204 });
    }

    return HttpResponse.json({ message: "Unsupported request" }, { status: 400 });
  }),

  http.get(usersUrl(API_ROUTES.friendRequests), () => {
    return HttpResponse.json([buildFriendRequestPayload()], {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.friendRequestList,
        [API_HEADERS.totalCount]: "1",
      },
    });
  }),

  http.post(usersUrl(API_ROUTES.friendRequests), () => {
    return new HttpResponse(null, {
      status: 201,
      headers: {
        location: usersUrl(API_ROUTES.friendRequestDetail(99)),
      },
    });
  }),

  http.delete(usersUrl(API_ROUTES.friendRequestDetail(":requestId")), () => {
    return new HttpResponse(null, { status: 204 });
  }),

  http.patch(usersUrl(API_ROUTES.friendRequestDetail(":requestId")), () => {
    return new HttpResponse(null, { status: 204 });
  }),
];
