import { Navigate, createBrowserRouter } from "react-router-dom";
import AppShell from "./components/AppShell";
import ProtectedRoute from "./components/ProtectedRoute";
import LoginPage from "./pages/LoginPage";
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
