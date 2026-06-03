import { Navigate, createBrowserRouter } from "react-router-dom";
import AppShell from "./components/AppShell";
import ProtectedRoute from "./components/ProtectedRoute";
import LoginPage from "./pages/LoginPage";
import SessionDetailPage from "./pages/SessionDetailPage";
import SessionsPage from "./pages/SessionsPage";

export const router = createBrowserRouter(
  [
    {
      element: <AppShell />,
      children: [
        {
          index: true,
          element: <Navigate to="/sessions" replace />,
        },
        {
          path: "/login",
          element: <LoginPage />,
        },
        {
          path: "/sessions",
          element: (
            <ProtectedRoute>
              <SessionsPage />
            </ProtectedRoute>
          ),
        },
        {
          path: "/sessions/:sessionId",
          element: (
            <ProtectedRoute>
              <SessionDetailPage />
            </ProtectedRoute>
          ),
        },
        {
          path: "*",
          element: <Navigate to="/sessions" replace />,
        },
      ],
    },
  ],
  {
    basename: import.meta.env.BASE_URL,
  }
);
