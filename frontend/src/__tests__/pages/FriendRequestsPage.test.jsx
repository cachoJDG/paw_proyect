import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";
import { STORAGE_KEYS } from "../../constants/auth";
import i18n from "../../i18n";
import FriendRequestsPage from "../../pages/FriendRequestsPage";
import { TEST_ACCESS_TOKEN } from "../mocks/SessionsApiMock";
import { renderWithProviders, screen } from "../setup/react";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

describe("FriendRequestsPage", () => {
  it("creates a friend request successfully and switches to the sent tab", async () => {
    const user = userEvent.setup();

    renderWithProviders(<FriendRequestsPage />, { route: "/friends/requests" });

    await user.type(screen.getByLabelText("Recipient email"), "friend@example.com");
    await user.click(screen.getByRole("button", { name: "Send request" }));

    expect(await screen.findByText("The friend request was sent successfully.")).toBeInTheDocument();
    expect(await screen.findByText("Sent")).toBeInTheDocument();
    expect(await screen.findByText("You have not sent any friend requests yet.")).toBeInTheDocument();
  });
});
