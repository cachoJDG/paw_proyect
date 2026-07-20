import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { Route, Routes } from "react-router-dom";
import { API_HEADERS, API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import i18n from "../../i18n";
import UserDetailPage from "../../pages/UserDetailPage";
import { TEST_ACCESS_TOKEN, TEST_USER_ID, sessionsUrl } from "../mocks/SessionsApiMock";
import { renderWithProviders, screen, waitFor } from "../setup/react";
import { server } from "../setup/server";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

describe("UserDetailPage", () => {
  it("loads the current user, enables editing, updates the profile and returns to read-only mode", async () => {
    const user = userEvent.setup();

    renderWithProviders(
      <Routes>
        <Route path="/origin" element={<div>Back target page</div>} />
        <Route path="/users/:userId" element={<UserDetailPage />} />
      </Routes>,
      {
        initialEntries: [{ pathname: "/users/11111111-1111-1111-1111-111111111111", state: { from: "/origin" } }],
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

  it("paginates the profile groups section", async () => {
    const requestedParams = [];
    const user = userEvent.setup();

    server.use(
      http.get(sessionsUrl(API_ROUTES.sessions), ({ request }) => {
        const url = new URL(request.url);
        const page = Number(url.searchParams.get("page") ?? "1");
        requestedParams.push(Object.fromEntries(url.searchParams.entries()));

        return HttpResponse.json([
          {
            id: page,
            sport: "FOOTBALL",
            groupName: `Profile group page ${page}`,
            description: "Profile result",
            location: "Palermo",
            maxPlayers: 10,
            currentPlayers: 4,
            private: false,
            links: {
              self: sessionsUrl(API_ROUTES.sessionDetail(page)),
            },
          },
        ], {
          status: 200,
          headers: {
            [API_HEADERS.totalCount]: "36",
            [API_HEADERS.link]: [
              `<${sessionsUrl(`${API_ROUTES.sessions}?page=1&pageSize=12&friendsOf=${TEST_USER_ID}`)}>; rel="first"`,
              `<${sessionsUrl(`${API_ROUTES.sessions}?page=2&pageSize=12&friendsOf=${TEST_USER_ID}`)}>; rel="next"`,
              `<${sessionsUrl(`${API_ROUTES.sessions}?page=3&pageSize=12&friendsOf=${TEST_USER_ID}`)}>; rel="last"`,
            ].join(", "),
          },
        });
      }),
    );

    renderWithProviders(
      <Routes>
        <Route path="/users/:userId" element={<UserDetailPage />} />
      </Routes>,
      {
        initialEntries: [`/users/${TEST_USER_ID}?tab=sessions`],
      },
    );

    expect(await screen.findByText("Profile group page 1")).toBeInTheDocument();

    await user.click(screen.getByRole("button", { name: "Next" }));

    expect(await screen.findByText("Profile group page 2")).toBeInTheDocument();
    expect(requestedParams).toEqual(expect.arrayContaining([
      expect.objectContaining({ page: "1", pageSize: "12", friendsOf: TEST_USER_ID }),
      expect.objectContaining({ page: "2", pageSize: "12", friendsOf: TEST_USER_ID }),
    ]));
  });
});
