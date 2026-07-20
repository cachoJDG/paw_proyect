// MSW handlers for auth and sessions endpoints.
import { http, HttpResponse } from "msw";
import { API_ACCEPT, API_HEADERS, API_ROUTES, resolveApiBase } from "../../constants/api";
import { AUTH_SCHEMES } from "../../constants/auth";
import { PARTICIPATION_STATUS } from "../../constants/domain";

const API_BASE = resolveApiBase();

export const TEST_USER_ID = "11111111-1111-1111-1111-111111111111";
export const TEST_USER_EMAIL = "ada@example.com";
const TEST_SESSION_IMAGE_ID = "7";

function encodeBase64Url(value) {
  return btoa(JSON.stringify(value))
    .replace(/\+/g, "-")
    .replace(/\//g, "_")
    .replace(/=+$/g, "");
}

function buildJwt(payload) {
  return `${encodeBase64Url({ alg: "HS256", typ: "JWT" })}.${encodeBase64Url(payload)}.signature`;
}

export const TEST_ACCESS_TOKEN = buildJwt({
  id: TEST_USER_ID,
  sub: TEST_USER_EMAIL,
});

export const TEST_REFRESH_TOKEN = buildJwt({
  id: TEST_USER_ID,
  sub: TEST_USER_EMAIL,
  tokenType: "refresh",
});

export function sessionsUrl(path) {
  return `${API_BASE}${path}`;
}

export function buildSessionDetailPayload(overrides = {}) {
  const id = overrides.id ?? "42";

  return {
    id,
    sport: "FOOTBALL",
    groupName: "Thursday Football",
    description: "Competitive 5-a-side group",
    location: "Palermo",
    maxPlayers: 10,
    currentPlayers: 4,
    private: false,
    creator: `${API_BASE}${API_ROUTES.userDetail(TEST_USER_ID)}`,
    dateCreated: "2026-07-08",
    links: {
      self: sessionsUrl(API_ROUTES.sessionDetail(id)),
      image: sessionsUrl(API_ROUTES.imageDetail(TEST_SESSION_IMAGE_ID)),
    },
    ...overrides,
  };
}

export function buildSessionParticipantPayload(overrides = {}) {
  const userId = overrides.userId ?? TEST_USER_ID;

  return {
    userId,
    email: TEST_USER_EMAIL,
    joinType: PARTICIPATION_STATUS.accepted,
    links: {
      user: `${API_BASE}${API_ROUTES.userDetail(userId)}`,
    },
    ...overrides,
  };
}

function buildSessionListPayload(overrides = {}) {
  const id = overrides.id ?? 42;

  return {
    id,
    sport: "FOOTBALL",
    groupName: "Thursday Football",
    description: "Competitive 5-a-side group",
    location: "Palermo",
    maxPlayers: 10,
    currentPlayers: 4,
    private: false,
    creator: `${API_BASE}${API_ROUTES.userDetail(TEST_USER_ID)}`,
    links: {
      self: sessionsUrl(API_ROUTES.sessionDetail(id)),
    },
    ...overrides,
  };
}

function isAuthorized(request) {
  const authorization = request.headers.get(API_HEADERS.authorization) ?? "";
  return authorization.startsWith(`${AUTH_SCHEMES.bearer} `);
}

async function hasValidParticipantPostBody(request) {
  const contentType = request.headers.get(API_HEADERS.contentType) ?? "";
  const body = await request.json().catch(() => null);

  return contentType.includes(API_ACCEPT.sessionInvite) && body?.email === TEST_USER_EMAIL;
}

export const sessionsHandlers = [
  http.get(sessionsUrl(API_ROUTES.sessions), ({ request }) => {
    const authorization = request.headers.get(API_HEADERS.authorization) ?? "";

    if (authorization.startsWith(`${AUTH_SCHEMES.basic} `)) {
      return HttpResponse.json([], {
        status: 200,
        headers: {
          [API_HEADERS.accessToken]: TEST_ACCESS_TOKEN,
          [API_HEADERS.refreshToken]: TEST_REFRESH_TOKEN,
          [API_HEADERS.contentType]: API_ACCEPT.sessionList,
          [API_HEADERS.totalCount]: "0",
        },
      });
    }

    if (!isAuthorized(request)) {
      return HttpResponse.json({ message: "Unauthorized" }, { status: 401 });
    }

    return HttpResponse.json([buildSessionListPayload()], {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.sessionList,
        [API_HEADERS.totalCount]: "1",
      },
    });
  }),

  http.get(sessionsUrl(API_ROUTES.sessionDetail(":sessionId")), ({ params, request }) => {
    if (!isAuthorized(request)) {
      return HttpResponse.json({ message: "Unauthorized" }, { status: 401 });
    }

    return HttpResponse.json(buildSessionDetailPayload({ id: params.sessionId }), {
      status: 200,
      headers: {
        [API_HEADERS.etag]: '"session-detail-v1"',
        [API_HEADERS.contentType]: API_ACCEPT.sessionDetail,
      },
    });
  }),

  http.get(sessionsUrl(API_ROUTES.imageDetail(":imageId")), () => {
    return new HttpResponse(null, { status: 204 });
  }),

  http.get(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), ({ request }) => {
    if (!isAuthorized(request)) {
      return HttpResponse.json({ message: "Unauthorized" }, { status: 401 });
    }

    const status = new URL(request.url).searchParams.get("status");

    if (status === PARTICIPATION_STATUS.pending) {
      return new HttpResponse(null, { status: 204 });
    }

    return HttpResponse.json([], {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.sessionParticipants,
      },
    });
  }),

  http.post(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), async ({ request }) => {
    if (!isAuthorized(request)) {
      return HttpResponse.json({ message: "Unauthorized" }, { status: 401 });
    }

    if (!(await hasValidParticipantPostBody(request))) {
      return HttpResponse.json({ message: "Invalid participant request" }, { status: 400 });
    }

    return HttpResponse.json({ joinType: PARTICIPATION_STATUS.accepted }, {
      status: 201,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.sessionParticipant,
      },
    });
  }),
];
