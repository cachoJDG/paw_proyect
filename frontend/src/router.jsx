// Central route map for the SPA screens.
import { Navigate, createBrowserRouter, useParams } from "react-router-dom";
import { APP_ROUTES } from "./constants/routes";
import AppShell from "./components/AppShell";
import ProtectedRoute from "./components/ProtectedRoute";
import ForgotPasswordPage from "./pages/ForgotPasswordPage";
import FriendRequestsPage from "./pages/FriendRequestsPage";
import EventDetailPage from "./pages/EventDetailPage";
import EventsPage from "./pages/EventsPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import ResetPasswordPage from "./pages/ResetPasswordPage";
import SettingsEditPage from "./pages/SettingsEditPage";
import VerifyEmailPage from "./pages/VerifyEmailPage";
import SessionDetailPage from "./pages/SessionDetailPage";
import SessionInvitationPage from "./pages/SessionInvitationPage";
import SessionsPage from "./pages/SessionsPage";
import UserDetailPage from "./pages/UserDetailPage";
import { useAuth } from "./hooks/useAuth";

function UserProfileRoute() {
  const { userId } = useParams();
  const { currentUserId } = useAuth();

  return currentUserId && currentUserId === userId ? <SettingsEditPage /> : <UserDetailPage />;
}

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
          path: APP_ROUTES.verifyEmail,
          element: <VerifyEmailPage />,
        },
        {
          path: `${APP_ROUTES.verifyEmail}/:requestId`,
          element: <VerifyEmailPage />,
        },
        {
          path: APP_ROUTES.register,
          element: <RegisterPage />,
        },
        {
          path: APP_ROUTES.forgotPassword,
          element: <ForgotPasswordPage />,
        },
        {
          path: APP_ROUTES.resetPassword,
          element: <ResetPasswordPage />,
        },
        {
          path: `${APP_ROUTES.resetPassword}/:userId`,
          element: <ResetPasswordPage />,
        },
        {
          path: "/verify/changePassword/:userId/:requestId",
          element: <ResetPasswordPage />,
        },
        {
          path: APP_ROUTES.sessions,
          element: <SessionsPage />,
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
          path: `${APP_ROUTES.sessions}/:sessionId/participants/:userId`,
          element: (
            <ProtectedRoute>
              <SessionInvitationPage />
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
          path: `${APP_ROUTES.users}/:userId`,
          element: (
            <ProtectedRoute>
              <UserProfileRoute />
            </ProtectedRoute>
          ),
        },
        {
          path: APP_ROUTES.friendRequests,
          element: (
            <ProtectedRoute>
              <FriendRequestsPage />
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
