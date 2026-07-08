// Integration test for the registration page.
//
// Second testing pattern: a full page rendered with the app's providers, driven
// through the DOM with user-event exactly as a person would (typing into
// fields, clicking submit). MSW stands in for the backend. We assert on what the
// user sees — the success/error banners — not on internal state.
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { API_ROUTES } from "../../constants/api";
import i18n from "../../i18n";
import RegisterPage from "../../pages/RegisterPage";
import { usersUrl } from "../mocks/UsersApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
import { server } from "../setup/server";

// Pin the UI language so we can assert on concrete, deterministic English text
// regardless of the machine's locale.
beforeEach(async () => {
  await i18n.changeLanguage("en");
});

async function fillRegistrationForm(user) {
  await user.type(screen.getByLabelText("First name"), "Ada");
  await user.type(screen.getByLabelText("Last name"), "Lovelace");
  await user.type(screen.getByLabelText("Email"), "ada@example.com");
  await user.type(screen.getByLabelText("Password"), "sup3rsecret");
}

describe("RegisterPage", () => {
  it("submits the form and shows the success banner on 201", async () => {
    const user = userEvent.setup();
    renderWithProviders(<RegisterPage />, { route: "/register" });

    await fillRegistrationForm(user);
    await user.click(screen.getByRole("button", { name: "Create account" }));

    // The default MSW handler returns 201 -> the page shows its success message.
    expect(await screen.findByText("Account created. Redirecting to sign in...")).toBeInTheDocument();
  });

  it("shows a translated error banner when the API rejects the registration", async () => {
    // Override for this test only: the email is already taken -> 409.
    server.use(
      http.post(usersUrl(API_ROUTES.users), () => new HttpResponse(null, { status: 409 })),
    );

    const user = userEvent.setup();
    renderWithProviders(<RegisterPage />, { route: "/register" });

    await fillRegistrationForm(user);
    await user.click(screen.getByRole("button", { name: "Create account" }));

    // errors.register.requestFailed interpolates the HTTP status.
    expect(await screen.findByText("Registration failed (status 409).")).toBeInTheDocument();
    // And the success banner must never have appeared.
    expect(screen.queryByText(/Account created/)).not.toBeInTheDocument();
  });
});
