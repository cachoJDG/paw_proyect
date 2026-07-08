import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes, useLocation } from "react-router-dom";
import { API_ROUTES } from "../../constants/api";
import i18n from "../../i18n";
import EventDetailPage from "../../pages/EventDetailPage";
import { eventsUrl } from "../mocks/EventsApiMock";
import { renderWithProviders, screen } from "../setup/react";
import { server } from "../setup/server";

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
});
