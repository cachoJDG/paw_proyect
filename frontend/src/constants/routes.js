// Central route map for the SPA.
export const APP_ROUTES = {
  login: "/login",
  register: "/register",
  forgotPassword: "/forgot-password",
  resetPassword: "/reset-password",
  resetPasswordForUser: (userId) => `/reset-password/${userId}`,
  sessions: "/sessions",
  sessionDetail: (sessionId) => `/sessions/${sessionId}`,
  sessionParticipant: (sessionId, userId) => `/sessions/${sessionId}/participants/${userId}`,
  events: "/events",
  eventDetail: (eventId) => `/events/${eventId}`,
  users: "/users",
  userDetail: (userId) => `/users/${userId}`,
  friendRequests: "/friends/requests",
  settingsEdit: "/settings/edit",
  verifyEmail: "/email-verification",
  verifyEmailWithToken: (requestId) => `/email-verification/${requestId}`,
};
