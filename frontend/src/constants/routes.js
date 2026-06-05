// Central route map for the SPA.
export const APP_ROUTES = {
  login: "/login",
  sessions: "/sessions",
  sessionDetail: (sessionId) => `/sessions/${sessionId}`,
  settingsEdit: "/settings/edit",
};
