// Global test setup: runs before every test file (see vite.config.js).
//
// - Registers @testing-library/jest-dom matchers (toBeInTheDocument, ...).
// - Boots a single MSW server for the whole run and resets handlers between
//   tests so per-test overrides never leak.
// - Clears the app's client-side state (localStorage + in-memory caches) after
//   each test to keep them fully isolated.
import "@testing-library/jest-dom/vitest";
import { afterAll, afterEach, beforeAll } from "vitest";
import { clearConditionalCache } from "../../data/conditionalCache";
import { clearImageCache } from "../../data/imageCache";
import { server } from "./server";

// Fail loudly on any request that no handler matches: an unmocked call is
// almost always a bug (typo in the URL or a missing handler), not something
// we want silently hitting the network.
beforeAll(() => server.listen({ onUnhandledRequest: "error" }));

afterEach(() => {
  server.resetHandlers();
  window.localStorage.clear();
  window.sessionStorage.clear();
  clearConditionalCache();
  clearImageCache();
});

afterAll(() => server.close());
