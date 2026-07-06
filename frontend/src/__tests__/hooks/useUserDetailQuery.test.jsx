// Integration test for the user-detail query hook.
//
// This exercises the full read path the app uses in production: the hook calls
// the real usersApi service, which goes through the real axios client; MSW
// intercepts the HTTP request and returns a canned payload. So we assert on the
// hook's public state (loading -> success), the normalized model, and error
// mapping — not on implementation details.
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { API_ROUTES } from "../../constants/api";
import { useUserDetailQuery } from "../../hooks/useUserDetailQuery";
import { usersUrl } from "../mocks/UsersApiMock";
import { server } from "../setup/server";
import { renderHookWithProviders, waitFor } from "../setup/react";

const USER_ID = "11111111-1111-1111-1111-111111111111";

describe("useUserDetailQuery", () => {
  it("starts loading and resolves to a normalized user on success", async () => {
    const { result } = renderHookWithProviders(() => useUserDetailQuery({ userId: USER_ID }));

    // Initial synchronous render, before the request settles.
    expect(result.current.status).toBe("loading");
    expect(result.current.item).toBeNull();

    await waitFor(() => expect(result.current.status).toBe("success"));

    // The raw payload uses `isVerified`/`isGuest`; the model normalizes them
    // to `verified`/`guest`. Asserting this proves the mapping ran.
    expect(result.current.item).toMatchObject({
      id: USER_ID,
      mail: "ada@example.com",
      firstName: "Ada",
      lastName: "Lovelace",
      verified: true,
      guest: false,
    });
    expect(result.current.error).toBeNull();
  });

  it("maps a 404 response to not_found state", async () => {
    // Override the default handler for this test only; setup.js resets it after.
    server.use(
      http.get(usersUrl(API_ROUTES.userDetail(":userId")), () =>
        HttpResponse.json({ message: "User not found" }, { status: 404 }),
      ),
    );

    const { result } = renderHookWithProviders(() =>
      useUserDetailQuery({ userId: "does-not-exist" }),
    );

    await waitFor(() => expect(result.current.status).toBe("not_found"));
    expect(result.current.item).toBeNull();
    expect(result.current.error).toBeTruthy();
  });

  it("does not fetch while disabled", async () => {
    const { result } = renderHookWithProviders(() =>
      useUserDetailQuery({ userId: USER_ID, enabled: false }),
    );

    // Disabled queries stay idle; no request should be issued (onUnhandledRequest
    // would fail the run if one were).
    expect(result.current.status).toBe("idle");
    expect(result.current.item).toBeNull();
  });
});
