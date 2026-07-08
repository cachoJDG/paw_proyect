// Custom render helpers that wrap UI under test with the same providers the
// real app uses (React Query, Auth, Router), so tests exercise components and
// hooks close to production while staying isolated.
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, renderHook } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { AuthProvider } from "../../contexts/AuthContext";

// A fresh client per render, with retries disabled. Retries are the #1 source
// of slow/flaky React Query tests: an error case would otherwise back off and
// retry for seconds before the hook settles. gcTime: 0 drops cached data as
// soon as a test unmounts, so no state bleeds into the next one.
export function createTestQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: { retry: false, gcTime: 0 },
      mutations: { retry: false },
    },
  });
}

function buildWrapper({ route = "/", initialEntries } = {}) {
  const queryClient = createTestQueryClient();
  const entries = initialEntries ?? [route];

  return function Wrapper({ children }) {
    return (
      <QueryClientProvider client={queryClient}>
        <AuthProvider>
          <MemoryRouter initialEntries={entries}>{children}</MemoryRouter>
        </AuthProvider>
      </QueryClientProvider>
    );
  };
}

// Render a component with all app providers. Pass `route` to control the
// initial router entry, e.g. renderWithProviders(<Page />, { route: "/sessions" }).
export function renderWithProviders(ui, { route, initialEntries, ...options } = {}) {
  return render(ui, { wrapper: buildWrapper({ route, initialEntries }), ...options });
}

// Render a hook with all app providers, e.g.
// renderHookWithProviders(() => useUserDetailQuery({ userId })).
export function renderHookWithProviders(hook, { route, initialEntries, ...options } = {}) {
  return renderHook(hook, { wrapper: buildWrapper({ route, initialEntries }), ...options });
}

// Re-export the Testing Library API so tests import screen/waitFor/etc. from
// a single place alongside the custom renders.
export * from "@testing-library/react";
