import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { API_ACCEPT, API_HEADERS, API_ROUTES } from "../../constants/api";
import EventStatsUploadForm from "../../components/EventStatsUploadForm";
import { eventsUrl } from "../mocks/EventsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
import { server } from "../setup/server";

describe("EventStatsUploadForm", () => {
  it("derives the football winning team from submitted goals", async () => {
    let postedBody = null;

    server.use(
      http.post(eventsUrl(API_ROUTES.eventStats("7")), async ({ request }) => {
        expect(request.headers.get(API_HEADERS.contentType)).toBe("application/vnd.sportrack.uploadfootballstats.v1+json");
        postedBody = await request.json();

        return HttpResponse.json({}, {
          status: 201,
          headers: {
            [API_HEADERS.contentType]: API_ACCEPT.eventStats,
          },
        });
      }),
    );

    const user = userEvent.setup();

    renderWithProviders(
      <EventStatsUploadForm
        eventId="7"
        sport="FOOTBALL"
        hasFinished
        eventDetailItem={{
          team1: [{ email: "team1@example.com", userLink: "/api/users/11111111-1111-1111-1111-111111111111" }],
          team2: [{ email: "team2@example.com", userLink: "/api/users/22222222-2222-2222-2222-222222222222" }],
        }}
      />,
    );

    expect(screen.queryByLabelText("Winning Team")).not.toBeInTheDocument();

    const goalsInputs = screen.getAllByLabelText("Goals");
    await user.clear(goalsInputs[0]);
    await user.type(goalsInputs[0], "2");
    await user.clear(goalsInputs[1]);
    await user.type(goalsInputs[1], "1");
    await user.click(screen.getByRole("button", { name: "Save Stats" }));

    await waitFor(() => {
      expect(postedBody).toMatchObject({
        winTeam: 1,
      });
    });
  });

  it("blocks a tied tennis result before finishing or uploading the event", async () => {
    let finishRequestCount = 0;
    let statsRequestCount = 0;

    server.use(
      http.patch(eventsUrl(API_ROUTES.eventDetail("8")), () => {
        finishRequestCount += 1;
        return new HttpResponse(null, { status: 204 });
      }),
      http.post(eventsUrl(API_ROUTES.eventStats("8")), () => {
        statsRequestCount += 1;
        return HttpResponse.json({}, { status: 201 });
      }),
    );

    const user = userEvent.setup();
    renderWithProviders(
      <EventStatsUploadForm
        eventId="8"
        sport="TENNIS"
        hasFinished={false}
        eventDetailItem={{
          team1: [{ email: "team1@example.com", userLink: "/api/users/11111111-1111-1111-1111-111111111111" }],
          team2: [{ email: "team2@example.com", userLink: "/api/users/22222222-2222-2222-2222-222222222222" }],
        }}
      />,
    );

    await user.click(screen.getByRole("button", { name: "Finish Event & Save Stats" }));

    const tieDialog = await screen.findByRole("dialog", { name: "Tied tennis result" });
    expect(tieDialog).toHaveTextContent(
      "The tennis result is tied. Change the games in at least one set so one team wins before saving.",
    );
    expect(finishRequestCount).toBe(0);
    expect(statsRequestCount).toBe(0);

    await user.click(screen.getByRole("button", { name: "Review result" }));
    expect(screen.queryByRole("dialog", { name: "Tied tennis result" })).not.toBeInTheDocument();
  });
});
