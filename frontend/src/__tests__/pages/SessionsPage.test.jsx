import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes, useLocation } from "react-router-dom";
import { API_HEADERS, API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import { DEFAULT_SESSIONS_PAGE_SIZE } from "../../data/sessionSearch";
import i18n from "../../i18n";
import SessionsPage from "../../pages/SessionsPage";
import {
  TEST_ACCESS_TOKEN,
  TEST_REFRESH_TOKEN,
  TEST_USER_ID,
  sessionsUrl,
} from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
import { server } from "../setup/server";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

function LoginRedirectProbe() {
  const location = useLocation();

  return <div>{location.state?.from ?? "missing-from"}</div>;
}

function encodeBase64Url(value) {
  return btoa(JSON.stringify(value))
    .replace(/\+/g, "-")
    .replace(/\//g, "_")
    .replace(/=+$/g, "");
}

function buildJwt(payload) {
  return `${encodeBase64Url({ alg: "HS256", typ: "JWT" })}.${encodeBase64Url(payload)}.signature`;
}

describe("SessionsPage", () => {
  it("reads filters and page from the URL before fetching sessions", async () => {
    let capturedParams = null;

    server.use(
      http.get(sessionsUrl(API_ROUTES.sessions), ({ request }) => {
        capturedParams = Object.fromEntries(new URL(request.url).searchParams.entries());

        return HttpResponse.json([
          {
            id: 42,
            sport: "FOOTBALL",
            groupName: "Filtered Thursday Crew",
            description: "Filtered result",
            location: "Palermo",
            maxPlayers: 10,
            currentPlayers: 4,
            private: false,
            links: {
              self: sessionsUrl(API_ROUTES.sessionDetail(42)),
            },
          },
        ], {
          status: 200,
          headers: {
            [API_HEADERS.totalCount]: "1",
          },
        });
      }),
    );

    renderWithProviders(<SessionsPage />, {
      initialEntries: [
        "/sessions?page=2&groupName=Thursday&sport=FOOTBALL&isPrivate=true",
      ],
    });

    expect(await screen.findByText("Filtered Thursday Crew")).toBeInTheDocument();
    expect(screen.getAllByText("Active filters").length).toBeGreaterThan(0);

    expect(capturedParams).toMatchObject({
      page: "2",
      pageSize: String(DEFAULT_SESSIONS_PAGE_SIZE),
      groupName: "Thursday",
      sport: "FOOTBALL",
      isPrivate: "true",
    });
  });

  it("uses the refresh token for scoped session filters when the access token expired", async () => {
    let capturedAuthorization = null;
    let capturedParams = null;
    const expiredAccessToken = buildJwt({
      id: TEST_USER_ID,
      sub: "ada@example.com",
      tokenType: "ACCESS",
      exp: Math.floor(Date.now() / 1000) - 60,
    });

    window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, expiredAccessToken);
    window.localStorage.setItem(STORAGE_KEYS.refreshToken, TEST_REFRESH_TOKEN);

    server.use(
      http.get(sessionsUrl(API_ROUTES.sessions), ({ request }) => {
        capturedAuthorization = request.headers.get(API_HEADERS.authorization);
        capturedParams = Object.fromEntries(new URL(request.url).searchParams.entries());

        return HttpResponse.json([
          {
            id: 42,
            sport: "FOOTBALL",
            groupName: "My Thursday Crew",
            description: "Owned result",
            location: "Palermo",
            maxPlayers: 10,
            currentPlayers: 4,
            private: false,
            creator: sessionsUrl(`/api/users/${TEST_USER_ID}`),
            links: {
              self: sessionsUrl(API_ROUTES.sessionDetail(42)),
            },
          },
        ], {
          status: 200,
          headers: {
            [API_HEADERS.totalCount]: "1",
          },
        });
      }),
    );

    renderWithProviders(<SessionsPage />, {
      initialEntries: ["/sessions?scope=mine"],
    });

    expect(await screen.findByText("My Thursday Crew")).toBeInTheDocument();
    await waitFor(() => {
      expect(capturedAuthorization).toBe(`Bearer ${TEST_REFRESH_TOKEN}`);
      expect(capturedParams).toMatchObject({
        ownedBy: TEST_USER_ID,
      });
    });
  });

  it("logs out and redirects to login when the sessions query returns 401", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessions), () =>
        HttpResponse.json({ message: "Unauthorized" }, { status: 401 })),
    );

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginRedirectProbe />} />
        <Route path="/sessions" element={<SessionsPage />} />
      </Routes>,
      { initialEntries: ["/sessions"] },
    );

    expect(await screen.findByText("/sessions")).toBeInTheDocument();
    expect(window.localStorage.getItem(STORAGE_KEYS.primaryAccessToken)).toBeNull();
  });
});
