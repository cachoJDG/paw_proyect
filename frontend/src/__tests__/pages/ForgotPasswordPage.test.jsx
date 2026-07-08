import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { API_ROUTES } from "../../constants/api";
import i18n from "../../i18n";
import ForgotPasswordPage from "../../pages/ForgotPasswordPage";
import { usersUrl } from "../mocks/UsersApiMock";
import { renderWithProviders, screen } from "../setup/react";
import { server } from "../setup/server";

beforeEach(async () => {
  await i18n.changeLanguage("en");
});

describe("ForgotPasswordPage", () => {
  it("shows the success message when the API accepts the reset request", async () => {
    const user = userEvent.setup();
    renderWithProviders(<ForgotPasswordPage />, { route: "/forgot-password" });

    await user.type(screen.getByLabelText("Email"), "ada@example.com");
    await user.click(screen.getByRole("button", { name: "Request reset" }));

    expect(await screen.findByText("If the email exists, reset instructions will be sent shortly.")).toBeInTheDocument();
  });

  it("shows the not-found error when the backend cannot find the email", async () => {
    server.use(
      http.post(usersUrl(API_ROUTES.users), () =>
        HttpResponse.json({ message: "User not found" }, { status: 404 })),
    );

    const user = userEvent.setup();
    renderWithProviders(<ForgotPasswordPage />, { route: "/forgot-password" });

    await user.type(screen.getByLabelText("Email"), "missing@example.com");
    await user.click(screen.getByRole("button", { name: "Request reset" }));

    expect(await screen.findByText("User not found")).toBeInTheDocument();
  });
});
