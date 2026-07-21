import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import { API_ROUTES } from "../../constants/api";
import { STORAGE_KEYS } from "../../constants/auth";
import { useSessionDetailQuery } from "../../hooks/useSessionDetailQuery";
import i18n from "../../i18n";
import { TEST_ACCESS_TOKEN, sessionsUrl } from "../mocks/SessionsApiMock";
import { renderHookWithProviders, waitFor } from "../setup/react";
import { server } from "../setup/server";

const SESSION_ID = "42";

beforeEach(async () => {
  await i18n.changeLanguage("en");
  window.localStorage.setItem(STORAGE_KEYS.primaryAccessToken, TEST_ACCESS_TOKEN);
});

describe("useSessionDetailQuery", () => {
  it("starts loading and resolves to the fetched session detail", async () => {
    const { result } = renderHookWithProviders(() => useSessionDetailQuery({ sessionId: SESSION_ID }));

    expect(result.current.status).toBe("loading");
    expect(result.current.item).toBeNull();

    await waitFor(() => expect(result.current.status).toBe("success"));

    expect(result.current.item).toMatchObject({
      id: SESSION_ID,
      groupName: "Thursday Football",
      location: "Palermo",
      sport: "FOOTBALL",
    });
    expect(result.current.error).toBeNull();
  });

  it("maps a 403 response to forbidden state", async () => {
    server.use(
      http.get(sessionsUrl(API_ROUTES.sessionDetail(":sessionId")), () =>
        HttpResponse.json({ message: "Private session" }, { status: 403 })),
    );

    const { result } = renderHookWithProviders(() => useSessionDetailQuery({ sessionId: SESSION_ID }));

    await waitFor(() => expect(result.current.status).toBe("forbidden"));
    expect(result.current.item).toBeNull();
    expect(result.current.error).toMatchObject({
      key: "errors.sessionDetail.forbidden",
      message: "Private session",
    });
  });

  it("does not fetch while disabled", async () => {
    const { result } = renderHookWithProviders(() =>
      useSessionDetailQuery({ sessionId: SESSION_ID, enabled: false }),
    );

    expect(result.current.status).toBe("idle");
    expect(result.current.item).toBeNull();
  });
});
