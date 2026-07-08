import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { API_HEADERS, API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import { DEFAULT_SESSIONS_PAGE_SIZE } from "../../data/sessionSearch";
import i18n from "../../i18n";
import SessionsPage from "../../pages/SessionsPage";
import { TEST_ACCESS_TOKEN, sessionsUrl } from "../mocks/SessionsApiMock";
import { renderWithProviders, screen } from "../setup/react";
import { server } from "../setup/server";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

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
});
