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
import {
  TEST_ACCESS_TOKEN,
  TEST_USER_EMAIL,
  TEST_USER_ID,
  buildSessionDetailPayload,
  buildSessionParticipantPayload,
  sessionsUrl,
} from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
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
        const contentType = request.headers.get(API_HEADERS.contentType) ?? "";
        const body = await request.json();
        expect(contentType).toContain(API_ACCEPT.sessionInvite);
        expect(body).toEqual({ email: TEST_USER_EMAIL });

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
        const contentType = request.headers.get(API_HEADERS.contentType) ?? "";
        const body = await request.json();
        expect(contentType).toContain(API_ACCEPT.sessionInvite);
        expect(body).toEqual({ email: TEST_USER_EMAIL });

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
});
