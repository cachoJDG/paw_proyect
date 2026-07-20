import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes } from "react-router-dom";
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import { PARTICIPATION_STATUS } from "../../constants/domain";
import { getStoredJoinState } from "../../data/sessionJoinState";
import i18n from "../../i18n";
import SessionDetailPage from "../../pages/SessionDetailPage";
import { buildEventListPayload, eventsUrl } from "../mocks/EventsApiMock";
import {
  TEST_ACCESS_TOKEN,
  TEST_USER_EMAIL,
  TEST_USER_ID,
  buildSessionDetailPayload,
  buildSessionParticipantPayload,
  sessionsUrl,
} from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor, within } from "../setup/react";
import { server } from "../setup/server";

const SESSION_ID = "42";
const OTHER_USER_ID = "22222222-2222-2222-2222-222222222222";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

function renderSessionDetailPage() {
  renderWithProviders(
    <Routes>
      <Route path="/sessions" element={<div>Sessions page</div>} />
      <Route path="/sessions/:sessionId" element={<SessionDetailPage />} />
      <Route path="/events" element={<div>Events page</div>} />
    </Routes>,
    { initialEntries: [`/sessions/${SESSION_ID}`] },
  );
}

describe("SessionDetailPage", () => {
  it("opens on the events tab and still exposes the summary details", async () => {
    renderSessionDetailPage();

    expect(await screen.findByRole("tab", { name: "Events" })).toHaveAttribute("aria-selected", "true");
    expect(await screen.findByRole("heading", { name: "2026-07-08" })).toBeInTheDocument();

    await userEvent.setup().click(screen.getByRole("tab", { name: "Summary" }));

    expect(await screen.findByRole("link", { name: TEST_USER_EMAIL })).toHaveAttribute("href", `/users/${TEST_USER_ID}`);
  });

  it("lets a non-owner join a public session and shows joined feedback", async () => {
    let acceptedParticipants = [];

    server.use(
      http.get(sessionsUrl(API_ROUTES.sessionDetail(":sessionId")), ({ params }) => {
        return HttpResponse.json(buildSessionDetailPayload({
          id: params.sessionId,
          private: false,
          creator: sessionsUrl(API_ROUTES.userDetail(OTHER_USER_ID)),
        }), {
          status: 200,
          headers: {
            [API_HEADERS.etag]: '"session-detail-v1"',
            [API_HEADERS.contentType]: API_ACCEPT.sessionDetail,
          },
        });
      }),
      http.get(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), ({ request }) => {
        const status = new URL(request.url).searchParams.get("status");

        if (status === PARTICIPATION_STATUS.pending) {
          return new HttpResponse(null, { status: 204 });
        }

        if (acceptedParticipants.length === 0) {
          return new HttpResponse(null, { status: 204 });
        }

        return HttpResponse.json(acceptedParticipants, {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionParticipants,
          },
        });
      }),
      http.post(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), async ({ request }) => {
        await expect(request.json()).resolves.toEqual({ email: TEST_USER_EMAIL });
        expect(request.headers.get(API_HEADERS.contentType)).toBe(API_ACCEPT.sessionInvite);

        acceptedParticipants = [buildSessionParticipantPayload({
          userId: TEST_USER_ID,
          email: TEST_USER_EMAIL,
          joinType: PARTICIPATION_STATUS.accepted,
        })];

        return HttpResponse.json({ joinType: PARTICIPATION_STATUS.accepted }, {
          status: 201,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionParticipant,
          },
        });
      }),
    );

    const user = userEvent.setup();
    renderSessionDetailPage();

    await user.click(await screen.findByRole("tab", { name: "Summary" }));

    const joinButton = await screen.findByRole("button", { name: "Join group" });
    await user.click(joinButton);

    expect(await screen.findByText("You joined the group successfully.")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: "Already joined" })).toBeDisabled();
  });

  it("shows the private access modal and sends an access request", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessionDetail(":sessionId")), () =>
        HttpResponse.json({ message: "Private session" }, { status: 403 })),
      http.get(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), () =>
        new HttpResponse(null, { status: 204 })),
      http.post(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), async ({ request }) => {
        await expect(request.json()).resolves.toEqual({ email: TEST_USER_EMAIL });
        expect(request.headers.get(API_HEADERS.contentType)).toBe(API_ACCEPT.sessionInvite);

        return HttpResponse.json({ joinType: PARTICIPATION_STATUS.pending }, {
          status: 201,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionParticipant,
          },
        });
      }),
    );

    const user = userEvent.setup();
    renderSessionDetailPage();

    expect(await screen.findByRole("dialog", { name: "Private group" })).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "Send request" }));

    expect(await screen.findByText("Your request to join the private group was sent. The owner can now accept or reject it.")).toBeInTheDocument();
    await waitFor(() => expect(getStoredJoinState(SESSION_ID)).toBe(PARTICIPATION_STATUS.pending));
  });

  it("opens the summary pending requests panel by default for owners with pending requests", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessionDetail(":sessionId")), ({ params }) => {
        return HttpResponse.json(buildSessionDetailPayload({
          id: params.sessionId,
          private: true,
          creator: sessionsUrl(API_ROUTES.userDetail(TEST_USER_ID)),
        }), {
          status: 200,
          headers: {
            [API_HEADERS.etag]: '"session-detail-v1"',
            [API_HEADERS.contentType]: API_ACCEPT.sessionDetail,
          },
        });
      }),
      http.get(sessionsUrl(API_ROUTES.sessionParticipants(":sessionId")), ({ request }) => {
        const status = new URL(request.url).searchParams.get("status");

        if (status === PARTICIPATION_STATUS.pending) {
          return HttpResponse.json([
            buildSessionParticipantPayload({
              userId: OTHER_USER_ID,
              email: "pending@example.com",
              joinType: PARTICIPATION_STATUS.pending,
            }),
          ], {
            status: 200,
            headers: {
              [API_HEADERS.contentType]: API_ACCEPT.sessionParticipants,
            },
          });
        }

        return new HttpResponse(null, { status: 204 });
      }),
    );

    renderSessionDetailPage();

    await waitFor(() => {
      expect(screen.getByRole("tab", { name: /Summary/ })).toHaveAttribute("aria-selected", "true");
    });
    expect(await screen.findByText("pending@example.com")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Accept" })).toBeInTheDocument();
  });

  it("shows session stats ordered by player wins", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessionStats(":sessionId")), () => {
        return HttpResponse.json({
          sports: "FOOTBALL",
          stats: [
            {
              userMail: "runner-up@example.com",
              stats: {
                totalMatches: 4,
                wins: 1,
                losses: 3,
                winRate: 25,
                goals: 3,
                assists: 2,
                minutesPlayed: 360,
                yellowCards: 0,
                redCards: 0,
              },
            },
            {
              userMail: "winner@example.com",
              stats: {
                totalMatches: 5,
                wins: 4,
                losses: 1,
                winRate: 80,
                goals: 7,
                assists: 3,
                minutesPlayed: 450,
                yellowCards: 1,
                redCards: 0,
              },
            },
          ],
        }, {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionStats,
          },
        });
      }),
    );

    const user = userEvent.setup();
    renderSessionDetailPage();

    await user.click(await screen.findByRole("tab", { name: "Stats" }));

    expect(await screen.findByRole("columnheader", { name: "Wins" })).toBeInTheDocument();
    expect(screen.getByRole("columnheader", { name: "Losses" })).toBeInTheDocument();
    expect(screen.getByRole("columnheader", { name: "Win Rate" })).toBeInTheDocument();

    const rows = await screen.findAllByRole("row");
    expect(within(rows[1]).getByText("winner@example.com")).toBeInTheDocument();
    expect(within(rows[1]).getByText("4")).toBeInTheDocument();
    expect(within(rows[2]).getByText("runner-up@example.com")).toBeInTheDocument();
  });

  it("keeps the current session events subtab after creating an event", async () => {
    server.use(
      http.post(eventsUrl(API_ROUTES.events), () => {
        return HttpResponse.json(buildEventListPayload({
          id: 99,
          links: {
            self: eventsUrl(API_ROUTES.eventDetail(99)),
            participants: eventsUrl(API_ROUTES.eventParticipants(99)),
            session: sessionsUrl(API_ROUTES.sessionDetail(SESSION_ID)),
          },
        }), {
          status: 201,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.eventList,
          },
        });
      }),
    );

    const user = userEvent.setup();
    renderSessionDetailPage();

    await user.click(await screen.findByRole("tab", { name: "Past" }));
    expect(screen.getByRole("tab", { name: "Past" })).toHaveAttribute("aria-selected", "true");

    await user.click(screen.getByRole("button", { name: "+ Create event" }));

    const dialog = screen.getByRole("dialog");
    await user.type(within(dialog).getByLabelText("Location"), "Field 1");
    await user.click(within(dialog).getByRole("button", { name: "Create event" }));

    await waitFor(() => {
      expect(screen.queryByText("Events page")).not.toBeInTheDocument();
      expect(screen.getByRole("tab", { name: "Past" })).toHaveAttribute("aria-selected", "true");
    });
  });
});
