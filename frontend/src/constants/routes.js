// Central route map for the SPA.
export const APP_ROUTES = {
  login: "/login",
  forgotPassword: "/forgot-password",
  resetPassword: "/reset-password",
  resetPasswordForUser: (userId) => `/reset-password/${userId}`,
  sessions: "/sessions",
  sessionDetail: (sessionId) => `/sessions/${sessionId}`,
  users: "/users",
  userDetail: (userId) => `/users/${userId}`,
  friendRequests: "/friends/requests",
  settingsEdit: "/settings/edit",
};
