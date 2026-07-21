import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes } from "react-router-dom";
import { API_ROUTES } from "../../constants/api";
import i18n from "../../i18n";
import ResetPasswordPage from "../../pages/ResetPasswordPage";
import { usersUrl } from "../mocks/UsersApiMock";
import { renderWithProviders, screen } from "../setup/react";
import { server } from "../setup/server";

const USER_ID = "11111111-1111-1111-1111-111111111111";

beforeEach(async () => {
  await i18n.changeLanguage("en");
});

async function fillResetForm(user, { password = "n3wp4ss", confirmation = password } = {}) {
  await user.type(screen.getByLabelText("New password"), password);
  await user.type(screen.getByLabelText("Confirm password"), confirmation);
}

function renderResetPasswordPage() {
  renderWithProviders(
    <Routes>
      <Route path="/reset-password/:userId" element={<ResetPasswordPage />} />
    </Routes>,
    {
      initialEntries: [`/reset-password/${USER_ID}?token=valid-token`],
    },
  );
}

describe("ResetPasswordPage", () => {
  it("shows success when the password reset completes", async () => {
    const user = userEvent.setup();
    renderResetPasswordPage();

    await fillResetForm(user);
    await user.click(screen.getByRole("button", { name: "Update password" }));

    expect(await screen.findByText("The password reset request completed.")).toBeInTheDocument();
  });

  it("shows the invalid-token error when the API returns 409", async () => {
    server.use(
      http.put(usersUrl(API_ROUTES.userPassword(":userId")), () =>
        HttpResponse.json({ message: "Token expired" }, { status: 409 })),
    );

    const user = userEvent.setup();
    renderResetPasswordPage();

    await fillResetForm(user);
    await user.click(screen.getByRole("button", { name: "Update password" }));

    expect(await screen.findByText("Token expired")).toBeInTheDocument();
  });
});
