import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes, useLocation } from "react-router-dom";
import ProtectedRoute from "../../components/ProtectedRoute";
import i18n from "../../i18n";
import { renderWithProviders, screen } from "../setup/react";

beforeEach(async () => {
  await i18n.changeLanguage("en");
});

function LoginLocationProbe() {
  const location = useLocation();

  return <div>{location.state?.from ?? "missing-from"}</div>;
}

describe("ProtectedRoute", () => {
  it("redirects guests to login and preserves the original route", async () => {
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginLocationProbe />} />
        <Route
          path="/events"
          element={(
            <ProtectedRoute>
              <div>Protected events content</div>
            </ProtectedRoute>
          )}
        />
      </Routes>,
      { initialEntries: ["/events?tab=mine"] },
    );

    expect(await screen.findByText("/events?tab=mine")).toBeInTheDocument();
    expect(screen.queryByText("Protected events content")).not.toBeInTheDocument();
  });
});
