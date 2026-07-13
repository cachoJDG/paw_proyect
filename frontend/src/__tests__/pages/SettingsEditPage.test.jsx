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
  it("loads the current user, enables editing, updates the profile and returns to read-only mode", async () => {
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

    const firstNameInput = await screen.findByDisplayValue("Ada");
    expect(firstNameInput).toHaveAttribute("readonly");

    await user.click(screen.getByRole("button", { name: /edit/i }));
    expect(firstNameInput).not.toHaveAttribute("readonly");
    expect(screen.getByText("Choose file")).toBeInTheDocument();
    expect(screen.getByText("No file selected")).toBeInTheDocument();

    await user.clear(firstNameInput);
    await user.type(firstNameInput, "Alicia");
    await user.selectOptions(screen.getByLabelText("Language"), "es");
    await user.click(screen.getByRole("button", { name: "Save changes" }));

    await waitFor(() => expect(i18n.resolvedLanguage).toBe("es"));
    expect(screen.queryByText("Back target page")).not.toBeInTheDocument();
    expect(await screen.findByDisplayValue("Alicia")).toHaveAttribute("readonly");
  });
});
