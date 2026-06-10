// Central route map for the SPA screens.
import { Navigate, createBrowserRouter } from "react-router-dom";
import { APP_ROUTES } from "./constants/routes";
import AppShell from "./components/AppShell";
import ProtectedRoute from "./components/ProtectedRoute";
import LoginPage from "./pages/LoginPage";
import EventDetailPage from "./pages/EventDetailPage";
import EventsPage from "./pages/EventsPage";
import SettingsEditPage from "./pages/SettingsEditPage";
import SessionDetailPage from "./pages/SessionDetailPage";
import SessionsPage from "./pages/SessionsPage";

export const router = createBrowserRouter(
  [
    {
      element: <AppShell />,
      children: [
        {
          index: true,
          element: <Navigate to={APP_ROUTES.sessions} replace />,
        },
        {
          path: APP_ROUTES.login,
          element: <LoginPage />,
        },
        {
          path: APP_ROUTES.sessions,
          element: (
            <ProtectedRoute>
              <SessionsPage />
            </ProtectedRoute>
          ),
        },
        {
          path: `${APP_ROUTES.sessions}/:sessionId`,
          element: (
            <ProtectedRoute>
              <SessionDetailPage />
            </ProtectedRoute>
          ),
        },
        {
          path: APP_ROUTES.events,
          element: (
            <ProtectedRoute>
              <EventsPage />
            </ProtectedRoute>
          ),
        },
        {
          path: `${APP_ROUTES.events}/:eventId`,
          element: (
            <ProtectedRoute>
              <EventDetailPage />
            </ProtectedRoute>
          ),
        },
        {
          path: APP_ROUTES.settingsEdit,
          element: (
            <ProtectedRoute>
              <SettingsEditPage />
            </ProtectedRoute>
          ),
        },
        {
          path: "*",
          element: <Navigate to={APP_ROUTES.sessions} replace />,
        },
      ],
    },
  ],
  {
    basename: import.meta.env.BASE_URL,
  }
);
