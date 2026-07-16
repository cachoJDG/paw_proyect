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

  http.get(sessionsUrl(API_ROUTES.imageDetail(":imageId")), ({ params }) => {
    const imageId = String(params.imageId ?? TEST_SESSION_IMAGE_ID);
    const svg = `
      <svg xmlns="http://www.w3.org/2000/svg" width="960" height="540" viewBox="0 0 960 540" role="img" aria-label="Group cover">
        <defs>
          <linearGradient id="bg" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stop-color="#0f172a" />
            <stop offset="55%" stop-color="#1d4ed8" />
            <stop offset="100%" stop-color="#60a5fa" />
          </linearGradient>
          <linearGradient id="accent" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stop-color="#facc15" />
            <stop offset="100%" stop-color="#f59e0b" />
          </linearGradient>
        </defs>
        <rect width="960" height="540" rx="32" fill="url(#bg)" />
        <circle cx="740" cy="120" r="120" fill="rgba(255,255,255,0.14)" />
        <circle cx="180" cy="420" r="160" fill="rgba(255,255,255,0.08)" />
        <path d="M260 360c36-58 94-92 156-92h52c66 0 124 34 160 92l52 84H208z" fill="rgba(255,255,255,0.18)" />
        <rect x="348" y="166" width="108" height="92" rx="18" fill="rgba(255,255,255,0.88)" />
        <rect x="470" y="154" width="114" height="104" rx="22" fill="rgba(255,255,255,0.88)" />
        <circle cx="424" cy="202" r="42" fill="url(#accent)" />
        <circle cx="538" cy="202" r="46" fill="url(#accent)" opacity="0.85" />
        <text x="52" y="86" fill="#ffffff" font-family="Arial, sans-serif" font-size="28" font-weight="700">Session image ${imageId}</text>
      </svg>
    `;

    return new HttpResponse(svg, {
      status: 200,
      headers: {
        "Content-Type": "image/svg+xml",
        "Cache-Control": "public, max-age=86400",
      },
    });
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

  http.post(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), ({ request }) => {
    if (!isAuthorized(request)) {
      return HttpResponse.json({ message: "Unauthorized" }, { status: 401 });
    }

    return HttpResponse.json({ joinType: PARTICIPATION_STATUS.accepted }, {
      status: 201,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.sessionParticipant,
      },
    });
  }),
];
