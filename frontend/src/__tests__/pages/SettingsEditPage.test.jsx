import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes } from "react-router-dom";
import { STORAGE_KEYS } from "../../constants/auth";
import i18n from "../../i18n";
import SettingsEditPage from "../../pages/SettingsEditPage";
import { TEST_ACCESS_TOKEN } from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

describe("SettingsEditPage", () => {
  it("loads the current user, updates the profile, switches language and navigates back", async () => {
    const user = userEvent.setup();

    renderWithProviders(
      <Routes>
        <Route path="/origin" element={<div>Back target page</div>} />
        <Route path="/settings/edit" element={<SettingsEditPage />} />
      </Routes>,
      {
        initialEntries: [{ pathname: "/settings/edit", state: { from: "/origin" } }],
      },
    );

    expect(await screen.findByDisplayValue("Ada")).toBeInTheDocument();

    await user.clear(screen.getByLabelText("First name"));
    await user.type(screen.getByLabelText("First name"), "Alicia");
    await user.selectOptions(screen.getByLabelText("Language"), "es");
    await user.click(screen.getByRole("button", { name: "Save changes" }));

    expect(await screen.findByText("Back target page")).toBeInTheDocument();
    await waitFor(() => expect(i18n.resolvedLanguage).toBe("es"));
  });
});
