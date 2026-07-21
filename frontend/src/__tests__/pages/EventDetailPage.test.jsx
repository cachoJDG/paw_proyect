import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes, useLocation } from "react-router-dom";
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import i18n from "../../i18n";
import EventDetailPage from "../../pages/EventDetailPage";
import { buildEventListPayload, eventsUrl } from "../mocks/EventsApiMock";
import {
  TEST_ACCESS_TOKEN,
  TEST_USER_ID,
  buildSessionDetailPayload,
  sessionsUrl,
} from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
import { server } from "../setup/server";

const EVENT_ID = "7";
const SESSION_ID = "42";
const EXISTING_USER_ID = "22222222-2222-2222-2222-222222222222";
const FIRST_ADDED_USER_ID = "33333333-3333-3333-3333-333333333333";
const SECOND_ADDED_USER_ID = "44444444-4444-4444-4444-444444444444";

beforeEach(async () => {
  await i18n.changeLanguage("en");
});

function EventsRedirectProbe() {
  const location = useLocation();

  return <div>{location.state?.accessDenied ? "redirected with access denied" : "missing state"}</div>;
}

describe("EventDetailPage", () => {
  it("redirects to the events route when the API returns forbidden", async () => {
    server.use(
      http.get(eventsUrl(API_ROUTES.eventStats(":eventId")), () =>
        HttpResponse.json({ message: "Forbidden" }, { status: 403 })),
    );

    renderWithProviders(
      <Routes>
        <Route path="/events" element={<EventsRedirectProbe />} />
        <Route path="/events/:eventId" element={<EventDetailPage />} />
      </Routes>,
      { initialEntries: ["/events/7"] },
    );

    expect(await screen.findByText("redirected with access denied")).toBeInTheDocument();
  });

  it("lets the session owner add accepted session participants to the event", async () => {
    window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
    let postedBody = null;
    let participantsRequestCount = 0;

    server.use(
      http.get(eventsUrl(API_ROUTES.eventDetail(":eventId")), ({ params }) => {
        return HttpResponse.json(buildEventListPayload({
          id: Number(params.eventId),
          participantsJoined: 1,
          participantsLimit: 4,
          scheduledAt: "2099-07-20T20:00:00",
          links: {
            self: eventsUrl(API_ROUTES.eventDetail(params.eventId)),
            participants: eventsUrl(API_ROUTES.eventParticipants(params.eventId)),
            session: sessionsUrl(API_ROUTES.sessionDetail(SESSION_ID)),
          },
        }), {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: "application/vnd.sportrack.eventdetails.v1+json",
          },
        });
      }),
      http.get(eventsUrl(API_ROUTES.eventStats(":eventId")), () => {
        return HttpResponse.json({
          sports: "FOOTBALL",
          team1: [{
            userMail: "already-in-event@example.com",
            links: {
              user: sessionsUrl(API_ROUTES.userDetail(EXISTING_USER_ID)),
            },
            stats: null,
          }],
          team2: [],
          unassigned: [],
        }, {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.eventStats,
          },
        });
      }),
      http.get(sessionsUrl(API_ROUTES.sessionDetail(SESSION_ID)), () => {
        return HttpResponse.json(buildSessionDetailPayload({
          id: SESSION_ID,
          creator: sessionsUrl(API_ROUTES.userDetail(TEST_USER_ID)),
        }), {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionDetail,
          },
        });
      }),
      http.get(sessionsUrl(API_ROUTES.sessionParticipants(SESSION_ID)), () => {
        participantsRequestCount += 1;

        return HttpResponse.json([
          {
            userId: EXISTING_USER_ID,
            email: "already-in-event@example.com",
            links: { user: sessionsUrl(API_ROUTES.userDetail(EXISTING_USER_ID)) },
          },
          {
            userId: FIRST_ADDED_USER_ID,
            email: "grace@example.com",
            links: { user: sessionsUrl(API_ROUTES.userDetail(FIRST_ADDED_USER_ID)) },
          },
          {
            userId: SECOND_ADDED_USER_ID,
            email: "alan@example.com",
            links: { user: sessionsUrl(API_ROUTES.userDetail(SECOND_ADDED_USER_ID)) },
          },
        ], {
          status: 200,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.sessionParticipants,
          },
        });
      }),
      http.post(eventsUrl(API_ROUTES.eventTeams(":eventId")), async ({ request }) => {
        expect(request.headers.get(API_HEADERS.contentType)).toBe(API_ACCEPT.eventAddParticipant);
        postedBody = await request.json();
        return new HttpResponse(null, { status: 201 });
      }),
    );

    const user = userEvent.setup();
    renderWithProviders(
      <Routes>
        <Route path="/events/:eventId" element={<EventDetailPage />} />
      </Routes>,
      { initialEntries: [`/events/${EVENT_ID}`] },
    );

    const openAddParticipantsButton = await screen.findByRole("button", { name: "Add session participants" });
    expect(participantsRequestCount).toBe(0);
    await user.click(openAddParticipantsButton);

    await user.click(await screen.findByLabelText("grace@example.com"));
    await user.click(await screen.findByLabelText("alan@example.com"));
    await user.click(screen.getByRole("button", { name: "Add selected" }));

    await waitFor(() => {
      expect(postedBody).toEqual({
        userId: [FIRST_ADDED_USER_ID, SECOND_ADDED_USER_ID],
      });
    });
  });
});
