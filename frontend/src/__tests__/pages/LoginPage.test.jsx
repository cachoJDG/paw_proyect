import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes } from "react-router-dom";
import { API_ROUTES } from "../../constants/api";
import i18n from "../../i18n";
import LoginPage from "../../pages/LoginPage";
import { sessionsUrl } from "../mocks/SessionsApiMock";
import { renderWithProviders, screen } from "../setup/react";
import { server } from "../setup/server";

beforeEach(async () => {
  await i18n.changeLanguage("en");
});

async function fillLoginForm(user, { email = "ada@example.com", password = "sup3rsecret" } = {}) {
  await user.type(screen.getByLabelText("Email"), email);
  await user.type(screen.getByLabelText("Password"), password);
}

describe("LoginPage", () => {
  it("signs in successfully and redirects to the requested route", async () => {
    const user = userEvent.setup();

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/events" element={<div>Events target page</div>} />
      </Routes>,
      {
        initialEntries: [{ pathname: "/login", state: { from: "/events" } }],
      },
    );

    await fillLoginForm(user);
    await user.click(screen.getByRole("button", { name: "Sign in" }));

    expect(await screen.findByText("Events target page")).toBeInTheDocument();
    expect(screen.queryByText("Sign in to continue")).not.toBeInTheDocument();
  });

  it("shows the translated invalid-credentials error when the API returns 401", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessions), () =>
        HttpResponse.json({ message: "Invalid credentials" }, { status: 401 })),
    );

    const user = userEvent.setup();

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: "/login" },
    );

    await fillLoginForm(user);
    await user.click(screen.getByRole("button", { name: "Sign in" }));

    expect(await screen.findByText("The email or password is not valid.")).toBeInTheDocument();
  });
});
