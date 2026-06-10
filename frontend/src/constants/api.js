// Shared API paths, headers and media types.
export const API_BASE_FALLBACK = "http://localhost:8080/paw-2025a-07";

export const API_ROUTES = {
  sessions: "/api/sessions",
  sessionDetail: (sessionId) => `/api/sessions/${sessionId}`,
  sessionParticipants: (sessionId) => `/api/sessions/${sessionId}/participants`,
  events: "/api/events",
  eventDetail: (eventId) => `/api/events/${eventId}`,
  eventParticipants: (eventId) => `/api/events/${eventId}/participants`,
  userDetail: (userId) => `/api/users/${userId}`,
};

export const API_ACCEPT = {
  sessionCreate: "application/vnd.sportrack.sessioncreate.v1+json",
  sessionList: "application/vnd.sportrack.session.v1+json",
  sessionDetail: "application/vnd.sportrack.sessiondetails.v1+json",
  sessionParticipant: "application/vnd.sportrack.sessionparticipant.v1+json",
  sessionParticipants: "application/vnd.sportrack.sessionparticipantstatus.v1+json",
  sessionPatchRequest: "application/vnd.sportrack.sessionpatchrequest.v1+json",
  eventList: "application/vnd.sportrack.event.v1+json",
  eventStats: "application/vnd.sportrack.eventstats.v1+json",
  eventAddParticipant: "application/vnd.sportrack.addparticipant.v1+json",
  userDetail: "application/vnd.sportrack.userdetails.v1+json",
};

export const API_HEADERS = {
  authorization: "Authorization",
  accept: "Accept",
  contentType: "Content-Type",
  accessToken: "x-sporttrack-access-token",
  refreshToken: "x-sporttrack-refresh-token",
  totalCount: "x-total-count",
  link: "link",
};
